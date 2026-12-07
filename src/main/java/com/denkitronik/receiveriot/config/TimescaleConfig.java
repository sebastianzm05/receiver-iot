package com.denkitronik.receiveriot.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TimescaleConfig {

    private final JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void crearHipertablaSiNoExiste() {
        try {
            // 86400000 milisegundos = 1 día
            jdbcTemplate.execute(
                "SELECT create_hypertable('data', 'unix_time', " +
                "if_not_exists => TRUE, chunk_time_interval => 86400000);");
            log.info("Hipertabla 'data' creada correctamente.");
        } catch (Exception e) {
            log.info("La hipertabla ya existía o hubo un detalle: {}", e.getMessage());
        }
    }
}