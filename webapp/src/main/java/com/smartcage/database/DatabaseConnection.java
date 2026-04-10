package com.smartcage.database;

import com.smartcage.core.AppLogger;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles all database connections and provides prepared statements
 * for interaction with the smart_cage_db.
 */
public class DatabaseConnection {

    /**
     * Obtains a connection from the Tomcat connection pool.
     *
     * @param autoCommit Auto-commit setting for the connection.
     * @return A valid database Connection or throws NullPointerException if unreachable.
     */
    public Connection obtainConnection(boolean autoCommit) throws NullPointerException {
        Connection con = null;
        int maxAttempts = 5;

        for (int i = 0; i < maxAttempts; i++) {
            AppLogger.logDb.info("Attempt {} to connect to the database", i + 1);
            try {
                Context ctx = new InitialContext();
                DataSource ds = (DataSource) ctx.lookup("java:comp/env/jdbc/ConexionMySQL");

                con = ds.getConnection();
                con.setAutoCommit(autoCommit);

                AppLogger.logDb.debug("Database Connection obtained successfully.");
                break;
            } catch (NamingException | SQLException ex) {
                AppLogger.logDb.error("Error getting connection on attempt {}: {}", i + 1, ex.getMessage());
                if (i == maxAttempts - 1) {
                    throw new NullPointerException("SQL connection is null after multiple attempts. Is Tomcat Database Resource configured?");
                }
            }
        }
        return con;
    }

    /**
     * Gracefully closes a given database connection.
     */
    public void closeConnection(Connection con) {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
                AppLogger.logDb.debug("Connection closed successfully.");
            }
        } catch (SQLException e) {
            AppLogger.logDb.error("Error closing connection: {}", e.getMessage());
        }
    }

    /**
     * Helper to retrieve a PreparedStatement.
     */
    public static PreparedStatement getStatement(Connection con, String sql) {
        PreparedStatement ps = null;
        try {
            if (con != null) {
                ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            }
        } catch (SQLException ex) {
            AppLogger.logDb.warn("ERROR creating PreparedStatement: {}", ex.getMessage());
        }
        return ps;
    }

    // ==========================================
    // DATABASE QUERIES (Aligned to the new schema)
    // ==========================================

    public static PreparedStatement getLastMeasurementFromSensor(Connection con) {
        return getStatement(con, "SELECT * FROM measurements WHERE sensor_id = ? ORDER BY recorded_at DESC LIMIT 1;");
    }

    public static PreparedStatement getMeasurementsFromSensor(Connection con) {
        return getStatement(con, "SELECT * FROM measurements WHERE sensor_id = ? ORDER BY recorded_at DESC;");
    }

    public static PreparedStatement insertMeasurement(Connection con) {
        return getStatement(con, "INSERT INTO measurements (recorded_at, sensor_id, cage_id, value) VALUES (NOW(), ?, ?, ?);");
    }

    public static PreparedStatement getSensors(Connection con) {
        return getStatement(con, "SELECT s.*, t.type_name FROM sensors s JOIN sensor_types t ON s.sensor_type_id = t.id WHERE s.cage_id = ?;");
    }

    public static PreparedStatement getActuators(Connection con) {
        return getStatement(con, "SELECT a.*, t.type_name FROM actuators a JOIN actuator_types t ON a.actuator_type_id = t.id WHERE a.cage_id = ?;");
    }

    public static PreparedStatement getCages(Connection con) {
        return getStatement(con, "SELECT * FROM cages;");
    }

    public static PreparedStatement getActivationsFromActuator(Connection con) {
        return getStatement(con, "SELECT * FROM activations WHERE actuator_id = ? ORDER BY recorded_at DESC;");
    }

    public static PreparedStatement insertActivation(Connection con) {
        return getStatement(con, "INSERT INTO activations (recorded_at, actuator_id, cage_id) VALUES (NOW(), ?, ?);");
    }

    public static PreparedStatement insertCage(Connection con) {
        return getStatement(con, "INSERT INTO cages (id, name) VALUES (?, ?);");
    }

    public static PreparedStatement insertSensor(Connection con) {
        return getStatement(con, "INSERT INTO sensors (id, cage_id, sensor_type_id) VALUES (?, ?, ?);");
    }

    public static PreparedStatement insertActuator(Connection con) {
        return getStatement(con, "INSERT INTO actuators (id, cage_id, actuator_type_id) VALUES (?, ?, ?);");
    }

    public static PreparedStatement insertSensorType(Connection con) {
        return getStatement(con, "INSERT INTO sensor_types (id, type_name) VALUES (?, ?);");
    }

    public static PreparedStatement insertActuatorType(Connection con) {
        return getStatement(con, "INSERT INTO actuator_types (id, type_name) VALUES (?, ?);");
    }

    public static PreparedStatement getSensorType(Connection con) {
        return getStatement(con, "SELECT type_name FROM sensor_types WHERE id = ?;");
    }

    public static PreparedStatement getActuatorType(Connection con) {
        return getStatement(con, "SELECT type_name FROM actuator_types WHERE id = ?;");
    }
}
