public class LeakyBucket {
    private final int capacity;
    private final double leakRatePerSecond; // number of requests processed per second
    private double waterLevel; // current number of pending requests
    private long lastLeakTimestamp;

    public LeakyBucket(int capacity, double leakRatePerSecond) {
        this.capacity = capacity;
        this.leakRatePerSecond = leakRatePerSecond;
        this.waterLevel = 0;
        this.lastLeakTimestamp = System.nanoTime();
    }

    public synchronized boolean allowRequest() {
        leakWater();

        if (waterLevel < capacity) {
            waterLevel += 1;
            return true;
        } else {
            return false;
        }
    }

    private synchronized void leakWater() {
        long now = System.nanoTime();
        double secondsElapsed = (now - lastLeakTimestamp) / 1_000_000_000.0;
        double leaked = secondsElapsed * leakRatePerSecond;

        if (leaked > 0) {
            waterLevel = Math.max(0, waterLevel - leaked);
            lastLeakTimestamp = now;
        }
    }

    // Main method for simulation
    public static void main(String[] args) throws InterruptedException {
        // Bucket can hold 5 requests, and leaks at 1 request per second
        LeakyBucket bucket = new LeakyBucket(5, 1.0);

        // Simulate 20 requests coming every 300ms
        for (int i = 1; i <= 20; i++) {
            boolean allowed = bucket.allowRequest();
            System.out.printf("Request %2d: %s%n", i, allowed ? "Allowed" : "Dropped");
            Thread.sleep(300); // 300ms interval between requests
        }
    }
}
