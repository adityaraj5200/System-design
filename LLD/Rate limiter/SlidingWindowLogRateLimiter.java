import java.util.LinkedList;
import java.util.Queue;

public class SlidingWindowLogRateLimiter {
    private final int maxRequests;
    private final long windowSizeInMillis;
    private final Queue<Long> requestTimestamps;

    public SlidingWindowLogRateLimiter(int maxRequests, long windowSizeInMillis) {
        this.maxRequests = maxRequests;
        this.windowSizeInMillis = windowSizeInMillis;
        this.requestTimestamps = new LinkedList<>();
    }

    public synchronized boolean allowRequest() {
        long now = System.currentTimeMillis();

        // Remove outdated timestamps
        while (!requestTimestamps.isEmpty() && now - requestTimestamps.peek() >= windowSizeInMillis) {
            requestTimestamps.poll();
        }

        if (requestTimestamps.size() < maxRequests) {
            requestTimestamps.add(now);
            return true;
        } else {
            return false;
        }
    }

    // Main method to simulate usage
    public static void main(String[] args) throws InterruptedException {
        // Allow 5 requests per 2 seconds
        SlidingWindowLogRateLimiter limiter = new SlidingWindowLogRateLimiter(5, 2000);

        for (int i = 1; i <= 20; i++) {
            boolean allowed = limiter.allowRequest();
            System.out.printf("Request %2d at %d ms: %s%n", i,
                System.currentTimeMillis() % 100000, allowed ? "Allowed ✅" : "Rejected ❌");
            Thread.sleep(300); // 300ms delay between requests
        }
    }
}
// This code implements a sliding window log rate limiter that allows a specified number of requests within a defined time window.
// The `allowRequest` method checks if the current request can be allowed based on the timestamps of previous requests.
// The main method simulates 20 requests, printing whether each request is allowed or rejected, along with the current time in milliseconds.
// The output will show the request number, the time in milliseconds, and whether the request was allowed or rejected.
// The sliding window log approach allows for more precise control over request rates, as it considers the exact timestamps of requests rather than just counting them within fixed intervals.
// This is useful for scenarios where requests may come in bursts, and you want to ensure that the rate limit is enforced based on the actual timing of requests rather than fixed windows.
// The `Queue<Long>` is used to store the timestamps of requests, and it efficiently removes timestamps that are outside the current sliding window.
// The `synchronized` keyword ensures that the method is thread-safe, allowing multiple threads to safely call `allowRequest` without