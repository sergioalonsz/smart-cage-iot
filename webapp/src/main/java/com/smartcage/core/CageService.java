package com.smartcage.core;

import com.smartcage.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Service class that contains business logic and interacts with the database.
 * Replaces the legacy "Logic.java".
 */
public class CageService {

    private final DatabaseConnection dbConnection;

    public CageService() {
        this.dbConnection = new DatabaseConnection();
    }

    /**
     * Retrieves all cages from the database.
     */
    public ArrayList<Cage> getCages() {
        ArrayList<Cage> cages = new ArrayList<>();
        Connection con = dbConnection.obtainConnection(true);
        PreparedStatement ps = DatabaseConnection.getCages(con);

        try {
            if (ps != null) {
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Cage cage = new Cage();
                    cage.setId(rs.getInt("id"));
                    cage.setName(rs.getString("name"));
                    cages.add(cage);
                }
                rs.close();
                ps.close();
            }
        } catch (SQLException e) {
            AppLogger.logDb.warn("Error fetching cages: {}", e.getMessage());
        } finally {
            dbConnection.closeConnection(con);
        }
        return cages;
    }

    /**
     * Retrieves all sensors belonging to a specific cage.
     */
    public ArrayList<Sensor> getSensors(int cageId) {
        ArrayList<Sensor> sensors = new ArrayList<>();
        Connection con = dbConnection.obtainConnection(true);
        PreparedStatement ps = DatabaseConnection.getSensors(con);

        try {
            if (ps != null) {
                ps.setInt(1, cageId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Sensor sensor = new Sensor();
                    sensor.setId(rs.getInt("id"));
                    sensor.setCageId(rs.getInt("cage_id"));
                    sensor.setSensorTypeId(rs.getInt("sensor_type_id"));
                    sensor.setSensorTypeName(rs.getString("type_name"));
                    sensors.add(sensor);
                }
                rs.close();
                ps.close();
            }
        } catch (SQLException e) {
            AppLogger.logDb.warn("Error fetching sensors for cage {}: {}", cageId, e.getMessage());
        } finally {
            dbConnection.closeConnection(con);
        }
        return sensors;
    }

    /**
     * Retrieves all actuators belonging to a specific cage.
     */
    public ArrayList<Actuator> getActuators(int cageId) {
        ArrayList<Actuator> actuators = new ArrayList<>();
        Connection con = dbConnection.obtainConnection(true);
        PreparedStatement ps = DatabaseConnection.getActuators(con);

        try {
            if (ps != null) {
                ps.setInt(1, cageId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Actuator actuator = new Actuator();
                    actuator.setId(rs.getInt("id"));
                    actuator.setCageId(rs.getInt("cage_id"));
                    actuator.setActuatorTypeId(rs.getInt("actuator_type_id"));
                    actuator.setActuatorTypeName(rs.getString("type_name"));
                    actuators.add(actuator);
                }
                rs.close();
                ps.close();
            }
        } catch (SQLException e) {
            AppLogger.logDb.warn("Error fetching actuators for cage {}: {}", cageId, e.getMessage());
        } finally {
            dbConnection.closeConnection(con);
        }
        return actuators;
    }

    /**
     * Retrieves the latest measurement recorded by a specific sensor.
     */
    public Measurement getLastMeasurementFromSensor(int sensorId) {
        Measurement measurement = null;
        Connection con = dbConnection.obtainConnection(true);
        PreparedStatement ps = DatabaseConnection.getLastMeasurementFromSensor(con);

        try {
            if (ps != null) {
                ps.setInt(1, sensorId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    measurement = new Measurement();
                    measurement.setSensorId(rs.getInt("sensor_id"));
                    measurement.setCageId(rs.getInt("cage_id"));
                    measurement.setValue(rs.getString("value"));
                    measurement.setRecordedAt(rs.getTimestamp("recorded_at"));
                }
                rs.close();
                ps.close();
            }
        } catch (SQLException e) {
            AppLogger.logDb.warn("Error fetching last measurement for sensor {}: {}", sensorId, e.getMessage());
        } finally {
            dbConnection.closeConnection(con);
        }
        return measurement;
    }
    
    /**
     * Retrieves all measurements from a specific sensor.
     */
    public ArrayList<Measurement> getMeasurementsFromSensor(int sensorId) {
        ArrayList<Measurement> measurements = new ArrayList<>();
        Connection con = dbConnection.obtainConnection(true);
        PreparedStatement ps = DatabaseConnection.getMeasurementsFromSensor(con);

        try {
            if (ps != null) {
                ps.setInt(1, sensorId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Measurement measurement = new Measurement();
                    measurement.setSensorId(rs.getInt("sensor_id"));
                    measurement.setCageId(rs.getInt("cage_id"));
                    measurement.setValue(rs.getString("value"));
                    measurement.setRecordedAt(rs.getTimestamp("recorded_at"));
                    measurements.add(measurement);
                }
                rs.close();
                ps.close();
            }
        } catch (SQLException e) {
            AppLogger.logDb.warn("Error fetching measurements for sensor {}: {}", sensorId, e.getMessage());
        } finally {
            dbConnection.closeConnection(con);
        }
        return measurements;
    }

    /**
     * Retrieves all activations for a specific actuator.
     */
    public ArrayList<Activation> getActivationsFromActuator(int actuatorId) {
        ArrayList<Activation> activations = new ArrayList<>();
        Connection con = dbConnection.obtainConnection(true);
        PreparedStatement ps = DatabaseConnection.getActivationsFromActuator(con);

        try {
            if (ps != null) {
                ps.setInt(1, actuatorId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Activation act = new Activation();
                    act.setActuatorId(rs.getInt("actuator_id"));
                    act.setCageId(rs.getInt("cage_id"));
                    act.setRecordedAt(rs.getTimestamp("recorded_at"));
                    activations.add(act);
                }
                rs.close();
                ps.close();
            }
        } catch (SQLException e) {
            AppLogger.logDb.warn("Error fetching activations for actuator {}: {}", actuatorId, e.getMessage());
        } finally {
            dbConnection.closeConnection(con);
        }
        return activations;
    }

    /**
     * Records a new measurement from a sensor via MQTT.
     */
    public void recordMeasurement(int sensorId, int cageId, String value) {
        Connection con = dbConnection.obtainConnection(true);
        PreparedStatement ps = DatabaseConnection.insertMeasurement(con);

        try {
            if (ps != null) {
                ps.setInt(1, sensorId);
                ps.setInt(2, cageId);
                ps.setString(3, String.valueOf(value));
                ps.executeUpdate();
                AppLogger.logDb.info("Inserted measurement: sensorId={}, cageId={}, value={}", sensorId, cageId, value);
                ps.close();
            }
        } catch (SQLException e) {
            AppLogger.logDb.error("Error inserting measurement: {}", e.getMessage());
        } finally {
            dbConnection.closeConnection(con);
        }
    }

    /**
     * Records an activation generated by an actuator manually or automatically.
     */
    public void recordActivation(int actuatorId, int cageId) {
        Connection con = dbConnection.obtainConnection(true);
        PreparedStatement ps = DatabaseConnection.insertActivation(con);

        try {
            if (ps != null) {
                ps.setInt(1, actuatorId);
                ps.setInt(2, cageId);
                ps.executeUpdate();
                AppLogger.logDb.info("Inserted activation: actuatorId={}, cageId={}", actuatorId, cageId);
                ps.close();
            }
        } catch (SQLException e) {
            AppLogger.logDb.error("Error inserting activation: {}", e.getMessage());
        } finally {
            dbConnection.closeConnection(con);
        }
    }
}
