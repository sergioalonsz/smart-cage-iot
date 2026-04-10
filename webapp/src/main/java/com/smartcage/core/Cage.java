package com.smartcage.core;

/**
 * Model representing a physical smart cage.
 */
public class Cage {
    private int id;
    private String name;
    
    public Cage() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
