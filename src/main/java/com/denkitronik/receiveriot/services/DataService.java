package com.denkitronik.receiveriot.services;

import com.denkitronik.receiveriot.entities.DataEntity;
import com.denkitronik.receiveriot.entities.Device;
import com.denkitronik.receiveriot.entities.Measurement;
import com.denkitronik.receiveriot.repositories.DataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.ZonedDateTime;

@Service
@RequiredArgsConstructor
public class DataService {
    private final DataRepository dataRepository;

    public void createData(float value, Device device, Measurement variable, ZonedDateTime instante) {
        DataEntity data = new DataEntity();
        data.setVariableValue(value);
        data.setDevice(device);
        data.setVariable(variable);
        data.setBaseTime(instante);
        data.setUnixTime(instante.toInstant().toEpochMilli());
        dataRepository.save(data);
    }
}