import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Comparator;
import java.util.function.Consumer;

public final class Trie {
    private final Node root = new Node();

    public void insert(String term) {
        insert(term, ignored -> {});
    }

    public void insert(String term, Consumer<InsertionStep> observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Insertion observer must not be null.");
        }
        String displayTerm = clean(term, "term");
        if (displayTerm.isEmpty()) {
            throw new IllegalArgumentException("term must not be blank.");
        }
        String normalizedTerm = normalize(displayTerm);
        Node current = root;
        List<InsertionStep.CharacterStep> characterSteps = new ArrayList<>();

        for (int codePoint : normalizedTerm.codePoints().toArray()) {
            boolean newNode = !current.children.containsKey(codePoint);
            if (newNode) {
                current.children.put(codePoint, new Node());
            }
            current = current.children.get(codePoint);
            characterSteps.add(new InsertionStep.CharacterStep(
                    new String(Character.toChars(codePoint)),
                    newNode));
        }

        if (current.term == null) {
            current.term = displayTerm;
        }
        observer.accept(new InsertionStep(
                displayTerm,
                normalizedTerm,
                1,
                1,
                List.copyOf(characterSteps),
                true));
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

    public GraphView graph(String prefix, int maxChildren) {
        if (maxChildren < 0) {
            throw new IllegalArgumentException("Graph child limit must not be negative.");
        }
        String normalizedPrefix = normalize(clean(prefix, "prefix"));
        List<GraphNode> path = new ArrayList<>();
        path.add(new GraphNode("raiz", root.term != null));

        Node current = root;
        StringBuilder visited = new StringBuilder();
        String missingCharacter = null;

        for (int codePoint : normalizedPrefix.codePoints().toArray()) {
            current = current.children.get(codePoint);
            if (current == null) {
                missingCharacter = new String(Character.toChars(codePoint));
                break;
            }
            visited.appendCodePoint(codePoint);
            path.add(new GraphNode(visited.toString(), current.term != null));
        }

        List<GraphNode> branches = new ArrayList<>();
        if (missingCharacter == null) {
            branches = visibleChildren(current, maxChildren);
        }
        return new GraphView(
                List.copyOf(path),
                List.copyOf(branches),
                missingCharacter == null,
                missingCharacter);
    }

    private static List<GraphNode> visibleChildren(Node node, int limit) {
        if (limit == 0) {
            return List.of();
        }
        return node.children.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .limit(limit)
                .map(entry -> new GraphNode(
                        new String(Character.toChars(entry.getKey())),
                        entry.getValue().term != null))
                .toList();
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

    public record InsertionStep(
            String displayTerm,
            String normalizedTerm,
            int index,
            int total,
            List<CharacterStep> characters,
            boolean isTerminal) {
        public record CharacterStep(String character, boolean newNode) {
        }
    }

    public record GraphView(
            List<GraphNode> path,
            List<GraphNode> branches,
            boolean prefixFound,
            String missingCharacter) {
    }

    public record GraphNode(String label, boolean terminal) {
    }
}
