import java.util.*;
import java.util.concurrent.*;

public class RealTimeAnalyticsDashboard {

    // pageUrl -> total visit count
    private ConcurrentHashMap<String, Integer> pageViews;

    // pageUrl -> unique users
    private ConcurrentHashMap<String, Set<String>> uniqueVisitors;

    // source -> count
    private ConcurrentHashMap<String, Integer> trafficSources;

    public RealTimeAnalyticsDashboard() {
        pageViews = new ConcurrentHashMap<>();
        uniqueVisitors = new ConcurrentHashMap<>();
        trafficSources = new ConcurrentHashMap<>();

        startDashboardUpdater();
    }

    // Process incoming page view event
    public void processEvent(String url, String userId, String source) {

        // Increment page view count
        pageViews.merge(url, 1, Integer::sum);

        // Track unique visitors
        uniqueVisitors
                .computeIfAbsent(url, k -> ConcurrentHashMap.newKeySet())
                .add(userId);

        // Track traffic source
        trafficSources.merge(source, 1, Integer::sum);
    }

    // Get Top 10 Pages
    private List<Map.Entry<String, Integer>> getTopPages() {

        PriorityQueue<Map.Entry<String, Integer>> minHeap =
                new PriorityQueue<>(Map.Entry.comparingByValue());

        for (Map.Entry<String, Integer> entry : pageViews.entrySet()) {
            minHeap.offer(entry);
            if (minHeap.size() > 10) {
                minHeap.poll();
            }
        }

        List<Map.Entry<String, Integer>> topPages = new ArrayList<>(minHeap);
        topPages.sort((a, b) -> b.getValue() - a.getValue());

        return topPages;
    }

    // Display dashboard
    public void displayDashboard() {

        System.out.println("\n===== REAL-TIME DASHBOARD =====");

        System.out.println("\nTop Pages:");
        List<Map.Entry<String, Integer>> topPages = getTopPages();

        for (int i = 0; i < topPages.size(); i++) {
            String url = topPages.get(i).getKey();
            int totalViews = topPages.get(i).getValue();
            int uniqueCount = uniqueVisitors.get(url).size();

            System.out.println((i + 1) + ". " + url +
                    " - " + totalViews + " views (" +
                    uniqueCount + " unique)");
        }

        System.out.println("\nTraffic Sources:");
        int totalTraffic = trafficSources.values().stream().mapToInt(i -> i).sum();

        for (String source : trafficSources.keySet()) {
            int count = trafficSources.get(source);
            double percentage = (count * 100.0) / totalTraffic;

            System.out.printf("%s: %.2f%%\n", source, percentage);
        }

        System.out.println("================================\n");
    }

    // Update dashboard every 5 seconds
    private void startDashboardUpdater() {

        ScheduledExecutorService scheduler =
                Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(() -> {
            displayDashboard();
        }, 5, 5, TimeUnit.SECONDS);
    }

    // MAIN METHOD (Simulation)
    public static void main(String[] args) throws InterruptedException {

        RealTimeAnalyticsDashboard dashboard =
                new RealTimeAnalyticsDashboard();

        String[] urls = {
                "/article/breaking-news",
                "/sports/championship",
                "/tech/ai-trends",
                "/entertainment/movies"
        };

        String[] sources = {"google", "facebook", "direct", "twitter"};

        Random random = new Random();

        // Simulate 1 million events (fast simulation)
        for (int i = 0; i < 100000; i++) {

            String url = urls[random.nextInt(urls.length)];
            String user = "user_" + random.nextInt(50000);
            String source = sources[random.nextInt(sources.length)];

            dashboard.processEvent(url, user, source);
        }

        // Keep program running
        Thread.sleep(20000);
    }
}