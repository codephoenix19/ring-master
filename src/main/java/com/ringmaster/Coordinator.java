package com.ringmaster;

import java.util.List;
import java.util.Optional;

public class Coordinator {
    private final ConsistentHashRing<StorageNode> ring;
    private final int replicas;

    public Coordinator(ConsistentHashRing<StorageNode> ring, int replicas) {
        this.ring = ring;
        this.replicas = replicas;
    }

    public boolean put(String key, String value) {
        // Get the top 3 nodes that SHOULD have this data
        int successCount = 0;
        List<StorageNode> preferenceList = ring.getPreferenceList(key, replicas);
        for (StorageNode node : preferenceList) {
            try {
                if (node.isAlive()) {
                    node.save(key, value);
                    successCount++;
                }
            } catch (Exception e) {
                System.err.println("Write failed for node: " + node.getName() + e.toString());
            }
        }
        return successCount >= 2; // to ensure write quorum
    }

    public Optional<String> get(String key) {
        List<StorageNode> preferenceList = ring.getPreferenceList(key, 3);

        for (StorageNode node : preferenceList) {
            try {
                if (node.isAlive()) {
                    String val = node.find(key);
                    if (val != null) return Optional.of(val);
                }
            } catch (Exception e) {
                System.err.println("Read failed for node: " + node.getName() + ", trying next replica...");
            }
        }
        return Optional.empty();
    }
}
