package com.ringmaster;

public interface Node {
    String getName();
    boolean isAlive(); // Chaos Monkey can toggle this!
    void setAlive(boolean alive);
    String toString();
}
