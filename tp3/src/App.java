import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class App extends Application {
    private static final int MAX_SUGGESTIONS = 10;
    private static final PseudoClass FOCUSED = PseudoClass.getPseudoClass("focused");
    private static Trie trie;
    private static Path termsFile;

    public static void main(String[] args) {
        termsFile = args.length > 0
                ? Path.of(args[0])
                : TermsLoader.defaultTermsFile(Path.of("."));
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        showLoadingScreen(stage);
    }

    private void showLoadingScreen(Stage stage) {
        Label title = new Label("Montando a Trie");
        title.getStyleClass().add("loading-title");

        Label subtitle = new Label("Cada termo percorre ou cria nós para os caracteres normalizados.");
        subtitle.getStyleClass().add("loading-subtitle");
        subtitle.setWrapText(true);

        ProgressBar progress = new ProgressBar(0);
        progress.setMaxWidth(Double.MAX_VALUE);
        progress.getStyleClass().add("loading-progress");

        Label progressLabel = new Label("Preparando o catálogo...");
        progressLabel.getStyleClass().add("loading-progress-label");

        Label termLabel = new Label("");
        termLabel.getStyleClass().add("loading-term");
        termLabel.setWrapText(true);

        Label trieTitle = new Label("Estrutura acumulada");
        trieTitle.getStyleClass().add("loading-path-title");

        Label trieHint = new Label("O ramo destacado acompanha o termo atual; ✓ marca um termo completo.");
        trieHint.getStyleClass().add("loading-progress-label");
        trieHint.setWrapText(true);

        TreeItem<String> rootNode = new TreeItem<>("raiz");
        rootNode.setExpanded(true);
        TreeView<String> trieTree = new TreeView<>(rootNode);
        trieTree.setShowRoot(true);
        trieTree.setAccessibleText("Trie sendo construída");
        trieTree.getStyleClass().add("loading-trie-tree");
        trieTree.setPrefHeight(390);
        trieTree.setMinHeight(260);
        Map<String, TreeItem<String>> nodesByPath = new HashMap<>();
        nodesByPath.put("", rootNode);
        List<TreeItem<String>> activePath = new ArrayList<>();
        activePath.add(rootNode);

        VBox left = new VBox(12, subtitle, progress, progressLabel);
        left.setMaxWidth(290);
        left.setAlignment(Pos.CENTER_LEFT);

        VBox right = new VBox(10, termLabel, trieTitle, trieHint, trieTree);
        right.setAlignment(Pos.TOP_LEFT);
        right.setPadding(new Insets(18));
        right.setPrefWidth(640);
        right.setMaxWidth(640);
        right.getStyleClass().add("loading-path-card");

        HBox loadingCard = new HBox(26, left, right);
        loadingCard.getStyleClass().add("loading-card");
        loadingCard.setAlignment(Pos.CENTER);
        loadingCard.setMaxWidth(1000);
        loadingCard.setPadding(new Insets(30));

        VBox content = new VBox(24, title, loadingCard);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(36));
        content.setMaxWidth(1060);

        StackPane root = new StackPane(content);
        root.getStyleClass().add("app-root");

        URL stylesheet = App.class.getResource("/autocomplete.css");
        if (stylesheet == null) {
            throw new IllegalStateException("Missing JavaFX stylesheet: autocomplete.css");
        }
        Scene scene = new Scene(root, 1120, 720);
        scene.getStylesheets().add(stylesheet.toExternalForm());

        stage.setTitle("Carregando Trie");
        stage.setMinWidth(860);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();

        Task<Trie> loadingTask = new Task<>() {
            @Override
            protected Trie call() throws IOException {
                return TermsLoader.load(termsFile, step -> {
                    updateProgress(step.index(), step.total());
                    updateMessage(step.displayTerm());
                    Platform.runLater(() -> {
                        progressLabel.setText(step.index() + " de " + step.total()
                                + " termos inseridos");
                        termLabel.setText(step.displayTerm());
                        for (int index = 1; index < activePath.size(); index++) {
                            activePath.get(index).setExpanded(false);
                        }
                        activePath.clear();
                        activePath.add(rootNode);
                        rootNode.setExpanded(true);

                        StringBuilder currentPath = new StringBuilder();
                        TreeItem<String> parent = rootNode;
                        for (Trie.InsertionStep.CharacterStep character : step.characters()) {
                            currentPath.append(character.character());
                            String pathKey = currentPath.toString();
                            TreeItem<String> node = nodesByPath.get(pathKey);

                            if (character.newNode()) {
                                if (node != null) {
                                    throw new IllegalStateException(
                                            "Trie node already exists for new path: " + pathKey);
                                }
                                node = new TreeItem<>(character.character());
                                parent.getChildren().add(node);
                                nodesByPath.put(pathKey, node);
                            } else if (node == null) {
                                throw new IllegalStateException(
                                        "Trie node is missing for reused path: " + pathKey);
                            }

                            parent = node;
                            activePath.add(node);
                            node.setExpanded(true);
                        }

                        if (step.isTerminal() && !parent.getValue().endsWith(" ✓")) {
                            Trie.InsertionStep.CharacterStep lastCharacter =
                                    step.characters().getLast();
                            parent.setValue(lastCharacter.character() + " ✓");
                        }
                        trieTree.getSelectionModel().select(parent);
                        trieTree.scrollTo(trieTree.getRow(parent));
                    });
                    try {
                        Thread.sleep(3);
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        cancel();
                    }
                });
            }
        };

        progress.progressProperty().bind(loadingTask.progressProperty());

        loadingTask.setOnSucceeded(event -> {
            trie = loadingTask.getValue();
            showAutocomplete(stage);
        });
        loadingTask.setOnFailed(event -> {
            Throwable failure = loadingTask.getException();
            showLoadError(failure instanceof IOException
                    ? failure
                    : new IOException(failure.getMessage(), failure));
        });

        Thread loader = new Thread(loadingTask, "trie-loader");
        loader.setDaemon(true);
        loader.start();
    }

    private void showAutocomplete(Stage stage) {

        Label title = new Label("Autocomplete local");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Explore termos cadastrados localmente pelo prefixo.");
        subtitle.getStyleClass().add("page-subtitle");

        TextField input = new TextField();
        input.setPromptText("Digite uma palavra ou pesquisa");
        input.setAccessibleText("Digite o prefixo para ver sugestões locais");
        input.getStyleClass().add("search-input");

        Separator separator = new Separator();
        separator.setVisible(false);
        separator.setManaged(false);

        ListView<String> suggestions = new ListView<>(FXCollections.observableArrayList());
        suggestions.setAccessibleText("Sugestões locais");
        suggestions.getStyleClass().add("suggestion-list");
        suggestions.setVisible(false);
        suggestions.setManaged(false);
        suggestions.setMaxHeight(440);

        VBox searchCard = new VBox(input, separator, suggestions);
        searchCard.getStyleClass().add("search-card");
        searchCard.setMaxWidth(620);
        input.focusedProperty().addListener((observable, previous, focused) ->
                searchCard.pseudoClassStateChanged(FOCUSED, focused));

        Label status = new Label("Digite um prefixo para ver sugestões.");
        status.getStyleClass().add("status-label");
        status.setWrapText(true);

        Label note = new Label("Resultados demonstrativos; nenhuma pesquisa é enviada à internet.");
        note.getStyleClass().add("footnote");
        note.setWrapText(true);

        VBox searchColumn = new VBox(18, searchCard, status, note);
        searchColumn.setAlignment(Pos.TOP_CENTER);
        searchColumn.setMaxWidth(620);

        Label graphTitle = new Label("Grafo da Trie");
        graphTitle.getStyleClass().add("graph-title");

        Label graphStatus = new Label("Digite um prefixo para destacar o caminho.");
        graphStatus.getStyleClass().add("graph-status");
        graphStatus.setWrapText(true);

        Canvas graphCanvas = new Canvas(390, 280);
        graphCanvas.getStyleClass().add("trie-graph");

        VBox graphCard = new VBox(10, graphTitle, graphStatus, graphCanvas);
        graphCard.getStyleClass().add("graph-card");
        graphCard.setAlignment(Pos.TOP_CENTER);
        graphCard.setPadding(new Insets(18));
        graphCard.setPrefWidth(430);

        HBox mainColumns = new HBox(24, searchColumn, graphCard);
        mainColumns.setAlignment(Pos.CENTER);

        VBox content = new VBox(18, title, subtitle, mainColumns);
        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(1100);
        content.setPadding(new Insets(36));

        StackPane root = new StackPane(content);
        root.getStyleClass().add("app-root");

        URL stylesheet = App.class.getResource("/autocomplete.css");
        if (stylesheet == null) {
            throw new IllegalStateException("Missing JavaFX stylesheet: autocomplete.css");
        }
        Scene scene = new Scene(root, 1120, 640);
        scene.getStylesheets().add(stylesheet.toExternalForm());

        input.textProperty().addListener((observable, previous, prefix) ->
                updateSuggestions(prefix, trie, suggestions, separator, status,
                        graphCanvas, graphStatus));

        stage.setTitle("Autocomplete local com Trie");
        stage.setMinWidth(680);
        stage.setMinHeight(520);
        stage.setScene(scene);
        stage.show();
        Platform.runLater(input::requestFocus);
    }

    private static void showLoadError(Throwable failure) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro ao iniciar");
        alert.setHeaderText("Não foi possível carregar os termos");
        alert.setContentText("Não foi possível carregar os termos:\n"
                + failure.getMessage());
        alert.showAndWait();
        Platform.exit();
    }

    private static void updateSuggestions(
            String prefix,
            Trie trie,
            ListView<String> suggestions,
            Separator separator,
            Label status,
            Canvas graphCanvas,
            Label graphStatus) {
        suggestions.getItems().clear();
        Trie.GraphView graph = trie.graph(prefix, 12);
        drawTrieGraph(graphCanvas, graph, prefix);
        graphStatus.setText(graph.prefixFound()
                ? "Caminho encontrado"
                        + (graph.branches().isEmpty()
                                ? "; não há ramos seguintes."
                                : "; próximos ramos: "
                                        + graph.branches().stream()
                                                .map(Trie.GraphNode::label)
                                                .reduce((left, right) -> left + ", " + right)
                                                .orElse(""))
                : "Caminho inexistente em "
                        + (graph.missingCharacter() == null
                                ? "x"
                                : "\"" + graph.missingCharacter() + "\""));

        if (prefix.isBlank()) {
            hideSuggestions(suggestions, separator);
            status.setText("Digite um prefixo para ver sugestões.");
            return;
        }

        List<String> matches = trie.suggest(prefix, MAX_SUGGESTIONS);
        if (matches.isEmpty()) {
            hideSuggestions(suggestions, separator);
            status.setText("Nenhuma sugestão encontrada.");
            return;
        }

        suggestions.getItems().setAll(matches);
        suggestions.setPrefHeight(Math.min(matches.size(), 10) * 44);
        suggestions.setVisible(true);
        suggestions.setManaged(true);
        separator.setVisible(true);
        separator.setManaged(true);
        status.setText(matches.size() + (matches.size() == 1
                ? " sugestão encontrada."
                : " sugestões encontradas."));
    }

    private static void hideSuggestions(ListView<String> suggestions, Separator separator) {
        suggestions.setVisible(false);
        suggestions.setManaged(false);
        separator.setVisible(false);
        separator.setManaged(false);
    }

    private static void drawTrieGraph(
            Canvas canvas,
            Trie.GraphView graph,
            String prefix) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFont(javafx.scene.text.Font.font("Segoe UI", 12));

        List<Trie.GraphNode> path = graph.path();
        int start = path.size() > 9 ? path.size() - 9 : 0;
        List<Trie.GraphNode> visiblePath = path.subList(start, path.size());

        double y = 78;
        double width = canvas.getWidth();
        double spacing = Math.min(48, (width - 40) / Math.max(1, visiblePath.size()));
        double startX = (width - (visiblePath.size() - 1) * spacing) / 2;

        for (int index = 0; index < visiblePath.size(); index++) {
            double x = startX + index * spacing;
            if (index > 0) {
                double previousX = startX + (index - 1) * spacing;
                gc.setStroke(Color.web("#aab4c4"));
                gc.setLineWidth(2);
                gc.strokeLine(previousX + 14, y, x - 14, y);
            }

            Trie.GraphNode node = visiblePath.get(index);
            String label = node.label().equals("raiz")
                    ? "∅"
                    : node.label().substring(node.label().length() - 1);
            drawGraphNode(gc, x, y, label,
                    node.terminal() ? Color.web("#dcfce7") : Color.web("#edf0f5"),
                    node.terminal() ? Color.web("#166534") : Color.web("#273449"));
        }

        if (!graph.prefixFound()) {
            double x = Math.min(width - 20,
                    startX + visiblePath.size() * spacing);
            if (visiblePath.size() > 0) {
                double previousX = startX + (visiblePath.size() - 1) * spacing;
                gc.setStroke(Color.web("#ef4444"));
                gc.setLineWidth(2);
                gc.strokeLine(previousX + 14, y, x - 14, y);
            }
            drawGraphNode(gc, x, y,
                    graph.missingCharacter() == null ? "?" : graph.missingCharacter(),
                    Color.web("#fee2e2"), Color.web("#991b1b"));
        }

        if (graph.prefixFound() && !graph.branches().isEmpty()) {
            gc.setStroke(Color.web("#cbd5e1"));
            gc.setLineWidth(1.5);
            double columns = Math.min(6, graph.branches().size());
            double branchSpacing = Math.min(48, (width - 40) / columns);
            double branchStart = (width - (columns - 1) * branchSpacing) / 2;
            double sourceX = startX + (visiblePath.size() - 1) * spacing;

            for (int index = 0; index < graph.branches().size(); index++) {
                int row = index / 6;
                int column = index % 6;
                int rowCount = Math.min(6,
                        graph.branches().size() - row * 6);
                double rowWidth = (rowCount - 1) * branchSpacing;
                double rowStart = (width - rowWidth) / 2;
                double branchX = rowStart + column * branchSpacing;
                double branchY = 155 + row * 58;

                gc.strokeLine(sourceX, y + 14, branchX, branchY - 14);
                Trie.GraphNode branch = graph.branches().get(index);
                drawGraphNode(gc, branchX, branchY, branch.label(),
                        branch.terminal()
                                ? Color.web("#dcfce7")
                                : Color.web("#e0e7ff"),
                        branch.terminal()
                                ? Color.web("#166534")
                                : Color.web("#3949ab"));
            }
        } else if (prefix.isBlank()) {
            gc.setFill(Color.web("#94a3b8"));
            gc.fillText("Raiz da Trie", width / 2 - 42, 205);
        }
    }

    private static void drawGraphNode(
            GraphicsContext gc,
            double x,
            double y,
            String label,
            Color background,
            Color foreground) {
        gc.setFill(background);
        gc.fillOval(x - 14, y - 14, 28, 28);
        gc.setStroke(Color.web("#cbd5e1"));
        gc.setLineWidth(1);
        gc.strokeOval(x - 14, y - 14, 28, 28);
        gc.setFill(foreground);
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText(label, x, y + 4);
    }
}
