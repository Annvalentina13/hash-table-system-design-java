import java.util.*;
import java.util.concurrent.*;

public class DNSCacheSystem {

    // Custom DNS Entry
    static class DNSEntry {
        String domain;
        String ipAddress;
        long expiryTime;   // in milliseconds

        DNSEntry(String domain, String ipAddress, long ttlSeconds) {
            this.domain = domain;
            this.ipAddress = ipAddress;
            this.expiryTime = System.currentTimeMillis() + (ttlSeconds * 1000);
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    // LRU Cache using LinkedHashMap
    private final LinkedHashMap<String, DNSEntry> cache;

    private final int maxSize;

    private long hits = 0;
    private long misses = 0;
    private long totalLookupTime = 0;

    public DNSCacheSystem(int maxSize) {
        this.maxSize = maxSize;

        // accessOrder = true enables LRU
        this.cache = new LinkedHashMap<String, DNSEntry>(maxSize, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                return size() > DNSCacheSystem.this.maxSize;
            }
        };

        startCleanupThread();
    }

    // Resolve domain
    public synchronized String resolve(String domain) {

        long startTime = System.nanoTime();

        if (cache.containsKey(domain)) {
            DNSEntry entry = cache.get(domain);

            if (!entry.isExpired()) {
                hits++;
                totalLookupTime += (System.nanoTime() - startTime);
                return "Cache HIT → " + entry.ipAddress;
            } else {
                cache.remove(domain);  // Remove expired entry
            }
        }

        // Cache MISS
        misses++;
        String ip = queryUpstreamDNS(domain);
        cache.put(domain, new DNSEntry(domain, ip, 5)); // TTL 5 sec (demo)

        totalLookupTime += (System.nanoTime() - startTime);
        return "Cache MISS → Queried upstream → " + ip;
    }

    // Simulate upstream DNS query
    private String queryUpstreamDNS(String domain) {
        try {
            Thread.sleep(100); // Simulate 100ms network delay
        } catch (InterruptedException ignored) {}

        // Generate fake IP
        return "172.217." + new Random().nextInt(255) + "." + new Random().nextInt(255);
    }

    // Cleanup expired entries periodically
    private void startCleanupThread() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(() -> {
            synchronized (DNSCacheSystem.this) {
                Iterator<Map.Entry<String, DNSEntry>> iterator = cache.entrySet().iterator();
                while (iterator.hasNext()) {
                    if (iterator.next().getValue().isExpired()) {
                        iterator.remove();
                    }
                }
            }
        }, 5, 5, TimeUnit.SECONDS);
    }

    // Cache statistics
    public void getCacheStats() {
        long totalRequests = hits + misses;
        double hitRate = totalRequests == 0 ? 0 : (hits * 100.0) / totalRequests;
        double avgLookupTime = totalRequests == 0 ? 0 :
                (totalLookupTime / 1_000_000.0) / totalRequests;

        System.out.println("\n--- Cache Statistics ---");
        System.out.println("Total Requests: " + totalRequests);
        System.out.println("Hits: " + hits);
        System.out.println("Misses: " + misses);
        System.out.printf("Hit Rate: %.2f%%\n", hitRate);
        System.out.printf("Average Lookup Time: %.2f ms\n", avgLookupTime);
    }

    // Main method (Test)
    public static void main(String[] args) throws InterruptedException {

        DNSCacheSystem dnsCache = new DNSCacheSystem(3);

        System.out.println(dnsCache.resolve("google.com"));
        System.out.println(dnsCache.resolve("google.com"));
        System.out.println(dnsCache.resolve("openai.com"));
        System.out.println(dnsCache.resolve("github.com"));

        // Trigger LRU eviction
        System.out.println(dnsCache.resolve("stackoverflow.com"));

        // Wait for TTL to expire
        Thread.sleep(6000);

        System.out.println(dnsCache.resolve("google.com"));

        dnsCache.getCacheStats();
    }
}