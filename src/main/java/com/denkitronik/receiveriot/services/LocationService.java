package com.denkitronik.receiveriot.services;

import com.denkitronik.receiveriot.entities.Location;
import com.denkitronik.receiveriot.repositories.LocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationService {
    private final LocationRepository locationRepository;

    public Location getOrCreate(String country, String state, String city) {
        return locationRepository.findByCityAndStateAndCountry(city, state, country)
            .map(existing -> {
                // Si la ubicación ya existe pero no tiene coordenadas (está en 0,0), intentamos de nuevo
                if (existing.getLatitude() == null || existing.getLatitude() == 0.0) {
                    geocodificar(existing, country, state, city);
                    locationRepository.save(existing);
                }
                return existing;
            })
            .orElseGet(() -> {
                Location nueva = new Location();
                nueva.setCountry(country);
                nueva.setState(state);
                nueva.setCity(city);
                geocodificar(nueva, country, state, city);
                log.info("Nueva ubicación creada: {}/{}/{}", city, state, country);
                return locationRepository.save(nueva);
            });
    }

    private void geocodificar(Location loc, String country, String state, String city) {
        try {
            // AQUÍ IRÍA EL LLAMADO REAL A UN API COMO NOMINATIM O GOOGLE MAPS.
            // Por ahora, simularemos que falló y dejamos 0.0 para que el código 
            // se comporte exactamente como dice el codelab.
            loc.setLatitude(0.0);
            loc.setLongitude(0.0);
            log.warn("Geocodificador no disponible. Coordenadas en 0,0 para {}", city);
        } catch (Exception e) {
            loc.setLatitude(0.0);
            loc.setLongitude(0.0);
        }
    }
}