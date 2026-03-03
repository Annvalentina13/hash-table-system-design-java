import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class UsernameAvailabilityChecker {

    // Stores registered usernames
    private final ConcurrentHashMap<String, Integer> usernameToUserId;

    // Tracks frequency of username attempts
    private final ConcurrentHashMap<String, AtomicInteger> attemptFrequency;

    public UsernameAvailabilityChecker() {
        usernameToUserId = new ConcurrentHashMap<>();
        attemptFrequency = new ConcurrentHashMap<>();
    }

    // Register a new username
    public boolean registerUser(String username, int userId) {
        if (usernameToUserId.putIfAbsent(username, userId) == null) {
            return true;
        }
        return false;
    }

    // Check availability in O(1)
    public boolean checkAvailability(String username) {

        // Track attempt frequency
        attemptFrequency
                .computeIfAbsent(username, k -> new AtomicInteger(0))
                .incrementAndGet();

        return !usernameToUserId.containsKey(username);
    }

    // Suggest alternative usernames
    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        int i = 1;

        while (suggestions.size() < 3) {

            String candidate1 = username + i;
            if (!usernameToUserId.containsKey(candidate1)) {
                suggestions.add(candidate1);
            }

            String candidate2 = username + "_" + i;
            if (suggestions.size() < 3 &&
                !usernameToUserId.containsKey(candidate2)) {
                suggestions.add(candidate2);
            }

            String candidate3 = username.replace("_", ".") + i;
            if (suggestions.size() < 3 &&
                !usernameToUserId.containsKey(candidate3)) {
                suggestions.add(candidate3);
            }

            i++;
        }

        return suggestions;
    }

    // Get most attempted username
    public String getMostAttempted() {

        String mostAttempted = null;
        int max = 0;

        for (Map.Entry<String, AtomicInteger> entry : attemptFrequency.entrySet()) {
            int count = entry.getValue().get();
            if (count > max) {
                max = count;
                mostAttempted = entry.getKey();
            }
        }

        if (mostAttempted == null)
            return "No attempts yet";

        return mostAttempted + " (" + max + " attempts)";
    }

    // For testing
    public static void main(String[] args) {

        UsernameAvailabilityChecker checker = new UsernameAvailabilityChecker();

        // Register existing users
        checker.registerUser("john_doe", 101);
        checker.registerUser("admin", 1);

        // Availability checks
        System.out.println("john_doe available? " +
                checker.checkAvailability("john_doe"));

        System.out.println("jane_smith available? " +
                checker.checkAvailability("jane_smith"));

        // Suggestions
        System.out.println("Suggestions for john_doe: " +
                checker.suggestAlternatives("john_doe"));

        // Simulate multiple attempts
        for (int i = 0; i < 10543; i++) {
            checker.checkAvailability("admin");
        }

        // Most attempted username
        System.out.println("Most attempted: " +
                checker.getMostAttempted());
    }
}