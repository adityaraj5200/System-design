import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class ConsistentHashing {

    private int virtualNodes;
    // hash → real node
    private TreeMap<Long, String> hashRing = new TreeMap<>();

    public ConsistentHashing(int vNodes) {
        this.virtualNodes = vNodes;
    }

    // Generate 32-bit hash from string using MD5
    private long getHash(String key) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(key.getBytes());

            long hash = 0;
            for (int i = 0; i < 4; i++) {
                hash = (hash << 8) | (digest[i] & 0xFF);
            }
            return hash;

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // Add a real node with virtual nodes
    public void addNode(String nodeId) {
        for (int i = 0; i < virtualNodes; i++) {
            String vnode = nodeId + "#VN" + i;
            long hash = getHash(vnode);
            hashRing.put(hash, nodeId);
        }
        System.out.println("Added node: " + nodeId);
    }

    // Remove a node
    public void removeNode(String nodeId) {
        for (int i = 0; i < virtualNodes; i++) {
            String vnode = nodeId + "#VN" + i;
            long hash = getHash(vnode);
            hashRing.remove(hash);
        }
        System.out.println("Removed node: " + nodeId);
    }

    // Get the node responsible for a given key
    public String getNode(String key) {
        if (hashRing.isEmpty()) return "";

        long hash = getHash(key);
        Map.Entry<Long, String> entry = hashRing.ceilingEntry(hash);

        if (entry == null) {
            return hashRing.firstEntry().getValue();
        }
        return entry.getValue();
    }

    // Debug: print hash ring
    public void printHashRing() {
        System.out.println("\nHash Ring State:");
        for (Map.Entry<Long, String> entry : hashRing.entrySet()) {
            System.out.println(entry.getKey() + " → " + entry.getValue());
        }
    }

    // Main method (equivalent to C++ main)
    public static void main(String[] args) {
        ConsistentHashing ch = new ConsistentHashing(10); // 10 virtual nodes

        ch.addNode("NodeA");
        ch.addNode("NodeB");
        ch.addNode("NodeC");

        List<String> keys = Arrays.asList(
                "apple", "banana", "mango", "grapes", "pineapple", "avocado"
        );

        System.out.println("\nKey to Node Mapping:");
        for (String key : keys) {
            System.out.println(key + " → " + ch.getNode(key));
        }

        ch.printHashRing();

        ch.removeNode("NodeB");

        System.out.println("\nAfter removing NodeB:");
        for (String key : keys) {
            System.out.println(key + " → " + ch.getNode(key));
        }
    }
}
