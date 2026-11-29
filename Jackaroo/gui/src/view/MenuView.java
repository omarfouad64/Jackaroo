package view;

import java.util.function.Consumer;

import app.JackarooApp;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import model.Colour;

public final class MenuView extends StackPane {
    private static final int MAX_NAME_LENGTH = 32;
    private final TextField name = new TextField();
    private final Label error = new Label();

    public MenuView(Consumer<String> start, Runnable rules, Runnable settings, Runnable exit, String previousName) {
        getStyleClass().add("menu");
        setId("main-menu");

        HBox mark = new HBox(10);
        for (Colour colour : Colour.values()) {
            Circle marble = new Circle(7, TableTheme.marble(colour));
            marble.setStroke(TableTheme.IVORY);
            marble.setStrokeWidth(0.6);
            mark.getChildren().add(marble);
        }
        mark.getStyleClass().add("menu-mark");
        mark.setAlignment(Pos.CENTER);
        mark.setMouseTransparent(true);

        Label title = new Label(JackarooApp.TITLE);
        title.getStyleClass().add("menu-title");
        Label introduction = new Label("A card-driven race against three opponents.");
        introduction.getStyleClass().add("menu-intro");
        introduction.setWrapText(true);

        Label nameLabel = new Label("Player name");
        nameLabel.getStyleClass().add("section-label");
        nameLabel.setLabelFor(name);
        name.setId("player-name");
        name.setPromptText("Enter your name");
        name.setText(previousName);
        error.getStyleClass().add("menu-error");
        error.setId("name-error");
        error.setWrapText(true);
        error.setMinHeight(Region.USE_PREF_SIZE);
        name.setAccessibleHelp("Use only letters and numbers, with at least two letters and up to 32 characters.");
        name.setTextFormatter(new TextFormatter<String>(change -> {
            if (!change.isContentChange()) return change;
            String problem = characterError(change.getControlNewText());
            if (problem == null) return change;
            error.setText(problem);
            return null;
        }));

        Button launch = new Button("Start match");
        launch.getStyleClass().add("primary");
        launch.setId("start-match");
        Runnable submit = () -> {
            String input = name.getText();
            String problem = characterError(input);
            if (problem == null && input.codePoints().filter(Character::isLetter).limit(2).count() < 2) {
                problem = "Your name needs at least two letters.";
            }
            if (problem != null) {
                error.setText(problem);
                name.requestFocus();
            } else {
                error.setText("");
                start.accept(input);
            }
        };
        launch.setOnAction(event -> submit.run());
        name.setOnAction(event -> submit.run());
        name.textProperty().addListener((property, old, current) -> error.setText(""));

        HBox startRow = new HBox(10, name, launch);
        startRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(name, Priority.ALWAYS);
        VBox form = new VBox(7, nameLabel, startRow, error);
        form.setMaxWidth(520);

        Button handbook = GameView.button("How to play", "menu-guide", rules);
        Button options = GameView.button("Settings", "menu-settings", settings);
        Button leave = GameView.button("Exit", "exit-game", exit);
        HBox shortcuts = new HBox(10, handbook, options, leave);
        shortcuts.setAlignment(Pos.CENTER);
        Label fullscreen = GameView.label("Fullscreen · F11 or Alt+Enter", "menu-shortcut");
        VBox stack = new VBox(18, mark, title, introduction, form, shortcuts, fullscreen);
        stack.getStyleClass().add("menu-panel");
        stack.setAlignment(Pos.CENTER);
        stack.setMaxSize(645, USE_PREF_SIZE);
        getChildren().setAll(stack);
    }

    private static String characterError(String input) {
        if (input.codePointCount(0, input.length()) > MAX_NAME_LENGTH) {
            return "Use 32 characters or fewer for your name.";
        }
        if (!input.codePoints().allMatch(Character::isLetterOrDigit)) {
            return "Use letters and numbers only, without spaces or punctuation.";
        }
        return null;
    }
}
