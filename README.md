# ring-master: Resilient Consistent Hashing Simulation

RingMaster is a Java-based implementation of a **Consistent Hashing Ring** with **N-Replication** and **Quorum-based Coordination**. It mimics the architecture used by distributed powerhouses like **Amazon DynamoDB** and **Akamai CDN**.



## 🚀 The Architecture
The project is divided into three distinct layers to simulate a real distributed environment:
* **The Ring (`ConsistentHashRing.java`)**: Manages the mathematical placement of nodes using a `TreeMap` and MurmurHash3. It handles virtual nodes to ensure even data distribution.
* **The Storage (`StorageNode.java`)**: Represents a physical server with its own local memory and a "health" status.
* **The Coordinator (`Coordinator.java`)**: The entry point for all requests. It manages the **Preference List** and ensures that data is replicated across multiple nodes for high availability.

## 🐒 Chaos Monkey Testing
We don't just hope the system works; we try to break it. The included test suite simulates:
1.  **Node Failure**: Killing the primary owner of a key to verify automatic failover to replicas.
2.  **Quorum Loss**: Verifying system behavior when too many nodes in a preference list fail.
3.  **Virtual Node Balancing**: Ensuring keys are spread across the hash space.

## 📊 Simulation Results
| Scenario | Status | Result |
| :--- | :--- | :--- |
| Standard Write (RF=3) | ✅ PASS | Data written to 3 unique physical nodes. |
| Primary Node Failure | ✅ PASS | Coordinator successfully failed over to Replica 1. |
| Double Node Failure | ✅ PASS | Coordinator successfully failed over to Replica 2. |
| Total Partition | ❌ FAIL | System gracefully returns `Optional.empty()` as expected. |

## 🛠️ How to Run
1.  **Clone the repo**: `git clone <your-repo-url>`
2.  **Open in IntelliJ**: Import as a Maven project.
3.  **Run Tests**: Right-click `src/test/java/com/ringmaster/ChaosResiliencyTest.java` and select **Run**.

## 📈 Further Improvements
* **Weighted Nodes**: Allow "Beefy" servers to have a higher weight (more virtual nodes) than "Tiny" servers.
* **Gossip Protocol**: Implement a background thread where nodes "talk" to each other to detect failures instead of relying on the Coordinator.
* **Persistent Storage**: Replace the `HashMap` in `StorageNode` with actual file I/O to simulate a real database.
* **MurmurHash3 Optimization**: Upgrade from 128-bit to a faster 32-bit MurmurHash for low-latency routing.

## Note
LLM was used to generate the readme file
