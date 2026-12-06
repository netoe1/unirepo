import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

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
        Trie trie = new Trie();
        int loadedTerms = 0;

        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (!line.isBlank()) {
                trie.insert(line);
                loadedTerms++;
            }
        }

        if (loadedTerms == 0) {
            throw new IOException("Nenhum termo encontrado em " + file);
        }
        return trie;
    }
}
