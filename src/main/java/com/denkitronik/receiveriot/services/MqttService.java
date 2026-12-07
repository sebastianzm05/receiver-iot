package com.denkitronik.receiveriot.services;

import com.denkitronik.receiveriot.entities.Device;
import com.denkitronik.receiveriot.entities.Measurement;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManagerFactory;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.ZonedDateTime;
import java.util.Map;

@Service
@Slf4j
public class MqttService implements MqttCallbackExtended {

    @Value("${mqtt.broker.url}")
    private String brokerUrl;
    @Value("${mqtt.client.id}")
    private String clientId;
    @Value("${mqtt.username}")
    private String username;
    @Value("${mqtt.password}")
    private String password;
    @Value("${mqtt.topic}")
    private String topic;
    @Value("${mqtt.qos:0}")
    private int qos;

    private final MeasurementService measurementService;
    private final DeviceService deviceService;
    private final DataService dataService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private MqttClient client;

    public MqttService(MeasurementService m, DeviceService d, DataService data) {
        this.measurementService = m;
        this.deviceService = d;
        this.dataService = data;
    }

    @PostConstruct
    public void init() throws Exception {
        client = new MqttClient(brokerUrl, clientId, new MemoryPersistence());
        client.setCallback(this);
        
        MqttConnectOptions opciones = new MqttConnectOptions();
        opciones.setUserName(username);
        opciones.setPassword(password.toCharArray());
        if (brokerUrl.startsWith("ssl://")) {
            opciones.setSocketFactory(fabricaDeSockets());
        }
        opciones.setAutomaticReconnect(true);
        opciones.setKeepAliveInterval(60);
        opciones.setConnectionTimeout(30);
        opciones.setCleanSession(false); // Clave para no perder mensajes si se cae la red
        
        conectarConReintentos(opciones);
    }

    private SSLSocketFactory fabricaDeSockets() throws Exception {
        try (InputStream raiz = getClass().getClassLoader().getResourceAsStream("isrgrootx1.pem")) {
            if (raiz == null) throw new FileNotFoundException("Falta isrgrootx1.pem en resources");
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            X509Certificate cert = (X509Certificate) cf.generateCertificate(raiz);
            KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
            ks.load(null, null);
            ks.setCertificateEntry("raiz", cert);
            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(ks);
            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(null, tmf.getTrustManagers(), null);
            return ctx.getSocketFactory();
        }
    }

    private void conectarConReintentos(MqttConnectOptions opciones) {
        Thread t = new Thread(() -> {
            long espera = 2_000L;
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    client.connect(opciones);
                    return; // Conectado con éxito, salimos del bucle
                } catch (MqttException e) {
                    log.error("No se pudo conectar ({}); reintentando en {} s", e.getMessage(), espera / 1000);
                    try { Thread.sleep(espera); } catch (InterruptedException i) { Thread.currentThread().interrupt(); return; }
                    espera = Math.min(espera * 2, 60_000L);
                }
            }
        }, "mqtt-conexion");
        t.setDaemon(true);
        t.start();
    }

    @Override
    public void connectComplete(boolean reconnect, String serverURI) {
        try {
            client.subscribe(topic, qos);
            log.info("Suscrito al tópico {} en {} ({})", topic, serverURI, reconnect ? "reconexión" : "primera conexión");
        } catch (MqttException e) {
            log.error("Error al suscribirse: {}", e.getMessage());
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        log.warn("Conexión perdida con el broker: {}", cause != null ? cause.getMessage() : "desconocido");
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        String[] partes = topic.split("/");
        if (partes.length < 6) {
            log.warn("Tema con niveles incorrectos: {}", topic);
            return;
        }
        if (!"out".equals(partes[5])) return; // Ignorar comandos que no sean de salida

        Map<String, Object> cuerpo = objectMapper.readValue(message.getPayload(), Map.class);
        ZonedDateTime instante = ZonedDateTime.now(); // Una sola hora para todas las variables del mensaje

        // 1. Obtener o crear el dispositivo (del tema)
        Device equipo = deviceService.getOrCreateDevice(partes[3], partes[4], partes[0], partes[1], partes[2]);

        // 2. Recorrer las variables (de la carga útil)
        for (Map.Entry<String, Object> campo : cuerpo.entrySet()) {
            String nombreVariable = campo.getKey();
            Object valor = campo.getValue();

            // Regla de oro: si no es un número, se ignora (no tumba el mensaje)
            if (!(valor instanceof Number numero)) {
                log.warn("La variable '{}' no es numérica ({}); se omite", nombreVariable, valor);
                continue;
            }

            Measurement variable = measurementService.getOrCreateMeasurement(nombreVariable);
            dataService.createData(numero.floatValue(), equipo, variable, instante);
        }
        log.info("Mensaje procesado!!: {}", new String(message.getPayload()));
    }

    // Método requerido por la interfaz MqttCallback (no lo usamos porque no publicamos)
    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
    }

    @PreDestroy
    public void shutdown() throws MqttException {
        if (client != null && client.isConnected()) client.disconnect();
    }
}