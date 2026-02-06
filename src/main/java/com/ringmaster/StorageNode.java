package com.ringmaster;

import java.util.HashMap;
import java.util.Map;

public class StorageNode implements Node {
    private final String name;
    private boolean alive = true;
    Map<String, String> localStorage = new HashMap<>();

    public StorageNode(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isAlive() {
        return alive;
    }

    @Override
    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public void save(String key, String value) {
        if (!alive) throw new RuntimeException("Node " + name + " is down!");
        localStorage.put(key, value);
    }

    // Simulates reading from disk
    public String find(String key) {
        if (!alive) throw new RuntimeException("Node " + name + " is down!");
        return localStorage.get(key);
    }
}
