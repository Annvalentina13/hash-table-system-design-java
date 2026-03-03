import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class DistributedRateLimiter {

    // Token Bucket class
    static class TokenBucket {
        private final int maxTokens;
        private final int refillRatePerSecond;
        private AtomicInteger tokens;
        private long lastRefillTime;

        public TokenBucket(int maxTokens, int refillRatePerSecond) {
            this.maxTokens = maxTokens;
            this.refillRatePerSecond = refillRatePerSecond;
            this.tokens = new AtomicInteger(maxTokens);
            this.lastRefillTime = System.currentTimeMillis();
        }

        // Refill tokens based on time passed
        private synchronized void refill() {
            long currentTime = System.currentTimeMillis();
            long elapsedTime = (currentTime - lastRefillTime) / 1000;

            if (elapsedTime > 0) {
                int tokensToAdd = (int) (elapsedTime * refillRatePerSecond);
                int newTokenCount = Math.min(maxTokens, tokens.get() + tokensToAdd);
                tokens.set(newTokenCount);
                lastRefillTime = currentTime;
            }
        }

        public synchronized boolean allowRequest() {
            refill();

            if (tokens.get() > 0) {
                tokens.decrementAndGet();
                return true;
            }
            return false;
        }

        public int getRemainingTokens() {
            refill();
            return tokens.get();
        }

        public long getResetTimeSeconds() {
            return (maxTokens - tokens.get()) / refillRatePerSecond;
        }
    }

    // clientId -> TokenBucket
    private ConcurrentHashMap<String, TokenBucket> clientBuckets;

    private final int limitPerHour = 1000;
    private final int refillPerSecond = 1000 / 3600; // refill evenly across hour

    public DistributedRateLimiter() {
        clientBuckets = new ConcurrentHashMap<>();
    }

    public String checkRateLimit(String clientId) {

        TokenBucket bucket = clientBuckets.computeIfAbsent(
                clientId,
                id -> new TokenBucket(limitPerHour, 1) // refill 1 per sec approx
        );

        if (bucket.allowRequest()) {
            return "Allowed (" + bucket.getRemainingTokens() + " requests remaining)";
        } else {
            return "Denied (0 requests remaining, retry after "
                    + bucket.getResetTimeSeconds() + " seconds)";
        }
    }

    public void getRateLimitStatus(String clientId) {
        TokenBucket bucket = clientBuckets.get(clientId);

        if (bucket == null) {
            System.out.println("No usage yet for client.");
            return;
        }

        int used = limitPerHour - bucket.getRemainingTokens();

        System.out.println("{used: " + used +
                ", limit: " + limitPerHour +
                ", remaining: " + bucket.getRemainingTokens() + "}");
    }

    // Simulation
    public static void main(String[] args) {

        DistributedRateLimiter rateLimiter = new DistributedRateLimiter();

        String client = "abc123";

        for (int i = 1; i <= 1005; i++) {
            String result = rateLimiter.checkRateLimit(client);

            if (i > 995) {
                System.out.println(result);
            }
        }

        rateLimiter.getRateLimitStatus(client);
    }
}