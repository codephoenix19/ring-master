package com.ringmaster;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class ChaosResiliencyTest {
    private ConsistentHashRing<StorageNode> ring;
    private Coordinator coordinator;

    @BeforeEach
    void setup() {
        // Initialize 5 physical nodes
        List<StorageNode> physicalNodes = Arrays.asList(
                new StorageNode("Node_A"), new StorageNode("Node_B"),
                new StorageNode("Node_C"), new StorageNode("Node_D"),
                new StorageNode("Node_E")
        );

        // Ring with 100 virtual nodes per physical node for even distribution
        ring = new ConsistentHashRing<>(100, physicalNodes);
        coordinator = new Coordinator(ring, 3); // Replication Factor = 3
    }

    @Test
    void testStandardWriteAndRead() {
        String key = "user_123";
        String value = "session_data_xyz";

        assertTrue(coordinator.put(key, value), "Initial write should succeed");
        assertEquals(Optional.of(value), coordinator.get(key), "Read should match written value");
    }

    @Test
    void testChaosMonkey_PrimaryNodeDown() {
        String key = "critical_data";
        String value = "stay_alive";

        coordinator.put(key, value);

        // Identify who currently owns this key
        List<StorageNode> prefList = ring.getPreferenceList(key, 3);
        StorageNode primary = prefList.get(0);

        // CHAOS: Kill the primary node
        System.out.println("Chaos Monkey killing primary: " + primary.getName());
        primary.setAlive(false);

        // VALIDATION: System should transparently fetch from the first replica (prefList[1])
        Optional<String> result = coordinator.get(key);
        assertTrue(result.isPresent(), "Data should still be accessible via replicas");
        assertEquals(value, result.get());
    }

    @Test
    void testChaosMonkey_QuorumFailure() {
        String key = "ultra_secure_key";
        coordinator.put(key, "data");

        List<StorageNode> prefList = ring.getPreferenceList(key, 3);

        // CHAOS: Kill 3 out of 3 replicas
        for (StorageNode node : prefList) {
            node.setAlive(false);
        }

        // VALIDATION: System should fail gracefully
        Optional<String> result = coordinator.get(key);
        assertFalse(result.isPresent(), "Data should be unreachable if all replicas are down");
    }

    @Test
    void testEdgeCase_EmptyRing() {
        ConsistentHashRing<StorageNode> emptyRing = new ConsistentHashRing<>(10, List.of());
        Coordinator emptyCoord = new Coordinator(emptyRing, 3);

        assertFalse(emptyCoord.put("key", "val"), "Should not crash on empty ring");
        assertTrue(emptyCoord.get("key").isEmpty());
    }
}