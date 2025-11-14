import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class SlidingWindowCounterRateLimiter {
    private final int maxRequests;
    private final long windowSizeInMillis;
    private final long bucketSizeInMillis;
    private final Map<Long, Integer> bucketCounts;

    public SlidingWindowCounterRateLimiter(int maxRequests, long windowSizeInMillis, long bucketSizeInMillis) {
        this.maxRequests = maxRequests;
        this.windowSizeInMillis = windowSizeInMillis;
        this.bucketSizeInMillis = bucketSizeInMillis;
        this.bucketCounts = new HashMap<>();
    }

    public synchronized boolean allowRequest() {
        long now = System.currentTimeMillis();
        long currentBucket = now / bucketSizeInMillis;

        // Clean old buckets
        long boundary = now - windowSizeInMillis;
        long minBucketKey = boundary / bucketSizeInMillis;

        Iterator<Long> it = bucketCounts.keySet().iterator();
        while (it.hasNext()) {
            long bucketKey = it.next();
            if (bucketKey < minBucketKey) {
                it.remove();
            }
        }

        // Sum request counts in active window
        int totalRequests = 0;
        for (int count : bucketCounts.values()) {
            totalRequests += count;
        }

        if (totalRequests < maxRequests) {
            bucketCounts.put(currentBucket, bucketCounts.getOrDefault(currentBucket, 0) + 1);
            return true;
        } else {
            return false;
        }
    }

    // Main method for testing
    public static void main(String[] args) throws InterruptedException {
        // Allow 5 requests per 2 seconds; each bucket is 500ms
        SlidingWindowCounterRateLimiter limiter = new SlidingWindowCounterRateLimiter(5, 2000, 500);

        for (int i = 1; i <= 20; i++) {
            boolean allowed = limiter.allowRequest();
            System.out.printf("Request %2d at %d ms: %s%n", i,
                System.currentTimeMillis() % 100000, allowed ? "Allowed ✅" : "Rejected ❌");
            Thread.sleep(300); // 300ms between requests
        }
    }
}
// This code implements a sliding window counter rate limiter that allows a specified number of requests within a defined time window.
// The `allowRequest` method checks if the current request can be allowed based on the counts of requests in the current and previous buckets.
// The main method simulates 20 requests, printing whether each request is allowed or rejected, along with the current time in milliseconds.
// The output will show the request number, the time in milliseconds, and whether the request was allowed or rejected.
// The sliding window counter approach allows for more precise control over request rates, as it considers the counts of requests in smaller time buckets rather than just counting them within fixed intervals.
// The `Map<Long, Integer>` is used to store the counts of requests in each time bucket, and it efficiently removes counts that are outside the current sliding window.