package com.smartcage.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Centralized logging utility.
 */
public class AppLogger {
    public static final Logger log = LogManager.getLogger("GeneralLogger");
    public static final Logger logMqtt = LogManager.getLogger("MQTTLogger");
    public static final Logger logDb = LogManager.getLogger("DBLogger");
}
