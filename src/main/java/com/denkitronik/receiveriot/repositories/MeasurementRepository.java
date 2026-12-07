package com.denkitronik.receiveriot.repositories;

import com.denkitronik.receiveriot.entities.Measurement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MeasurementRepository extends JpaRepository<Measurement, Long> {
    Optional<Measurement> findByName(String name);
}