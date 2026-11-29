package view;

import java.util.List;

import app.JackarooApp;
import engine.Game;
import engine.board.Board.TrapHit;
import engine.board.SafeZone;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import model.Colour;
import model.card.Card;
import model.card.standard.Seven;
import model.player.Marble;
import model.player.Player;

public final class GameView extends BorderPane {
    public interface Actions {
        void chooseCard(Card card);
        void chooseMarble(Marble marble);
        void changeSplit(int distance);
        void playCard();
        void discardCard();
        void clearSelection();
        void showRules();
        void showSettings();
        void requestMenu();
    }

    public record State(Game game, Card card, List<Marble> marbles, Integer split, boolean interactive,
                        String status, List<String> journal, List<TrapHit> traps, String instruction, String action) {}

    private record Piece(Marble marble, String location) {
        @Override
        public String toString() {
            return TableTheme.colourName(marble.getColour()) + " · " + location;
        }
    }

    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("chosen");
    private static final PseudoClass ACTIVE = PseudoClass.getPseudoClass("active-turn");
    private final Actions actions;
    private final BoardCanvas board;
    private final VBox seats = new VBox(7);
    private final VBox journal = new VBox(5);
    private final HBox hand = new HBox(10);
    private final Label turn = label("", "turn-name");
    private final Label round = label("", "section-label");
    private final Label status = label("", "turn-status");
    private final Label cardTitle = label("", "card-detail-title");
    private final Label cardDetail = label("", "card-detail");
    private final Label instruction = label("", "card-instruction");
    private final Label selection = label("", "selection-summary");
    private final ComboBox<Integer> split = new ComboBox<>();
    private final ComboBox<Piece> piecePicker = new ComboBox<>();
    private final Label splitLabel = label("Seven split", "section-label");
    private final Label splitPair = label("", "selection-summary");
    private final HBox splitGroup = new HBox(8, splitLabel, split, splitPair);
    private final Button play;
    private final Button discard;
    private final Button clear;
    private boolean updating;

