package com.smartcage.core;

/**
 * Model representing a generic IoT sensor attached to a Cage.
 */
public class Sensor {
    private int id;
    private int cageId;
    private int sensorTypeId;
    private String sensorTypeName;

    public Sensor() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCageId() { return cageId; }
    public void setCageId(int cageId) { this.cageId = cageId; }

    public int getSensorTypeId() { return sensorTypeId; }
    public void setSensorTypeId(int sensorTypeId) { this.sensorTypeId = sensorTypeId; }

    public String getSensorTypeName() { return sensorTypeName; }
    public void setSensorTypeName(String sensorTypeName) { this.sensorTypeName = sensorTypeName; }
}
