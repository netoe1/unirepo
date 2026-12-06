import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TermsLoader {
    private TermsLoader() {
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
            throw new IOException("No terms found in " + file);
        }
        return trie;
    }
}