    public GameView(Actions actions) {
        this.actions = actions;
        getStyleClass().add("match");
        setId("match-view");
        board = new BoardCanvas(actions::chooseMarble);
        board.setPrefWidth(838);
        board.setPrefHeight(526);
        round.setId("round-number");
        status.setId("turn-status");
        status.setWrapText(true);
        cardDetail.setWrapText(true);
        instruction.setWrapText(true);
        instruction.setId("turn-instruction");

        split.getItems().setAll(1, 2, 3, 4, 5, 6);
        split.setId("split-distance");
        split.setPromptText("Steps for #1");
        split.setAccessibleText("First marble steps for a Seven split");
        split.setOnAction(event -> {
            if (!updating && split.getValue() != null) actions.changeSplit(split.getValue());
        });
        splitGroup.setAlignment(Pos.CENTER_LEFT);
        piecePicker.setPromptText("Pick a marble");
        piecePicker.setAccessibleText("Pick a marble on the track or in your safe zone");
        piecePicker.setPrefWidth(174);
        piecePicker.setId("marble-picker");
        piecePicker.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Piece item, boolean empty) {
                super.updateItem(item, empty);
                setText(item == null ? "Pick a marble" : item.toString());
            }
        });
        piecePicker.setOnAction(event -> {
            if (!updating && piecePicker.getValue() != null) actions.chooseMarble(piecePicker.getValue().marble());
        });

        play = button("Play card", "play-card", actions::playCard);
        play.getStyleClass().add("primary");
        discard = button("Discard", "discard-card", actions::discardCard);
        clear = button("Clear", "clear-selection", actions::clearSelection);
        Button home = button("Main menu", "leave-match", actions::requestMenu);
        Button rules = button("How to play", "match-rules", actions::showRules);
        Button settings = button("Settings", "match-settings", actions::showSettings);
        HBox header = new HBox(12, label(JackarooApp.TITLE, "small-title"), spacer(), round, rules, settings, home);
        header.getStyleClass().add("table-header");
        header.setAlignment(Pos.CENTER_LEFT);
        setTop(header);

        VBox turnPanel = new VBox(4, label("CURRENT TURN", "section-label"), turn, status);
        turnPanel.getStyleClass().add("turn-panel");
        VBox sidebar = new VBox(12, turnPanel, label("SEATS", "section-label"), seats,
                label("MATCH LOG", "section-label"), journal);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(350);
        sidebar.setMinWidth(350);
        VBox key = new VBox(10, label("BOARD KEY", "section-label"),
                label("○  Base", "key-item"), label("◆  Safe entry", "key-item"),
                label("◎  Trap hit", "key-item"), label("↻  Clockwise", "key-item"));
        key.getStyleClass().add("board-key");
        key.setMinWidth(110);
        HBox center = new HBox(16, key, board, sidebar);
        center.getStyleClass().add("table-body");
        HBox.setHgrow(board, Priority.ALWAYS);
        setCenter(center);

        VBox handPanel = new VBox(7, label("YOUR HAND", "section-label"), hand);
        handPanel.setPrefWidth(500);
        HBox pickers = new HBox(13, piecePicker, splitGroup, selection);
        pickers.setAlignment(Pos.CENTER_LEFT);
        HBox buttons = new HBox(8, play, discard, clear);
        buttons.setAlignment(Pos.CENTER_LEFT);
        VBox controls = new VBox(5, cardTitle, cardDetail, instruction, pickers, buttons);
        controls.getStyleClass().add("card-controls");
        HBox.setHgrow(controls, Priority.ALWAYS);
        HBox footer = new HBox(20, handPanel, controls);
        footer.getStyleClass().add("table-footer");
        setBottom(footer);
    }

    public void render(State state) {
        updating = true;
        try {
            Game game = state.game();
            List<Player> players = game.getPlayers();
            Colour current = game.getActivePlayerColour();
            Colour next = game.getNextPlayerColour();
            Player active = players.stream().filter(player -> player.getColour() == current).findFirst().orElseThrow();
            String activeName = active == players.get(0) ? "Your move" : active.getName() + "’s move";
            turn.setText(activeName + "  ·  " + TableTheme.colourName(current));
            turn.setStyle("-fx-text-fill: " + TableTheme.cssColour(current) + ";");
            round.setText("ROUND " + game.getRoundNumber());
            status.setText(state.status());
            board.render(game, state.marbles(), state.traps(), state.interactive());
            seats.getChildren().setAll(players.stream().map(player -> seat(game, player, current, next)).toList());

            journal.getChildren().setAll(state.journal().stream().map(text -> {
                Label line = label(text, "journal-line");
                line.setWrapText(true);
                return line;
            }).toList());
            hand.getChildren().setAll(players.get(0).getHand().stream()
                    .map(card -> cardButton(card, card == state.card(), state.interactive())).toList());
            if (state.card() == null) {
                cardTitle.setText("Choose a card");
                cardDetail.setText("");
            } else {
                cardTitle.setText(CardFace.detail(state.card()));
                cardDetail.setText(state.card().getDescription());
            }
            instruction.setText(state.instruction());
            selection.setText(state.marbles().isEmpty() ? "" : state.marbles().size() + " selected");
            split.setValue(state.split());
            splitPair.setText(state.split() == null ? "" : state.split() + " + " + (7 - state.split()));
            boolean seven = state.card() instanceof Seven && state.marbles().size() == 2;
            splitGroup.setVisible(seven);
            splitGroup.setManaged(seven);
            split.setDisable(!state.interactive());
            play.setText(state.action());
            play.setDisable(!state.interactive());
            discard.setDisable(!state.interactive() || state.card() == null);
            clear.setDisable(!state.interactive() || (state.card() == null && state.marbles().isEmpty()));
            piecePicker.getSelectionModel().clearSelection();
            piecePicker.setValue(null);
            piecePicker.getItems().setAll(pieces(game, players.get(0).getColour()));
            piecePicker.setDisable(!state.interactive() || piecePicker.getItems().isEmpty());
        } finally {
            updating = false;
        }
    }

    private HBox seat(Game game, Player player, Colour current, Colour next) {
        Colour colour = player.getColour();
        Label name = label(player.getName(), "seat-name");
        name.setMaxWidth(134);
        Label colourName = label(TableTheme.colourName(colour), "seat-detail");
        VBox identity = new VBox(1, name, colourName);
        SafeZone safe = game.getBoard().getSafeZones().stream().filter(zone -> zone.getColour() == colour)
                .findFirst().orElseThrow();
        long count = safe.getCells().stream().filter(cell -> cell.getMarble() != null).count();
        int cards = player.getHand().size();
        Label stats = label(cards + (cards == 1 ? " card" : " cards") + "  /  " + count + " safe", "seat-detail");
        Label flag = label(colour == current ? "NOW" : colour == next ? "NEXT" : "", "seat-flag");
        HBox row = new HBox(9, new Circle(5, TableTheme.marble(colour)), identity, spacer(), stats, flag);
        row.getStyleClass().add("seat");
        row.pseudoClassStateChanged(ACTIVE, colour == current);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private Button cardButton(Card card, boolean chosen, boolean interactive) {
        Label rank = label(CardFace.rank(card), "card-rank");
        Label suit = label(CardFace.suit(card), "card-suit");
        Label name = label(CardFace.title(card), "card-name");
        name.setWrapText(true);
        VBox face = new VBox(1, rank, suit, name);
        face.setAlignment(Pos.CENTER_LEFT);
        Button button = new Button();
        button.getStyleClass().add("playing-card");
        if (CardFace.suit(card).equals("♥") || CardFace.suit(card).equals("♦")) {
            button.getStyleClass().add("warm-card");
        }
        button.setGraphic(face);
        button.setAccessibleText(CardFace.detail(card));
        button.setAccessibleHelp(card.getDescription());
        button.setTooltip(new Tooltip(card.getDescription()));
        button.setOnAction(event -> actions.chooseCard(card));
        button.setDisable(!interactive);
        button.pseudoClassStateChanged(SELECTED, chosen);
        return button;
    }

    private List<Piece> pieces(Game game, Colour human) {
        var choices = new java.util.ArrayList<Piece>();
        var track = game.getBoard().getTrack();
        for (int i = 0; i < track.size(); i++) {
            Marble piece = track.get(i).getMarble();
            if (piece != null) {
                String location = switch (track.get(i).getCellType()) {
                    case BASE -> "Base · Track " + (i + 1);
                    case ENTRY -> "Track " + (i + 1) + " · safe entry";
                    default -> "Track " + (i + 1);
                };
                choices.add(new Piece(piece, location));
            }
        }
        for (SafeZone zone : game.getBoard().getSafeZones()) {
            if (zone.getColour() != human) continue;
            for (int i = 0; i < zone.getCells().size(); i++) {
                Marble piece = zone.getCells().get(i).getMarble();
                if (piece != null) choices.add(new Piece(piece, "Safe " + (i + 1)));
            }
        }
        return choices;
    }

    static Button button(String text, String id, Runnable action) {
        Button button = new Button(text);
        button.setId(id);
        button.setOnAction(event -> action.run());
        return button;
    }

    static Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    private static Node spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }
}
