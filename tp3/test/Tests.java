import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public final class Tests {
    public static void main(String[] args) throws IOException {
        trieSuggestsSortedCaseInsensitiveMatches();
        triePreservesAccentDistinctions();
        trieHandlesDuplicatesAndLimits();
        trieCapsSuggestionsAtRequestedLimit();
        trieHandlesEmptyAndInvalidInputs();
        termsDatasetContainsMoreThanOneThousandUniqueTerms();
        termsLoaderBuildsTrieForGenericQueries();
        termsLoaderResolvesDefaultPathFromProjectOrRepositoryRoot();
        termsLoaderReadsUtf8AndSkipsBlankLines();
        termsLoaderReportsMissingOrEmptyFiles();
        System.out.println("All tests passed.");
    }

    private static void trieSuggestsSortedCaseInsensitiveMatches() {
        Trie trie = new Trie();
        trie.insert("application");
        trie.insert("Apple");
        trie.insert("apricot");
        trie.insert("banana");

        equal(List.of("Apple", "application"), trie.suggest(" AP ", 2));
        equal(List.of(), trie.suggest("xyz", 10));
    }

    private static void triePreservesAccentDistinctions() {
        Trie trie = new Trie();
        trie.insert("árvore");
        trie.insert("árvore binária");

        equal(List.of("árvore", "árvore binária"), trie.suggest("ÁR", 10));
        equal(List.of(), trie.suggest("ar", 10));
    }

    private static void trieHandlesDuplicatesAndLimits() {
        Trie trie = new Trie();
        trie.insert("Apple");
        trie.insert("APPLE");
        trie.insert("application");
        trie.insert("apricot");

        equal(List.of("Apple", "application"), trie.suggest("app", 10));
        equal(List.of("Apple"), trie.suggest("app", 1));
        equal(List.of(), trie.suggest("app", 0));
    }

    private static void trieCapsSuggestionsAtRequestedLimit() {
        Trie trie = new Trie();
        for (int index = 0; index < 12; index++) {
            trie.insert("item" + (index < 10 ? "0" : "") + index);
        }

        equal(List.of(
                "item00", "item01", "item02", "item03", "item04",
                "item05", "item06", "item07", "item08", "item09"),
                trie.suggest("item", 10));
    }

    private static void trieHandlesEmptyAndInvalidInputs() {
        Trie trie = new Trie();
        trie.insert("term");

        equal(List.of(), trie.suggest("", 10));
        equal(List.of(), trie.suggest("   ", 10));
        throwsIllegalArgument(() -> trie.insert("  "));
        throwsIllegalArgument(() -> trie.insert(null));
        throwsIllegalArgument(() -> trie.suggest(null, 10));
        throwsIllegalArgument(() -> trie.suggest("t", -1));
    }

    private static void termsLoaderReadsUtf8AndSkipsBlankLines() throws IOException {
        Path file = Files.createTempFile("autocomplete-terms", ".txt");
        try {
            Files.writeString(file, "\nárvore\nÁRVORE\n  \nárvore binária\n", StandardCharsets.UTF_8);
            Trie trie = TermsLoader.load(file);
            equal(List.of("árvore", "árvore binária"), trie.suggest("ÁR", 10));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private static void termsDatasetContainsMoreThanOneThousandUniqueTerms() throws IOException {
        Path file = TermsLoader.defaultTermsFile(Path.of("."));
        List<String> terms = Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                .filter(term -> !term.isBlank())
                .toList();
        long uniqueTerms = terms.stream()
                .map(term -> term.toLowerCase(Locale.ROOT))
                .distinct()
                .count();

        if (terms.size() <= 1000 || uniqueTerms != terms.size()) {
            throw new AssertionError("Expected more than 1000 unique search terms in " + file);
        }
        if (!terms.contains("previsão do tempo hoje")
                || !terms.contains("receita de bolo de cenoura")
                || !terms.contains("restaurantes perto de mim")
                || !terms.contains("como usar o Google Maps")) {
            throw new AssertionError("Expected generic everyday search queries in " + file);
        }
        if (terms.contains("trie")
                || terms.contains("algoritmo")
                || terms.contains("java")
                || terms.contains("busca por prefixo")) {
            throw new AssertionError("Old technical demo terms remain in " + file);
        }
    }

    private static void termsLoaderBuildsTrieForGenericQueries() throws IOException {
        Path file = TermsLoader.defaultTermsFile(Path.of("."));
        Trie trie = TermsLoader.load(file);

        if (!trie.suggest("PREVISÃO DO TEMPO HOJE", 10).contains("previsão do tempo hoje")
                || !trie.suggest("RECEITA DE BOLO DE CENOURA", 10)
                        .contains("receita de bolo de cenoura")) {
            throw new AssertionError("Loaded terms should be suggested by their prefixes");
        }
    }

    private static void termsLoaderResolvesDefaultPathFromProjectOrRepositoryRoot() throws IOException {
        Path repository = Files.createTempDirectory("autocomplete-repository");
        Path module = repository.resolve("tp3");
        Path moduleData = module.resolve("data");
        Path moduleTerms = moduleData.resolve("terms.txt");
        Files.createDirectories(moduleData);
        Files.writeString(moduleTerms, "prefix\n", StandardCharsets.UTF_8);

        Path projectData = repository.resolve("data");
        Path projectTerms = projectData.resolve("terms.txt");
        try {
            equal(moduleTerms, TermsLoader.defaultTermsFile(module));
            equal(moduleTerms, TermsLoader.defaultTermsFile(repository));

            Files.createDirectories(projectData);
            Files.writeString(projectTerms, "local\n", StandardCharsets.UTF_8);
            equal(projectTerms, TermsLoader.defaultTermsFile(repository));
            equal(projectTerms, TermsLoader.defaultTermsFile(projectData.getParent()));
        } finally {
            Files.deleteIfExists(projectTerms);
            Files.deleteIfExists(projectData);
            Files.deleteIfExists(moduleTerms);
            Files.deleteIfExists(moduleData);
            Files.deleteIfExists(module);
            Files.deleteIfExists(repository);
        }
    }

    private static void termsLoaderReportsMissingOrEmptyFiles() throws IOException {
        Path directory = Files.createTempDirectory("autocomplete-missing");
        try {
            Path missing = directory.resolve("missing.txt");
            throwsIOException(() -> TermsLoader.load(missing));
        } finally {
            Files.deleteIfExists(directory);
        }

        Path empty = Files.createTempFile("autocomplete-empty", ".txt");
        try {
            Files.writeString(empty, "\n \n", StandardCharsets.UTF_8);
            throwsIOException(() -> TermsLoader.load(empty));
        } finally {
            Files.deleteIfExists(empty);
        }
    }

    private static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }

    private static void throwsIllegalArgument(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException");
    }

    private static void throwsIOException(IoAction action) {
        try {
            action.run();
        } catch (IOException expected) {
            return;
        } catch (Exception exception) {
            throw new AssertionError("Expected IOException but got " + exception, exception);
        }
        throw new AssertionError("Expected IOException");
    }

    @FunctionalInterface
    private interface IoAction {
        void run() throws Exception;
    }
}
