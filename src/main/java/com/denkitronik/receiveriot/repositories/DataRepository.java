package com.denkitronik.receiveriot.repositories;

import com.denkitronik.receiveriot.entities.DataEntity;
import com.denkitronik.receiveriot.entities.DataEntityId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DataRepository extends JpaRepository<DataEntity, DataEntityId> {
}