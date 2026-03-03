import java.util.*;

public class TransactionFraudDetection {

    static class Transaction {
        int id;
        int amount;
        String merchant;
        String account;
        long timestamp; // in milliseconds

        public Transaction(int id, int amount, String merchant,
                           String account, long timestamp) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            this.account = account;
            this.timestamp = timestamp;
        }

        public String toString() {
            return "{id:" + id + ", amount:" + amount + "}";
        }
    }

    private List<Transaction> transactions;

    public TransactionFraudDetection() {
        transactions = new ArrayList<>();
    }

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    // ---------------------------
    // 1️⃣ Classic Two-Sum
    // ---------------------------
    public List<List<Transaction>> findTwoSum(int target) {

        Map<Integer, Transaction> map = new HashMap<>();
        List<List<Transaction>> result = new ArrayList<>();

        for (Transaction t : transactions) {
            int complement = target - t.amount;

            if (map.containsKey(complement)) {
                result.add(Arrays.asList(map.get(complement), t));
            }

            map.put(t.amount, t);
        }

        return result;
    }

    // ---------------------------
    // 2️⃣ Two-Sum within 1 hour
    // ---------------------------
    public List<List<Transaction>> findTwoSumWithinWindow(int target, long windowMillis) {

        Map<Integer, List<Transaction>> map = new HashMap<>();
        List<List<Transaction>> result = new ArrayList<>();

        for (Transaction t : transactions) {

            int complement = target - t.amount;

            if (map.containsKey(complement)) {
                for (Transaction prev : map.get(complement)) {
                    if (Math.abs(t.timestamp - prev.timestamp) <= windowMillis) {
                        result.add(Arrays.asList(prev, t));
                    }
                }
            }

            map.computeIfAbsent(t.amount, k -> new ArrayList<>()).add(t);
        }

        return result;
    }

    // ---------------------------
    // 3️⃣ K-Sum
    // ---------------------------
    public List<List<Transaction>> findKSum(int k, int target) {
        List<List<Transaction>> result = new ArrayList<>();
        kSumHelper(0, k, target, new ArrayList<>(), result);
        return result;
    }

    private void kSumHelper(int start, int k, int target,
                            List<Transaction> current,
                            List<List<Transaction>> result) {

        if (k == 0 && target == 0) {
            result.add(new ArrayList<>(current));
            return;
        }

        if (k == 0 || start >= transactions.size()) {
            return;
        }

        for (int i = start; i < transactions.size(); i++) {

            Transaction t = transactions.get(i);

            current.add(t);
            kSumHelper(i + 1, k - 1,
                    target - t.amount,
                    current, result);
            current.remove(current.size() - 1);
        }
    }

    // ---------------------------
    // 4️⃣ Duplicate Detection
    // ---------------------------
    public Map<String, List<Transaction>> detectDuplicates() {

        Map<String, List<Transaction>> duplicateMap = new HashMap<>();

        for (Transaction t : transactions) {
            String key = t.amount + "-" + t.merchant;

            duplicateMap
                    .computeIfAbsent(key, k -> new ArrayList<>())
                    .add(t);
        }

        // Remove entries that are not duplicates
        duplicateMap.entrySet().removeIf(entry ->
                entry.getValue().size() < 2);

        return duplicateMap;
    }

    // ---------------------------
    // MAIN METHOD
    // ---------------------------
    public static void main(String[] args) {

        TransactionFraudDetection system =
                new TransactionFraudDetection();

        long baseTime = System.currentTimeMillis();

        system.addTransaction(new Transaction(1, 500,
                "Store A", "acc1", baseTime));

        system.addTransaction(new Transaction(2, 300,
                "Store B", "acc2", baseTime + 1000));

        system.addTransaction(new Transaction(3, 200,
                "Store C", "acc3", baseTime + 2000));

        system.addTransaction(new Transaction(4, 500,
                "Store A", "acc4", baseTime + 3000));

        System.out.println("Two-Sum (500): "
                + system.findTwoSum(500));

        System.out.println("Two-Sum within 1 hour (500): "
                + system.findTwoSumWithinWindow(500, 3600000));

        System.out.println("K-Sum (3, 1000): "
                + system.findKSum(3, 1000));

        System.out.println("Duplicates: "
                + system.detectDuplicates());
    }
}