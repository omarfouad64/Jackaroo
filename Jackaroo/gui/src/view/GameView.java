package view;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

import app.JackarooApp;
import engine.Game;
import engine.board.Board.TrapHit;
import engine.board.Cell;
import engine.board.SafeZone;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.css.PseudoClass;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
import model.player.CPU;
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

    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("chosen");
    private static final PseudoClass ACTIVE = PseudoClass.getPseudoClass("active-turn");
    private static final PseudoClass YOUR_TURN = PseudoClass.getPseudoClass("your-turn");
    private static final PseudoClass HAS_SELECTION = PseudoClass.getPseudoClass("has-selection");
    private static final double HAND_CARD_WIDTH = 84;
    private static final double HAND_CARD_HEIGHT = 90;
    private final Actions actions;
    private final Playback playback;
    private final Map<Card, FaceButton> cardButtons = new IdentityHashMap<>();
    private final Map<Colour, List<Canvas>> computerHands = new EnumMap<>(Colour.class);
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
    private final SplitChooser split;
    private final Button play;
    private final Button discard;
    private final Button clear;
    private List<String> visibleJournal = List.of();
    private CardFlight flight;
    private Node flightOrigin;
    private DeckTheme deckTheme;

    public GameView(Actions actions, Playback playback, Colour playerColour, DeckTheme deckTheme) {
        this.actions = actions;
        this.playback = playback;
        this.deckTheme = deckTheme;
        getStyleClass().add("match");
        setId("match-view");
        board = new BoardCanvas(actions::chooseMarble, location::setText, playback, deckTheme);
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

        split = new SplitChooser(playback, actions::changeSplit);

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
        turn.setId("active-player");
        turn.setWrapText(true);
        turn.setMinHeight(Region.USE_PREF_SIZE);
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
                legend(BoardCanvas.KeyIcon.TRACK, playerColour, "Track", "100 cells, clockwise"),
                legend(BoardCanvas.KeyIcon.BASE, playerColour, "Base", "Field from home"),
                legend(BoardCanvas.KeyIcon.ENTRY, playerColour, "Safe entry", "Start of a safe lane"),
                legend(BoardCanvas.KeyIcon.SAFE, playerColour, "Safe cell", "Protected finish"),
                legend(BoardCanvas.KeyIcon.HOME, playerColour, "Home tray", "Marbles off the track"),
                legend(BoardCanvas.KeyIcon.TRAP, playerColour, "Trap hit", "Marble sent home"),
                marbleSelection, location);
        key.getStyleClass().add("board-key");
        key.setMinWidth(155);
        key.setMaxWidth(155);
        HBox center = new HBox(12, key, board, sidebar);
        center.getStyleClass().add("table-body");
        HBox.setHgrow(board, Priority.ALWAYS);
        setCenter(center);

        VBox handPanel = new VBox(7, label("YOUR HAND", "section-label"), hand);
        handPanel.setMinWidth(380);
        HBox buttons = new HBox(8, split, spacer(), play, discard, clear);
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
        Game game = state.game();
        List<Player> players = game.getPlayers();
        Colour current = game.getActivePlayerColour();
        Colour next = game.getNextPlayerColour();
        Player active = players.stream().filter(player -> player.getColour() == current).findFirst().orElseThrow();
        boolean humanTurn = active == players.get(0);
        String turnName = active.getName();
        boolean turnChanged = !turnName.equals(turn.getText());
        if (turnChanged) {
            turn.setText(turnName);
            playback.reveal(turn, 0.45, 520);
        }
        turnPanel.setStyle(TableTheme.seatStyle(current));
        turnPanel.pseudoClassStateChanged(YOUR_TURN, humanTurn);
        round.setText("ROUND " + game.getRoundNumber());
        status.setText(state.status());
        board.render(game, state.marbles(), state.traps(), state.interactive());
        seats.getChildren().setAll(players.stream().map(player -> seat(game, player, current, next)).toList());
        if (turnChanged) {
            playback.reveal(seats.getChildren().get(players.indexOf(active)), .48, 440);
        }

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
            if (!journal.getChildren().isEmpty()) playback.reveal(journal.getChildren().get(0), .40, 450);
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
        selection.setText(selectionLocations(game, state.marbles()));
        marbleSelection.pseudoClassStateChanged(HAS_SELECTION, !state.marbles().isEmpty());
        split.render(state.split(), state.interactive() && state.card() instanceof Seven && state.marbles().size() == 2);
        play.setText(state.action());
        play.setDisable(!state.interactive());
        discard.setDisable(!state.interactive() || state.card() == null);
        clear.setDisable(!state.interactive() || (state.card() == null && state.marbles().isEmpty()));
    }

    public boolean dismissSplit() {
        return split.dismiss();
    }

    public boolean cardInFlight() {
        return flight != null;
    }

    public void setDeckTheme(DeckTheme theme) {
        if (deckTheme == theme) return;
        deckTheme = theme;
        board.setDeckTheme(theme);
        cardButtons.values().forEach(FaceButton::paint);
    }

    public boolean animateCard(Player player, Card card, Runnable landed) {
        boolean faceDown = player instanceof CPU;
        Node origin = cardButtons.get(card);
        if (faceDown) {
            List<Canvas> backs = computerHands.getOrDefault(player.getColour(), List.of());
            int index = player.getHand().indexOf(card);
            origin = index >= 0 && index < backs.size() ? backs.get(index) : null;
        }
        Bounds pit = board.firePitInScene();
        if (origin == null || origin.getScene() == null || pit == null) return false;

        Bounds start = sceneToLocal(origin.localToScene(origin.getLayoutBounds()));
        if (start.getWidth() == 0 || start.getHeight() == 0) return false;
        flight = new CardFlight(card, player.getColour(), faceDown, start, sceneToLocal(pit),
                origin.getRotate(), deckTheme, playback, () -> {
                    endFlight(player.getColour());
                    landed.run();
                });
        flightOrigin = origin;
        dismissSplit();
        split.setDisable(true);
        board.holdDuringFlight();
        flightOrigin.setVisible(false);
        hand.setMouseTransparent(true);
        play.setDisable(true);
        discard.setDisable(true);
        clear.setDisable(true);
        getChildren().add(flight);
        flight.play();
        return true;
    }

    public void cancelCardFlight() {
        if (flight != null) endFlight(null);
    }

    private void endFlight(Colour landingColour) {
        flight.stop();
        getChildren().remove(flight);
        flight = null;
        flightOrigin.setVisible(true);
        flightOrigin = null;
        hand.setMouseTransparent(false);
        split.setDisable(false);
        board.releaseAfterFlight(landingColour);
    }

    private static HBox legend(BoardCanvas.KeyIcon symbol, Colour playerColour, String title, String details) {
        Label name = label(title, "key-title");
        Label description = label(details, "key-item");
        description.setWrapText(true);
        HBox line = new HBox(7, symbol.preview(playerColour), new VBox(1, name, description));
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    private static String selectionLocations(Game game, List<Marble> selected) {
        if (selected.isEmpty()) return "Click a marble on the board";
        StringJoiner summary = new StringJoiner("\n");
        for (int i = 0; i < selected.size(); i++) {
            Marble marble = selected.get(i);
            summary.add("#" + (i + 1) + "  " + TableTheme.colourName(marble.getColour()) + " · "
                    + marbleLocation(game, marble));
        }
        return summary.toString();
    }

    private static String marbleLocation(Game game, Marble marble) {
        List<Cell> track = game.getBoard().getTrack();
        for (int i = 0; i < track.size(); i++) {
            Cell cell = track.get(i);
            if (cell.getMarble() != marble) continue;
            return switch (cell.getCellType()) {
                case BASE -> "Base · Track " + (i + 1);
                case ENTRY -> "Track " + (i + 1) + " · entry";
                default -> "Track " + (i + 1);
            };
        }
        for (SafeZone zone : game.getBoard().getSafeZones()) {
            for (int i = 0; i < zone.getCells().size(); i++) {
                if (zone.getCells().get(i).getMarble() == marble) return "Safe " + (i + 1);
            }
        }
        return "Home";
    }

    private HBox seat(Game game, Player player, Colour current, Colour next) {
        Colour colour = player.getColour();
        Label name = label(player.getName(), "seat-name");
        name.setMaxWidth(134);
        name.setTooltip(new Tooltip(player.getName()));
        Label colourName = label(TableTheme.colourName(colour), "seat-colour");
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
        VBox progress = new VBox(3);
        progress.setAlignment(Pos.CENTER_RIGHT);
        if (player instanceof CPU) {
            HBox backs = new HBox(3);
            backs.setAlignment(Pos.CENTER_RIGHT);
            List<Canvas> visibleCards = new ArrayList<>();
            for (int i = 0; i < cards; i++) {
                Canvas back = new Canvas(16, 21);
                back.getStyleClass().add("cpu-card-back");
                CardFace.paintBack(back.getGraphicsContext2D(), back.getWidth(), back.getHeight(), colour, deckTheme);
                visibleCards.add(back);
            }
            backs.getChildren().addAll(visibleCards);
            computerHands.put(colour, visibleCards);
            progress.getChildren().add(backs);
        }
        progress.getChildren().add(stats);
        HBox row = new HBox(9, new Circle(active ? 7 : 5, TableTheme.marble(colour)), identity, spacer(), progress);
        row.getStyleClass().add("seat");
        row.setStyle(TableTheme.seatStyle(colour));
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
        private final Card card;
        private final Canvas face = new Canvas(HAND_CARD_WIDTH, HAND_CARD_HEIGHT);
        private Timeline motion;
        private boolean chosen;
        private boolean hoverSuppressed;

        FaceButton(Card card) {
            this.card = card;
            getStyleClass().add("playing-card");
            setGraphic(face);
            paint();
            setAccessibleText(CardFace.detail(card));
            setAccessibleHelp(card.getDescription());
            setTooltip(new Tooltip(card.getDescription()));
            setOnAction(event -> actions.chooseCard(card));
            hoverProperty().addListener((property, previous, hovered) -> {
                if (!hovered) hoverSuppressed = false;
                settle();
            });
            disabledProperty().addListener((property, previous, disabled) -> settle());
        }

        void paint() {
            face.getGraphicsContext2D().clearRect(0, 0, HAND_CARD_WIDTH, HAND_CARD_HEIGHT);
            CardFace.paintFront(face.getGraphicsContext2D(), 0, 0, HAND_CARD_WIDTH, HAND_CARD_HEIGHT, card, deckTheme);
        }

        void update(boolean selected, boolean interactive) {
            setDisable(!interactive);
            if (selected != chosen) {
                hoverSuppressed = !selected && isHover();
                chosen = selected;
                pseudoClassStateChanged(SELECTED, chosen);
                settle();
            }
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
        region.setMouseTransparent(true);
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }
}
