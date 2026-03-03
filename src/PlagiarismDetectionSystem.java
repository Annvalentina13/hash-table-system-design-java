import java.util.*;

public class PlagiarismDetectionSystem {

    private static final int N = 5; // 5-gram

    // n-gram -> set of document IDs
    private Map<String, Set<String>> nGramIndex;

    // documentId -> total n-gram count
    private Map<String, Integer> documentNGramCount;

    public PlagiarismDetectionSystem() {
        nGramIndex = new HashMap<>();
        documentNGramCount = new HashMap<>();
    }

    // Add document to database
    public void addDocument(String documentId, String content) {
        List<String> ngrams = generateNGrams(content);
        documentNGramCount.put(documentId, ngrams.size());

        for (String gram : ngrams) {
            nGramIndex
                .computeIfAbsent(gram, k -> new HashSet<>())
                .add(documentId);
        }
    }

    // Analyze new document
    public void analyzeDocument(String documentId, String content) {

        List<String> newNGrams = generateNGrams(content);
        Map<String, Integer> matchCount = new HashMap<>();

        for (String gram : newNGrams) {
            if (nGramIndex.containsKey(gram)) {
                for (String existingDoc : nGramIndex.get(gram)) {
                    matchCount.put(existingDoc,
                            matchCount.getOrDefault(existingDoc, 0) + 1);
                }
            }
        }

        System.out.println("Extracted " + newNGrams.size() + " n-grams");

        for (String doc : matchCount.keySet()) {
            int matches = matchCount.get(doc);
            int total = documentNGramCount.get(doc);

            double similarity = (matches * 100.0) / newNGrams.size();

            System.out.println("Found " + matches +
                    " matching n-grams with \"" + doc + "\"");
            System.out.printf("Similarity: %.2f%% ", similarity);

            if (similarity > 50) {
                System.out.println("(PLAGIARISM DETECTED)");
            } else if (similarity > 15) {
                System.out.println("(Suspicious)");
            } else {
                System.out.println("(Safe)");
            }
            System.out.println();
        }
    }

    // Generate n-grams
    private List<String> generateNGrams(String content) {
        List<String> ngrams = new ArrayList<>();

        String cleaned = content.toLowerCase().replaceAll("[^a-z0-9 ]", "");
        String[] words = cleaned.split("\\s+");

        for (int i = 0; i <= words.length - N; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < N; j++) {
                sb.append(words[i + j]).append(" ");
            }
            ngrams.add(sb.toString().trim());
        }

        return ngrams;
    }

    // MAIN METHOD
    public static void main(String[] args) {

        PlagiarismDetectionSystem detector = new PlagiarismDetectionSystem();

        String essay1 = "Artificial intelligence is transforming the world with automation and machine learning systems";
        String essay2 = "Machine learning systems and artificial intelligence are transforming industries globally";
        String essay3 = "The quick brown fox jumps over the lazy dog in the park";

        detector.addDocument("essay_089.txt", essay1);
        detector.addDocument("essay_092.txt", essay2);

        System.out.println("Analyzing essay_123.txt...\n");

        detector.analyzeDocument("essay_123.txt", essay2);
    }
}