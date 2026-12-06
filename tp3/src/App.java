import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class App {
    private static final int MAX_SUGGESTIONS = 10;

    public static void main(String[] args) {
        Path termsFile = args.length > 0
                ? Path.of(args[0])
                : TermsLoader.defaultTermsFile(Path.of("."));
        Trie trie;
        try {
            trie = TermsLoader.load(termsFile);
        } catch (IOException exception) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "Não foi possível carregar os termos de " + termsFile + ":\n" + exception.getMessage(),
                    "Erro ao iniciar",
                    JOptionPane.ERROR_MESSAGE));
            return;
        }

        SwingUtilities.invokeLater(() -> createWindow(trie));
    }

    private static void createWindow(Trie trie) {
        JFrame frame = new JFrame("Autocompletar com Trie");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTextField input = new JTextField();
        input.setToolTipText("Digite o início de uma palavra ou pesquisa");

        DefaultListModel<String> suggestions = new DefaultListModel<>();
        JList<String> suggestionList = new JList<>(suggestions);
        JScrollPane scrollPane = new JScrollPane(suggestionList);
        scrollPane.setPreferredSize(new Dimension(420, 220));

        JLabel status = new JLabel("Digite um prefixo para ver sugestões.");
        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.add(new JLabel("Prefixo:"), BorderLayout.NORTH);
        content.add(input, BorderLayout.CENTER);

        JPanel results = new JPanel(new BorderLayout(4, 4));
        results.add(scrollPane, BorderLayout.CENTER);
        results.add(status, BorderLayout.SOUTH);
        content.add(results, BorderLayout.SOUTH);
        content.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        input.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                updateSuggestions(input.getText(), trie, suggestions, status);
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updateSuggestions(input.getText(), trie, suggestions, status);
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updateSuggestions(input.getText(), trie, suggestions, status);
            }
        });

        frame.setContentPane(content);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void updateSuggestions(
            String prefix, Trie trie, DefaultListModel<String> suggestions, JLabel status) {
        suggestions.clear();
        if (prefix.isBlank()) {
            status.setText("Digite um prefixo para ver sugestões.");
            return;
        }

        List<String> matches = trie.suggest(prefix, MAX_SUGGESTIONS);
        if (matches.isEmpty()) {
            status.setText("Nenhuma sugestão encontrada.");
            return;
        }

        for (String match : matches) {
            suggestions.addElement(match);
        }
        status.setText(matches.size() + (matches.size() == 1
                ? " sugestão encontrada."
                : " sugestões encontradas."));
    }
}
