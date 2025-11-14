public class TokenBucket {
    private final int capacity;
    private final double refillRatePerSecond;
    private double tokens;
    private long lastRefillTimestamp;

    public TokenBucket(int capacity, double refillRatePerSecond) {
        this.capacity = capacity;
        this.refillRatePerSecond = refillRatePerSecond;
        this.tokens = capacity;
        this.lastRefillTimestamp = System.nanoTime();
    }

    public synchronized boolean allowRequest() {
        refillTokens();
        if (tokens >= 1) {
            tokens -= 1;
            return true;
        } else {
            return false;
        }
    }

    private synchronized void refillTokens() {
        long now = System.nanoTime();
        double secondsElapsed = (now - lastRefillTimestamp) / 1_000_000_000.0;
        double tokensToAdd = secondsElapsed * refillRatePerSecond;
        if (tokensToAdd > 0) {
            tokens = Math.min(capacity, tokens + tokensToAdd);
            lastRefillTimestamp = now;
        }
    }

    // Main method to simulate usage
    public static void main(String[] args) throws InterruptedException {
        // Capacity = 5 tokens, refill rate = 2 tokens per second
        TokenBucket bucket = new TokenBucket(5, 2.0);

        // Simulate 20 incoming requests spaced by 300ms
        for (int i = 1; i <= 20; i++) {
            boolean allowed = bucket.allowRequest();
            System.out.printf("Request %2d: %s%n", i, allowed ? "Allowed" : "Denied");
            Thread.sleep(300); // Wait 300ms between each request
        }
    }
}
