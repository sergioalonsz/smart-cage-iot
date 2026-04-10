package com.smartcage.core;

import java.sql.Timestamp;

/**
 * Represents an activation log for an actuator.
 */
public class Activation {
    private int actuatorId;
    private int cageId;
    private Timestamp recordedAt;

    public Activation() {}

    public int getActuatorId() { return actuatorId; }
    public void setActuatorId(int actuatorId) { this.actuatorId = actuatorId; }

    public int getCageId() { return cageId; }
    public void setCageId(int cageId) { this.cageId = cageId; }

    public Timestamp getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Timestamp recordedAt) { this.recordedAt = recordedAt; }
}
