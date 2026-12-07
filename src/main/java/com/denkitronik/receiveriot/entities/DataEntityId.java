package com.denkitronik.receiveriot.entities;

import java.io.Serializable;
import java.util.Objects;

public class DataEntityId implements Serializable {
    private Long unixTime;
    private Long variable;
    private Long device;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DataEntityId that = (DataEntityId) o;
        return Objects.equals(unixTime, that.unixTime) &&
               Objects.equals(variable, that.variable) &&
               Objects.equals(device, that.device);
    }

    @Override
    public int hashCode() {
        return Objects.hash(unixTime, variable, device);
    }
}