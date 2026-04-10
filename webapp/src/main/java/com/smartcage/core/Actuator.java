package com.smartcage.core;

/**
 * Model representing an Actuator (e.g., motor, light) attached to a Cage.
 */
public class Actuator {
    private int id;
    private int cageId;
    private int actuatorTypeId;
    private String actuatorTypeName;

    public Actuator() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCageId() { return cageId; }
    public void setCageId(int cageId) { this.cageId = cageId; }

    public int getActuatorTypeId() { return actuatorTypeId; }
    public void setActuatorTypeId(int actuatorTypeId) { this.actuatorTypeId = actuatorTypeId; }

    public String getActuatorTypeName() { return actuatorTypeName; }
    public void setActuatorTypeName(String actuatorTypeName) { this.actuatorTypeName = actuatorTypeName; }
}
