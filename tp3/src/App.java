import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {
    private static final int MAX_SUGGESTIONS = 10;
    private static final PseudoClass FOCUSED = PseudoClass.getPseudoClass("focused");
    private static Trie trie;
    private static String loadError;

    public static void main(String[] args) {
        Path termsFile = args.length > 0
                ? Path.of(args[0])
                : TermsLoader.defaultTermsFile(Path.of("."));
        try {
            trie = TermsLoader.load(termsFile);
        } catch (IOException exception) {
            loadError = "Não foi possível carregar os termos:\n" + exception.getMessage();
        }

        launch(args);
    }

    @Override
    public void start(Stage stage) {
        if (loadError != null) {
            showLoadError();
            return;
        }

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

        VBox content = new VBox(18, title, subtitle, searchCard, status, note);
        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(640);
        content.setPadding(new Insets(36));

        StackPane root = new StackPane(content);
        root.getStyleClass().add("app-root");

        URL stylesheet = App.class.getResource("/autocomplete.css");
        if (stylesheet == null) {
            throw new IllegalStateException("Missing JavaFX stylesheet: autocomplete.css");
        }
        Scene scene = new Scene(root, 900, 640);
        scene.getStylesheets().add(stylesheet.toExternalForm());

        input.textProperty().addListener((observable, previous, prefix) ->
                updateSuggestions(prefix, trie, suggestions, separator, status));

        stage.setTitle("Autocomplete local com Trie");
        stage.setMinWidth(680);
        stage.setMinHeight(520);
        stage.setScene(scene);
        stage.show();
        Platform.runLater(input::requestFocus);
    }

    private static void showLoadError() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro ao iniciar");
        alert.setHeaderText("Não foi possível carregar os termos");
        alert.setContentText(loadError);
        alert.showAndWait();
        Platform.exit();
    }

    private static void updateSuggestions(
            String prefix,
            Trie trie,
            ListView<String> suggestions,
            Separator separator,
            Label status) {
        suggestions.getItems().clear();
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
}
