package view;

import java.util.function.Consumer;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public final class MenuView extends HBox {
    private final TextField name = new TextField();
    private final Label error = new Label();

    public MenuView(Consumer<String> start, Runnable rules, Runnable exit, String previousName) {
        super(40);
        getStyleClass().add("menu");
        setAlignment(Pos.CENTER);
        setId("main-menu");

        Label prefix = new Label("JACKAROO");
        prefix.getStyleClass().add("wordmark");
        Label title = new Label("The Inlay\nCircuit");
        title.getStyleClass().add("menu-title");
        Label introduction = new Label("Race four marbles to safety against three computer opponents.");
        introduction.getStyleClass().add("menu-intro");
        introduction.setWrapText(true);
        introduction.setMaxWidth(430);

        Label nameLabel = new Label("Player name");
        nameLabel.getStyleClass().add("section-label");
        nameLabel.setLabelFor(name);
        name.setId("player-name");
        name.setPromptText("Enter your name");
        name.setTextFormatter(new TextFormatter<>(edit -> edit.getControlNewText().length() <= 24 ? edit : null));
        name.setText(previousName);
        name.setMaxWidth(352);
        error.getStyleClass().add("menu-error");
        error.setId("name-error");

        Button launch = new Button("Start match  →");
        launch.getStyleClass().add("primary");
        launch.setId("start-match");
        Runnable submit = () -> {
            String input = name.getText().strip();
            if (input.isEmpty()) {
                error.setText("Enter a player name to start.");
                name.requestFocus();
            } else {
                error.setText("");
                start.accept(input);
            }
        };
        launch.setOnAction(event -> submit.run());
        name.setOnAction(event -> submit.run());
        name.textProperty().addListener((property, old, current) -> error.setText(""));

        Button handbook = new Button("How to play");
        handbook.setOnAction(event -> rules.run());
        Button audio = new Button("Sound settings");
        audio.setId("sound-settings");
        audio.setDisable(true);
        audio.setAccessibleHelp("Available when audio is added.");
        Button leave = new Button("Exit");
        leave.setOnAction(event -> exit.run());
        HBox shortcuts = new HBox(10, handbook, audio, leave);
        VBox spec = new VBox(7, nameLabel, name, error);
        VBox stack = new VBox(22, prefix, title, introduction, spec, launch, shortcuts);
        stack.setAlignment(Pos.CENTER_LEFT);
        stack.setPrefWidth(480);
        BoardCanvas illustration = new BoardCanvas(null);
        illustration.setPrefWidth(652);
        HBox.setHgrow(illustration, Priority.ALWAYS);
        getChildren().addAll(stack, illustration);
    }
}
