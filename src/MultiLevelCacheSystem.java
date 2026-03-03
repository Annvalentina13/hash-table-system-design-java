import java.util.*;

public class MultiLevelCacheSystem {

    static class Video {
        String videoId;
        String content;

        Video(String videoId, String content) {
            this.videoId = videoId;
            this.content = content;
        }
    }

    // L1 Cache (Memory) - 10,000 capacity
    private LinkedHashMap<String, Video> l1Cache;

    // L2 Cache (SSD simulated) - 100,000 capacity
    private LinkedHashMap<String, Video> l2Cache;

    // L3 Database (Simulated full storage)
    private HashMap<String, Video> database;

    private int L1_CAPACITY = 10000;
    private int L2_CAPACITY = 100000;

    // Stats
    private long l1Hits = 0;
    private long l2Hits = 0;
    private long l3Hits = 0;
    private long totalRequests = 0;
    private long totalTime = 0;

    public MultiLevelCacheSystem() {

        l1Cache = new LinkedHashMap<>(L1_CAPACITY, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, Video> eldest) {
                return size() > L1_CAPACITY;
            }
        };

        l2Cache = new LinkedHashMap<>(L2_CAPACITY, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, Video> eldest) {
                return size() > L2_CAPACITY;
            }
        };

        database = new HashMap<>();

        // Preload database
        for (int i = 1; i <= 200000; i++) {
            database.put("video_" + i,
                    new Video("video_" + i, "Content of video " + i));
        }
    }

    // Get Video
    public synchronized Video getVideo(String videoId) {

        long start = System.nanoTime();
        totalRequests++;

        // Check L1
        if (l1Cache.containsKey(videoId)) {
            l1Hits++;
            simulateDelay(1); // 1ms
            totalTime += (System.nanoTime() - start);
            return l1Cache.get(videoId);
        }

        // Check L2
        if (l2Cache.containsKey(videoId)) {
            l2Hits++;
            simulateDelay(5); // 5ms

            // Promote to L1
            Video video = l2Cache.get(videoId);
            l1Cache.put(videoId, video);

            totalTime += (System.nanoTime() - start);
            return video;
        }

        // Fetch from L3 (Database)
        l3Hits++;
        simulateDelay(150); // 150ms
        Video video = database.get(videoId);

        if (video != null) {
            l2Cache.put(videoId, video); // Add to L2
        }

        totalTime += (System.nanoTime() - start);
        return video;
    }

    // Invalidate video (content update)
    public synchronized void invalidate(String videoId) {
        l1Cache.remove(videoId);
        l2Cache.remove(videoId);
        database.remove(videoId);
        System.out.println("Video " + videoId + " invalidated.");
    }

    // Statistics
    public void getStatistics() {

        double l1Rate = (l1Hits * 100.0) / totalRequests;
        double l2Rate = (l2Hits * 100.0) / totalRequests;
        double l3Rate = (l3Hits * 100.0) / totalRequests;
        double avgTime = (totalTime / 1_000_000.0) / totalRequests;

        System.out.println("\n--- Cache Statistics ---");
        System.out.printf("L1 Hit Rate: %.2f%%\n", l1Rate);
        System.out.printf("L2 Hit Rate: %.2f%%\n", l2Rate);
        System.out.printf("L3 Hit Rate: %.2f%%\n", l3Rate);
        System.out.printf("Overall Avg Time: %.2f ms\n", avgTime);
    }

    private void simulateDelay(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {}
    }

    // MAIN METHOD
    public static void main(String[] args) {

        MultiLevelCacheSystem cacheSystem =
                new MultiLevelCacheSystem();

        System.out.println("Request 1: video_123");
        cacheSystem.getVideo("video_123");

        System.out.println("Request 2: video_123");
        cacheSystem.getVideo("video_123");

        System.out.println("Request 3: video_99999");
        cacheSystem.getVideo("video_99999");

        System.out.println("Request 4: video_123");
        cacheSystem.getVideo("video_123");

        cacheSystem.getStatistics();
    }
}