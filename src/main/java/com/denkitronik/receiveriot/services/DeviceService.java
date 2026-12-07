package com.denkitronik.receiveriot.services;

import com.denkitronik.receiveriot.entities.Device;
import com.denkitronik.receiveriot.entities.Location;
import com.denkitronik.receiveriot.repositories.DeviceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceService {
    private final DeviceRepository deviceRepository;
    private final LocationService locationService;

    public Device getOrCreateDevice(String deviceName, String username, String country, String state, String city) {
        return deviceRepository.findByName(deviceName).orElseGet(() -> {
            Location loc = locationService.getOrCreate(country, state, city);
            Device nuevo = new Device();
            nuevo.setName(deviceName);
            nuevo.setUsername(username);
            nuevo.setLocation(loc);
            log.info("Nuevo dispositivo detectado y creado: {}", deviceName);
            return deviceRepository.save(nuevo);
        });
    }
}