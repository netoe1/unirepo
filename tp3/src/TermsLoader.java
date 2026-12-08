import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

public final class TermsLoader {
    private TermsLoader() {
    }

    public static Path defaultTermsFile(Path workingDirectory) {
        Path projectTerms = workingDirectory.resolve("data").resolve("terms.txt");
        if (Files.isRegularFile(projectTerms)) {
            return projectTerms;
        }

        Path repositoryTerms = workingDirectory.resolve("tp3").resolve("data").resolve("terms.txt");
        if (Files.isRegularFile(repositoryTerms)) {
            return repositoryTerms;
        }
        return projectTerms;
    }

    public static Trie load(Path file) throws IOException {
        return load(file, ignored -> {});
    }

    public static Trie load(Path file, Consumer<Trie.InsertionStep> observer) throws IOException {
        if (observer == null) {
            throw new IllegalArgumentException("Insertion observer must not be null.");
        }
        Trie trie = new Trie();
        int loadedTerms = 0;
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        long validTermCount = lines.stream().filter(line -> !line.isBlank()).count();

        if (validTermCount == 0) {
            throw new IOException("Nenhum termo encontrado em " + file);
        }

        for (String line : lines) {
            if (!line.isBlank()) {
                loadedTerms++;
                final int position = loadedTerms;
                trie.insert(line, step -> observer.accept(new Trie.InsertionStep(
                        step.displayTerm(),
                        step.normalizedTerm(),
                        position,
                        (int) validTermCount,
                        step.characters(),
                        step.isTerminal())));
            }
        }
        return trie;
    }
}
