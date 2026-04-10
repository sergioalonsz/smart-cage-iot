package com.smartcage.tests;

import com.smartcage.core.CageService;

/**
 * Utility script to seed the database with synthetic data.
 * Replaces the old legacy "Cosa.java".
 */
public class DataSeeder {
    
    public static void main(String[] args) {
        System.out.println("Beginning Smart Cage Data Seeder...");
        CageService service = new CageService();
        
        System.out.println("Inserting synthetic measurements...");
        // Example: Sensor 1 (Water Level), Cage 1
        service.recordMeasurement(1, 1, "High");
        service.recordMeasurement(1, 1, "Medium");
        
        // Example: Sensor 2 (Food Pressure), Cage 1
        service.recordMeasurement(2, 1, "Low");
        
        // Example: Actuator 1 (Motor), Cage 1
        service.recordActivation(1, 1);
        
        System.out.println("Seeding complete!");
    }
}
