import java.util.HashMap;
import java.util.Map;

public class TriePrototipo {

    private Node root = new Node();
    public void insert(String word) {

        Node current = root;

        for (char c : word.toLowerCase().toCharArray()) {

            current.children.putIfAbsent(c, new Node());

            current = current.children.get(c);
        }

        current.isWord = true;
    }
    public boolean contains(String word) {

        Node current = root;

        for (char c : word.toLowerCase().toCharArray()) {

            current = current.children.get(c);

            if (current == null) {
                return false;
            }
        }

        return current.isWord;
    }

    public void print() {
        print(root, "");
    }

    private void print(Node node, String prefix) {

        if (node.isWord) {
            System.out.println(prefix + " *");
        }

        for (Map.Entry<Character, Node> entry : node.children.entrySet()) {

            char character = entry.getKey();
            Node child = entry.getValue();

            System.out.println(prefix + "└── " + character);

            print(child, prefix + "    ");
        }
    }


    private static class Node {

        Map<Character, Node> children = new HashMap<>();

        boolean isWord;
    }

    public static void main(String[] args) {

        TriePrototipo trie = new TriePrototipo();

        trie.insert("casa");
        trie.insert("casaco");
        trie.insert("carro");

        System.out.println("Existe 'casa'? " + trie.contains("casa"));
        System.out.println("Existe 'cama'? " + trie.contains("cama"));

        System.out.println("\nEstrutura da Trie:");
        trie.print();
    }
}