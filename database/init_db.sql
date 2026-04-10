-- ======================================================================
-- Smart Cage (Jaula Inteligente) Database Initialization Script
-- ======================================================================

CREATE DATABASE IF NOT EXISTS smart_cage_db;
USE smart_cage_db;

-- 1) Cages
CREATE TABLE cages (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

-- 2) Types definition
CREATE TABLE sensor_types (
    id INT PRIMARY KEY,
    type_name VARCHAR(50) NOT NULL
);

CREATE TABLE actuator_types (
    id INT PRIMARY KEY,
    type_name VARCHAR(50) NOT NULL
);

-- 3) Devices
CREATE TABLE sensors (
    id INT PRIMARY KEY,
    cage_id INT NOT NULL,
    sensor_type_id INT NOT NULL,
    FOREIGN KEY (cage_id) REFERENCES cages(id) ON DELETE CASCADE,
    FOREIGN KEY (sensor_type_id) REFERENCES sensor_types(id) ON DELETE CASCADE
);

CREATE TABLE actuators (
    id INT PRIMARY KEY,
    cage_id INT NOT NULL,
    actuator_type_id INT NOT NULL,
    FOREIGN KEY (cage_id) REFERENCES cages(id) ON DELETE CASCADE,
    FOREIGN KEY (actuator_type_id) REFERENCES actuator_types(id) ON DELETE CASCADE
);

-- 4) Historical Logs
CREATE TABLE measurements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    recorded_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    sensor_id INT NOT NULL,
    cage_id INT NOT NULL,
    value VARCHAR(100) NOT NULL,
    FOREIGN KEY (sensor_id) REFERENCES sensors(id) ON DELETE CASCADE,
    FOREIGN KEY (cage_id) REFERENCES cages(id) ON DELETE CASCADE
);

CREATE TABLE activations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    recorded_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    actuator_id INT NOT NULL,
    cage_id INT NOT NULL,
    FOREIGN KEY (actuator_id) REFERENCES actuators(id) ON DELETE CASCADE,
    FOREIGN KEY (cage_id) REFERENCES cages(id) ON DELETE CASCADE
);