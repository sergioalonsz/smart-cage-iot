package com.smartcage.core;

import java.sql.Timestamp;

/**
 * Represents a reading acquired from a sensor.
 */
public class Measurement {
    private int sensorId;
    private int cageId;
    private String value;
    private Timestamp recordedAt;

    public Measurement() {}

    public int getSensorId() { return sensorId; }
    public void setSensorId(int sensorId) { this.sensorId = sensorId; }

    public int getCageId() { return cageId; }
    public void setCageId(int cageId) { this.cageId = cageId; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public Timestamp getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Timestamp recordedAt) { this.recordedAt = recordedAt; }
}
