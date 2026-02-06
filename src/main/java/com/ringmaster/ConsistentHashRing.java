package com.ringmaster;

//import com.google.common.hash.HashFunction;
//import com.google.common.hash.Hashing;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class ConsistentHashRing<T extends Node> {
    // Mentee Task: Why use Long for the key instead of Integer?
    // (Hint: More space = fewer collisions)
    private static final String NODE_PREFIX = "nodeServer";
    private final TreeMap<Long, T> ring = new TreeMap<>();
    private final int virtualNodeCount;
    private final MessageDigest md5;

    public ConsistentHashRing(int virtualNodeCount, Collection<T> nodes) {
        this.virtualNodeCount = virtualNodeCount;
        try {
            this.md5 = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        for (T node : nodes) {
            addNode(node);
        }
    }

    public void addNode(T node) {
        // Create a unique string like "nodeName0", "nodeName1", "nodeName2"
        for (int i=0; i<this.virtualNodeCount; i++) {
            ring.put(hash(node.toString() + i), node);
        }
    }

    public void removeNode(T node) {
        for (int i=0; i<this.virtualNodeCount; i++) {
            ring.remove(hash(node.toString() + i));
        }
    }

    public T getPrimary(String key) {
        // TODO: Implement the tailMap wrap-around logic
        if (ring.isEmpty()) return null;
        long hash = hash(key);

        // tailMap returns the portion of the tree >= the hash
        SortedMap<Long, T> tailMap = ring.tailMap(hash);

        // If tailMap is empty, we wrap around to the first key in the TreeMap
        long nodeHash = tailMap.isEmpty() ? ring.firstKey() : tailMap.firstKey();
        return ring.get(nodeHash);
    }

    public List<T> getPreferenceList(String key, int numReplicas) {
        List<T> result = new ArrayList<>();
        long hash = hash(key);

        // Get the tail, but we must be ready to wrap around to the start
        SortedMap<Long, T> tailMap = ring.tailMap(hash);
        Iterator<T> it = tailMap.values().iterator();

        while (result.size() < numReplicas) {
            if (!it.hasNext()) {
                // Wrap around: Start again from the beginning of the ring
                it = ring.values().iterator();
            }
            T node = it.next();

            // CRITICAL: Only add if it's a DIFFERENT physical node
            if (!result.contains(node)) {
                result.add(node);
            }

            // Safety break: if we don't have enough physical nodes total
            if (result.size() == this.virtualNodeCount) break;
        }
        return result;
    }

    private Long hash(String key) {
        // hash function
        md5.reset();
        md5.update(key.getBytes());
        byte[] digest = md5.digest();
        // Convert first 8 bytes of MD5 to a long for a 64-bit hash space
        long h = 0;
        for (int i = 0; i < 8; i++) {
            h = (h << 8) | (digest[i] & 0xFF);
        }
        return h;
    }


}
