public class FixedWindowCounterRateLimiter {
    private final int maxRequestsPerWindow;
    private final long windowSizeInMillis;

    private int requestCount;
    private long windowStart;

    public FixedWindowCounterRateLimiter(int maxRequestsPerWindow, long windowSizeInMillis) {
        this.maxRequestsPerWindow = maxRequestsPerWindow;
        this.windowSizeInMillis = windowSizeInMillis;
        this.requestCount = 0;
        this.windowStart = System.currentTimeMillis();
    }

    public synchronized boolean allowRequest() {
        long now = System.currentTimeMillis();
        
        // If current time is outside the window, reset counter
        if (now - windowStart >= windowSizeInMillis) {
            windowStart = now;
            requestCount = 0;
        }

        if (requestCount < maxRequestsPerWindow) {
            requestCount++;
            return true;
        } else {
            return false;
        }
    }

    // Main method to simulate usage
    public static void main(String[] args) throws InterruptedException {
        // Allow 5 requests per 2 seconds
        FixedWindowCounterRateLimiter rateLimiter = new FixedWindowCounterRateLimiter(5, 2000);

        // Simulate 20 requests with 300ms delay
        for (int i = 1; i <= 20; i++) {
            boolean allowed = rateLimiter.allowRequest();
            System.out.printf("Request %2d at %d ms: %s%n", i, 
                System.currentTimeMillis() % 100000, allowed ? "Allowed ✅" : "Rejected ❌");
            Thread.sleep(300);
        }
    }
}
// This code implements a fixed window rate limiter that allows a specified number of requests within a defined time window.
// The `allowRequest` method checks if the current request can be allowed based on the request count and the time elapsed since the last reset.
// The main method simulates 20 requests, printing whether each request is allowed or rejected, along with the current time in milliseconds.
// The output will show the request number, the time in milliseconds, and whether the request was allowed or rejected.