import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class Trie {
    private final Node root = new Node();

    public void insert(String term) {
        String displayTerm = clean(term, "term");
        if (displayTerm.isEmpty()) {
            throw new IllegalArgumentException("term must not be blank.");
        }
        String normalizedTerm = normalize(displayTerm);
        Node current = root;

        for (int codePoint : normalizedTerm.codePoints().toArray()) {
            current = current.children.computeIfAbsent(codePoint, ignored -> new Node());
        }

        if (current.term == null) {
            current.term = displayTerm;
        }
    }

    public List<String> suggest(String prefix, int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Suggestion limit must not be negative.");
        }
        if (limit == 0) {
            return List.of();
        }

        String normalizedPrefix = normalize(clean(prefix, "prefix"));
        if (normalizedPrefix.isEmpty()) {
            return List.of();
        }

        Node current = root;
        for (int codePoint : normalizedPrefix.codePoints().toArray()) {
            current = current.children.get(codePoint);
            if (current == null) {
                return List.of();
            }
        }

        List<String> matches = new ArrayList<>();
        collect(current, matches);
        matches.sort(Comparator.comparing(Trie::normalize).thenComparing(term -> term));
        return List.copyOf(matches.subList(0, Math.min(limit, matches.size())));
    }

    private static void collect(Node node, List<String> terms) {
        if (node.term != null) {
            terms.add(node.term);
        }
        for (Node child : node.children.values()) {
            collect(child, terms);
        }
    }

    private static String clean(String value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " must not be null.");
        }
        return value.strip();
    }

    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT);
    }

    private static final class Node {
        private final Map<Integer, Node> children = new HashMap<>();
        private String term;
    }
}
