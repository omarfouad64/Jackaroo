package view;

import java.util.function.Consumer;

import app.JackarooApp;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import model.Colour;

public final class MenuView extends StackPane {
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

        Button launch = new Button("Start match");
        launch.getStyleClass().add("primary");
        launch.setId("start-match");
        Runnable submit = () -> {
            String input = name.getText().strip();
            if (input.isEmpty()) {
                error.setText("Enter a player name to start.");
                name.requestFocus();
            } else if (input.length() > 24) {
                error.setText("Use 24 characters or fewer for your name.");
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
}
