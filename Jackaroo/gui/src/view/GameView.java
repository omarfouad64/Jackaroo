package view;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

import app.JackarooApp;
import engine.Game;
import engine.board.Board.TrapHit;
import engine.board.SafeZone;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;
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

    private record Piece(Marble marble, String location, int number) {
        @Override
        public String toString() {
            return TableTheme.colourName(marble.getColour()) + " · " + location;
        }
    }

    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("chosen");
    private static final PseudoClass ACTIVE = PseudoClass.getPseudoClass("active-turn");
    private static final PseudoClass YOUR_TURN = PseudoClass.getPseudoClass("your-turn");
    private static final PseudoClass HAS_SELECTION = PseudoClass.getPseudoClass("has-selection");
    private static final PseudoClass HOVER_SUPPRESSED = PseudoClass.getPseudoClass("hover-suppressed");
    private final Actions actions;
    private final Playback playback;
    private final Map<Card, FaceButton> cardButtons = new IdentityHashMap<>();
    private final BoardCanvas board;
    private final VBox seats = new VBox(7);
    private final VBox journal = new VBox(5);
    private final ScrollPane journalScroll = new ScrollPane(journal);
    private final HBox hand = new HBox(10);
    private final Label turn = label("", "turn-name");
    private final VBox turnPanel;
    private final Label round = label("", "section-label");
    private final Label status = label("", "turn-status");
    private final Label cardTitle = label("", "card-detail-title");
    private final Text cardDetail = new Text();
    private final Label instruction = label("", "card-instruction");
    private final Label selection = label("None", "selection-summary");
    private final VBox marbleSelection;
    private final Label location = label("Hover a cell to see its position.", "board-readout");
    private final ComboBox<Integer> split = new ComboBox<>();
    private final ComboBox<Piece> piecePicker = new ComboBox<>();
    private final Label splitLabel = label("Seven split", "section-label");
    private final Label splitPair = label("", "selection-summary");
    private final HBox splitGroup = new HBox(8, splitLabel, split, splitPair);
    private final Button play;
    private final Button discard;
    private final Button clear;
    private List<String> visibleJournal = List.of();
    private boolean updating;

    public GameView(Actions actions, Playback playback) {
        this.actions = actions;
        this.playback = playback;
        getStyleClass().add("match");
        setId("match-view");
        board = new BoardCanvas(actions::chooseMarble, location::setText, playback);
        board.setPrefWidth(710);
        board.setPrefHeight(615);
        round.setId("round-number");
        status.setId("turn-status");
        status.setWrapText(true);
        cardDetail.setId("card-description");
        cardDetail.getStyleClass().add("card-description");
        TextFlow description = new TextFlow(cardDetail);
        description.getStyleClass().add("card-detail");
        description.setMinHeight(Region.USE_PREF_SIZE);
        instruction.setMinHeight(Region.USE_PREF_SIZE);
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
        piecePicker.setCellFactory(list -> new ListCell<>() {
            {
                getStyleClass().add("marble-option");
            }

            @Override
            protected void updateItem(Piece item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    pseudoClassStateChanged(SELECTED, false);
                    setText(null);
                    setAccessibleText(null);
                    return;
                }
                int number = item.number();
                pseudoClassStateChanged(SELECTED, number > 0);
                setText(number > 0 ? "#" + number + "  " + item : item.toString());
                setAccessibleText(number > 0 ? "Selected marble " + number + ", " + item : null);
            }
        });
        piecePicker.setOnAction(event -> {
            if (!updating && piecePicker.getValue() != null) actions.chooseMarble(piecePicker.getValue().marble());
        });
        playback.animateDropdown(split);
        playback.animateDropdown(piecePicker);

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

        turnPanel = new VBox(4, label("CURRENT TURN", "section-label"), turn, status);
        turnPanel.getStyleClass().add("turn-panel");
        journalScroll.getStyleClass().add("match-log-scroll");
        journalScroll.setId("match-log");
        journalScroll.setFitToWidth(true);
        journalScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        journalScroll.setMinHeight(60);
        VBox.setVgrow(journalScroll, Priority.ALWAYS);
        VBox sidebar = new VBox(10, turnPanel, label("SEATS", "section-label"), seats,
                label("MATCH LOG", "section-label"), journalScroll);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(306);
        sidebar.setMinWidth(306);
        location.setId("board-location");
        location.setWrapText(true);
        selection.setWrapText(true);
        selection.setId("selected-marbles");
        selection.setMinHeight(Region.USE_PREF_SIZE);
        marbleSelection = new VBox(4, label("SELECTED MARBLES", "section-label"), selection);
        marbleSelection.getStyleClass().add("marble-selection");
        VBox key = new VBox(12, label("BOARD KEY", "section-label"),
                legend(BoardCanvas.KeyIcon.TRACK, "Track", "100 cells, clockwise"),
                legend(BoardCanvas.KeyIcon.BASE, "Base", "Field from home"),
                legend(BoardCanvas.KeyIcon.ENTRY, "Safe entry", "Start of a safe lane"),
                legend(BoardCanvas.KeyIcon.SAFE, "Safe cell", "Protected finish"),
                legend(BoardCanvas.KeyIcon.HOME, "Home tray", "Marbles off the track"),
                legend(BoardCanvas.KeyIcon.TRAP, "Trap hit", "Marble sent home"),
                location, marbleSelection);
        key.getStyleClass().add("board-key");
        key.setMinWidth(155);
        key.setMaxWidth(155);
        HBox center = new HBox(12, key, board, sidebar);
        center.getStyleClass().add("table-body");
        HBox.setHgrow(board, Priority.ALWAYS);
        setCenter(center);

        VBox handPanel = new VBox(9, label("YOUR HAND", "section-label"), hand);
        handPanel.setMinWidth(424);
        HBox buttons = new HBox(8, piecePicker, splitGroup, spacer(), play, discard, clear);
        buttons.setAlignment(Pos.CENTER_LEFT);
        VBox controls = new VBox(4, cardTitle, description, instruction, buttons);
        controls.getStyleClass().add("card-controls");
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.setMinHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(controls, Priority.ALWAYS);
        HBox footer = new HBox(15, handPanel, controls);
        footer.getStyleClass().add("table-footer");
        footer.setMinHeight(Region.USE_PREF_SIZE);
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
            boolean humanTurn = active == players.get(0);
            String activeName = humanTurn ? "Your turn" : active.getName() + "’s turn";
            String turnName = activeName + "  ·  " + TableTheme.colourName(current);
            if (!turnName.equals(turn.getText())) {
                turn.setText(turnName);
                playback.reveal(turn, 0.45, 520);
            }
            turnPanel.pseudoClassStateChanged(YOUR_TURN, humanTurn);
            round.setText("ROUND " + game.getRoundNumber());
            status.setText(state.status());
            board.render(game, state.marbles(), state.traps(), state.interactive());
            seats.getChildren().setAll(players.stream().map(player -> seat(game, player, current, next)).toList());

            if (!visibleJournal.equals(state.journal())) {
                visibleJournal = state.journal();
                journal.getChildren().setAll(visibleJournal.stream().map(text -> {
                    Label line = label(text, "journal-line");
                    line.setWrapText(true);
                    line.setMinHeight(Region.USE_PREF_SIZE);
                    line.setMaxWidth(Double.MAX_VALUE);
                    return line;
                }).toList());
                journalScroll.setVvalue(0);
            }
            renderHand(players.get(0).getHand(), state.card(), state.interactive());
            if (state.card() == null) {
                cardTitle.setText("Choose a card");
                cardDetail.setText("");
            } else {
                cardTitle.setText(CardFace.detail(state.card()));
                cardDetail.setText(state.card().getDescription());
            }
            instruction.setText(state.instruction());
            List<Piece> available = pieces(game, players.get(0).getColour(), state.marbles());
            selection.setText(selectionLocations(state.marbles(), available));
            marbleSelection.pseudoClassStateChanged(HAS_SELECTION, !state.marbles().isEmpty());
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
            piecePicker.getItems().setAll(available);
            piecePicker.setDisable(!state.interactive() || piecePicker.getItems().isEmpty());
        } finally {
            updating = false;
        }
    }

    private static HBox legend(BoardCanvas.KeyIcon symbol, String title, String details) {
        Label name = label(title, "key-title");
        Label description = label(details, "key-item");
        description.setWrapText(true);
        HBox line = new HBox(7, symbol.preview(), new VBox(1, name, description));
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    private static String selectionLocations(List<Marble> selected, List<Piece> available) {
        if (selected.isEmpty()) return "None";
        StringJoiner summary = new StringJoiner("\n");
        for (int i = 0; i < selected.size(); i++) {
            Marble marble = selected.get(i);
            String location = available.stream().filter(piece -> piece.marble() == marble)
                    .map(Piece::location).findFirst().orElse("Off board");
            summary.add("#" + (i + 1) + "  " + TableTheme.colourName(marble.getColour()) + " · " + location);
        }
        return summary.toString();
    }

    private HBox seat(Game game, Player player, Colour current, Colour next) {
        Colour colour = player.getColour();
        Label name = label(player.getName(), "seat-name");
        name.setMaxWidth(134);
        name.setTooltip(new Tooltip(player.getName()));
        Label colourName = label(TableTheme.colourName(colour), "seat-detail");
        boolean active = colour == current;
        Label flag = label(active ? "CURRENT TURN" : "NEXT TURN", "seat-flag");
        HBox detail = new HBox(6, colourName);
        detail.setAlignment(Pos.CENTER_LEFT);
        if (active || colour == next) detail.getChildren().add(flag);
        VBox identity = new VBox(1, name, detail);
        SafeZone safe = game.getBoard().getSafeZones().stream().filter(zone -> zone.getColour() == colour)
                .findFirst().orElseThrow();
        long count = safe.getCells().stream().filter(cell -> cell.getMarble() != null).count();
        int cards = player.getHand().size();
        Label stats = label(cards + (cards == 1 ? " card" : " cards") + "  /  " + count + " safe", "seat-detail");
        HBox row = new HBox(9, new Circle(active ? 7 : 5, TableTheme.marble(colour)), identity, spacer(), stats);
        row.getStyleClass().add("seat");
        row.pseudoClassStateChanged(ACTIVE, active);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void renderHand(List<Card> cards, Card chosen, boolean interactive) {
        cardButtons.keySet().removeIf(card -> !cards.contains(card));
        List<FaceButton> faces = cards.stream().map(card -> {
            FaceButton button = cardButtons.computeIfAbsent(card, FaceButton::new);
            button.update(card == chosen, interactive);
            return button;
        }).toList();
        if (!hand.getChildren().equals(faces)) {
            hand.getChildren().setAll(faces);
            playback.reveal(hand, 0.55, 430);
        }
    }

    private final class FaceButton extends Button {
        private Timeline motion;
        private boolean chosen;
        private boolean hoverSuppressed;

        FaceButton(Card card) {
            Label rank = label(CardFace.rank(card), "card-rank");
            Label suit = label(CardFace.suit(card), "card-suit");
            Label name = label(CardFace.title(card), "card-name");
            name.setWrapText(true);
            VBox face = new VBox(1, rank, suit, name);
            face.setAlignment(Pos.CENTER_LEFT);
            getStyleClass().add("playing-card");
            if (CardFace.suit(card).equals("♥") || CardFace.suit(card).equals("♦")) getStyleClass().add("warm-card");
            setGraphic(face);
            setAccessibleText(CardFace.detail(card));
            setAccessibleHelp(card.getDescription());
            setTooltip(new Tooltip(card.getDescription()));
            setOnAction(event -> actions.chooseCard(card));
            hoverProperty().addListener((property, previous, hovered) -> {
                if (!hovered) setHoverSuppressed(false);
                settle();
            });
            disabledProperty().addListener((property, previous, disabled) -> settle());
        }

        void update(boolean selected, boolean interactive) {
            setDisable(!interactive);
            if (selected != chosen) {
                setHoverSuppressed(!selected && isHover());
                chosen = selected;
                pseudoClassStateChanged(SELECTED, chosen);
                settle();
            }
        }

        private void setHoverSuppressed(boolean suppressed) {
            hoverSuppressed = suppressed;
            pseudoClassStateChanged(HOVER_SUPPRESSED, suppressed);
        }

        private void settle() {
            boolean hover = isHover() && !isDisabled() && !hoverSuppressed;
            double lift = chosen ? -7 : hover ? -4 : 0;
            double tilt = hover && !chosen ? -2.3 : 0;
            if (motion != null) {
                motion.stop();
                motion.rateProperty().unbind();
            }
            motion = new Timeline(new KeyFrame(Duration.millis(280),
                    new KeyValue(translateYProperty(), lift, Interpolator.EASE_OUT),
                    new KeyValue(rotateProperty(), tilt, Interpolator.EASE_OUT)));
            playback.bind(motion);
            motion.play();
        }
    }

    private List<Piece> pieces(Game game, Colour human, List<Marble> selected) {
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
                choices.add(new Piece(piece, location, selected.indexOf(piece) + 1));
            }
        }
        for (SafeZone zone : game.getBoard().getSafeZones()) {
            if (zone.getColour() != human) continue;
            for (int i = 0; i < zone.getCells().size(); i++) {
                Marble piece = zone.getCells().get(i).getMarble();
                if (piece != null) choices.add(new Piece(piece, "Safe " + (i + 1), selected.indexOf(piece) + 1));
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
