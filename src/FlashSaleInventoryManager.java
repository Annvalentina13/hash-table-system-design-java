import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class FlashSaleInventoryManager {

    // Stores productId -> stock
    private ConcurrentHashMap<String, AtomicInteger> stockMap;

    // Stores productId -> waiting list (FIFO)
    private ConcurrentHashMap<String, ConcurrentLinkedQueue<Integer>> waitingList;

    public FlashSaleInventoryManager() {
        stockMap = new ConcurrentHashMap<>();
        waitingList = new ConcurrentHashMap<>();
    }

    // Add product with initial stock
    public void addProduct(String productId, int stock) {
        stockMap.put(productId, new AtomicInteger(stock));
        waitingList.put(productId, new ConcurrentLinkedQueue<>());
    }

    // Check stock instantly (O(1))
    public int checkStock(String productId) {
        AtomicInteger stock = stockMap.get(productId);
        return stock != null ? stock.get() : 0;
    }

    // Purchase item (Thread-safe)
    public String purchaseItem(String productId, int userId) {

        AtomicInteger stock = stockMap.get(productId);

        if (stock == null) {
            return "Product not found";
        }

        while (true) {
            int currentStock = stock.get();

            if (currentStock <= 0) {
                // Add user to waiting list
                ConcurrentLinkedQueue<Integer> queue = waitingList.get(productId);
                queue.add(userId);
                return "Out of stock. Added to waiting list. Position #" + queue.size();
            }

            // Atomic decrement
            if (stock.compareAndSet(currentStock, currentStock - 1)) {
                return "User " + userId + " purchased successfully. Remaining stock: " + (currentStock - 1);
            }
        }
    }

    // Get waiting list
    public List<Integer> getWaitingList(String productId) {
        return new ArrayList<>(waitingList.get(productId));
    }

    // MAIN METHOD (Simulation)
    public static void main(String[] args) throws InterruptedException {

        FlashSaleInventoryManager manager = new FlashSaleInventoryManager();

        String product = "IPHONE15_256GB";

        manager.addProduct(product, 100);

        System.out.println("Initial Stock: " + manager.checkStock(product));

        // Simulate 50,000 concurrent buyers
        int totalUsers = 50000;

        ExecutorService executor = Executors.newFixedThreadPool(200);

        for (int i = 1; i <= totalUsers; i++) {
            int userId = i;
            executor.submit(() -> {
                manager.purchaseItem(product, userId);
            });
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println("Final Stock: " + manager.checkStock(product));
        System.out.println("Waiting List Size: " + manager.getWaitingList(product).size());
    }
}