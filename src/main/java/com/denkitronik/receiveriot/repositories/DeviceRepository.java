package com.denkitronik.receiveriot.repositories;

import com.denkitronik.receiveriot.entities.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    Optional<Device> findByName(String name);
}