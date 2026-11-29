package view;

import java.util.function.Consumer;

import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import model.Colour;
import model.card.standard.Suit;

public final class InfoPanels {
    private InfoPanels() {}

    public static TabPane guide() {
        TabPane sections = new TabPane(
                section("Setup",
                        topic("The goal", "Race all four of your marbles into your colour’s safe zone before the three CPU players."),
                        topic("At the start", "Enter a name and start a match. Each player has four marbles at home and draws four cards."),
                        topic("Get on the track", "Choose an Ace or King without selecting a marble. Field marble moves one from home to your base. Press F to find a fielding card in your hand.")),
                section("Your turn",
                        topic("Choose and prepare", "Select a card, then follow the instruction under its description. Select marbles directly on the board. Select one again to deselect it. The numbered rings show selection order."),
                        topic("Play or pass", "The action button names the move you’re trying. If a choice is missing or a move is illegal, read the message and try again. Discard and confirm when you want to pass."),
                        topic("After you play", "The card goes to the fire pit and play moves clockwise. The seat list marks who is playing and who is next. Players draw fresh hands each round.")),
                section("Special cards",
                        topic("Ace, King, Four and Five", "Ace and King can field from home. King can capture along its path. Four moves your marble backwards. Five moves a track marble of either side."),
                        topic("Seven and Jack", "Select one marble for a straight move. For a Seven split, select two of your marbles and hover over or open Seven split. Choose 1–6 steps for marble #1. Marble #2 moves the rest. Jack swaps one of yours with an eligible opposing marble."),
                        topic("Ten, Queen, Burner and Saver", "Ten and Queen can force an opponent to discard and skip a turn. Burner sends an opponent’s track marble home. Saver sends one of your track marbles to a vacant safe cell.")),
                section("Board & shortcuts",
                        topic("Read the track", "Track positions run 1–100 clockwise. Bases field marbles. Diamonds mark where each safe lane begins. A trap sends a marble home and relocates."),
                        topic("Finish safely", "Go through your own entry with an exact count. Opponents cannot capture marbles in your safe zone. The first player with four safe marbles wins."),
                        topic("Keyboard", "F fields with a card. Use Tab and Enter or Space to open Seven split and choose a distance. Esc closes the choices or a panel, or clears selections. F11 or Alt+Enter toggles fullscreen. Ctrl/⌘ + 1–4 fields a seat for a board demonstration without spending a card.")));
        sections.setId("play-guide");
        sections.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        sections.setPrefHeight(370);
        return sections;
    }

    public static VBox settings(Playback playback, DeckTheme selectedTheme, Consumer<DeckTheme> changeTheme) {
        ComboBox<Integer> options = new ComboBox<>();
        options.setId("game-speed");
        options.setAccessibleText("Game speed");
        options.getItems().setAll(1, 2, 4);
        options.setConverter(new StringConverter<>() {
            @Override public String toString(Integer value) { return value == null ? "" : value + "×"; }
            @Override public Integer fromString(String value) { throw new UnsupportedOperationException(); }
        });
        playback.animateDropdown(options);
        options.setValue(playback.speed());
        options.valueProperty().addListener((property, previous, value) -> {
            if (value != null) playback.setSpeed(value);
        });
        Label paceTitle = GameView.label("Game speed", "panel-section-title");
        Label paceHint = wrap("Controls CPU thinking time and the speed of transitions.");
        VBox paceCopy = new VBox(4, paceTitle, paceHint);
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox pace = new HBox(12, paceCopy, space, options);
        pace.setAlignment(Pos.CENTER_LEFT);
        pace.getStyleClass().add("setting-row");

        Button audio = new Button("Sound settings");
        audio.setId("sound-settings");
        audio.setDisable(true);
        audio.setAccessibleHelp("Audio controls are planned for a later update.");
        HBox sound = new HBox(12, audio, wrap("Available with the audio update."));
        sound.setAlignment(Pos.CENTER_LEFT);
        sound.getStyleClass().add("setting-row");
        return new VBox(10, pace, deckThemes(selectedTheme, changeTheme), sound);
    }

    private static VBox deckThemes(DeckTheme selectedTheme, Consumer<DeckTheme> changeTheme) {
        HBox choices = new HBox(8);
        ToggleGroup group = new ToggleGroup();
        for (DeckTheme theme : DeckTheme.values()) {
            HBox art = new HBox(4, cardSample(11, Suit.CLUB, theme), cardSample(12, Suit.HEART, theme),
                    cardSample(13, Suit.SPADE, theme));
            Canvas back = new Canvas(48, 57);
            CardFace.paintBack(back.getGraphicsContext2D(), back.getWidth(), back.getHeight(), Colour.BLUE, theme);
            art.getChildren().add(back);
            art.setAlignment(Pos.CENTER);
            VBox preview = new VBox(7, art, GameView.label(theme.toString(), "deck-theme-name"));
            preview.setAlignment(Pos.CENTER);
            preview.setMouseTransparent(true);
            ToggleButton option = new ToggleButton();
            option.setId("deck-" + theme.name().toLowerCase(java.util.Locale.ROOT).replace('_', '-'));
            option.setAccessibleText(theme.toString());
            option.setAccessibleHelp(theme.description());
            option.setGraphic(preview);
            option.getStyleClass().add("deck-theme");
            option.setToggleGroup(group);
            option.setSelected(theme == selectedTheme);
            option.setMaxWidth(Double.MAX_VALUE);
            option.setOnAction(event -> {
                option.setSelected(true);
                changeTheme.accept(theme);
            });
            HBox.setHgrow(option, Priority.ALWAYS);
            choices.getChildren().add(option);
        }
        VBox section = new VBox(8, GameView.label("Deck theme", "panel-section-title"), choices);
        section.getStyleClass().add("setting-row");
        return section;
    }

    private static Canvas cardSample(int rank, Suit suit, DeckTheme theme) {
        Canvas face = new Canvas(48, 57);
        CardFace.paintSample(face.getGraphicsContext2D(), 0, 0, face.getWidth(), face.getHeight(), rank, suit, theme);
        return face;
    }

    private static Tab section(String title, VBox... topics) {
        VBox content = new VBox(15, topics);
        content.getStyleClass().add("guide-content");
        ScrollPane scroll = new ScrollPane(content);
        scroll.getStyleClass().add("guide-scroll");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return new Tab(title, scroll);
    }

    private static VBox topic(String title, String text) {
        return new VBox(3, GameView.label(title, "panel-section-title"), wrap(text));
    }

    private static Label wrap(String text) {
        Label label = GameView.label(text, "panel-copy");
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }
}
