package com.denkitronik.receiveriot.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Entity
@Table(name = "data")
@IdClass(DataEntityId.class)
@Getter @Setter
public class DataEntity {

    @Id
    @Column(name = "unix_time", nullable = false)
    private Long unixTime;

    private float variableValue;
    private ZonedDateTime baseTime;

    @Id 
    @ManyToOne
    @JoinColumn(name = "variable_id")
    private Measurement variable;

    @Id 
    @ManyToOne
    @JoinColumn(name = "device_id")
    private Device device;

    @PrePersist
    public void prePersist() {
        if (this.baseTime == null) {
            this.baseTime = ZonedDateTime.now(ZoneId.of("America/Bogota"));
        }
        if (this.unixTime == null) {
            this.unixTime = this.baseTime.toInstant().toEpochMilli();
        }
    }
}