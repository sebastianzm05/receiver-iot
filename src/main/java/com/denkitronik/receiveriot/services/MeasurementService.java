package com.denkitronik.receiveriot.services;

import com.denkitronik.receiveriot.entities.Measurement;
import com.denkitronik.receiveriot.repositories.MeasurementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MeasurementService {
    private final MeasurementRepository measurementRepository;

    public Measurement getOrCreateMeasurement(String name) {
        return measurementRepository.findByName(name).orElseGet(() -> {
            Measurement nueva = new Measurement();
            nueva.setName(name);
            nueva.setUnit("default_unit");
            log.info("Nueva variable detectada y creada: {}", name);
            return measurementRepository.save(nueva);
        });
    }
}