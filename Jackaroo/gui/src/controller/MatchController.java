package controller;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import engine.Game;
import engine.board.Board.TrapHit;
import exception.GameException;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Colour;
import model.card.Card;
import model.card.standard.Ace;
import model.card.standard.King;
import model.card.standard.Seven;
import model.player.CPU;
import model.player.Marble;
import model.player.Player;
import view.DeckTheme;
import view.GameView;
import view.InfoPanels;
import view.MenuView;
import view.Playback;

public final class MatchController implements GameView.Actions {
    private static final double WIDTH = 1280;
    private static final double HEIGHT = 820;
    private static final Duration CPU_DELAY = Duration.millis(3200);
    private static final int LOG_LIMIT = 24;
    private static final List<KeyCode> SEAT_KEYS = List.of(KeyCode.DIGIT1, KeyCode.DIGIT2, KeyCode.DIGIT3, KeyCode.DIGIT4);

    private final Stage stage;
    private final StackPane surface = new StackPane();
    private final Scale viewScale = new Scale(1, 1, 0, 0);
    private final Region viewport = new Region() {
        {
            getChildren().add(surface);
            getStyleClass().add("viewport");
        }

        @Override
        protected void layoutChildren() {
            double scale = Math.min(getWidth() / WIDTH, getHeight() / HEIGHT);
            viewScale.setX(scale);
            viewScale.setY(scale);
            surface.resizeRelocate((getWidth() - WIDTH * scale) / 2, (getHeight() - HEIGHT * scale) / 2, WIDTH, HEIGHT);
        }
    };
    private final PauseTransition wait = new PauseTransition(CPU_DELAY);
    private final Playback playback = new Playback();
    private DeckTheme deckTheme = DeckTheme.BRASS_COURT;
    private final ArrayDeque<String> journal = new ArrayDeque<>();
    private final ArrayList<Marble> marbles = new ArrayList<>();
    private Game game;
    private GameView match;
    private Card selected;
    private List<TrapHit> lastTraps = List.of();
    private Runnable dismiss;
    private String playerName = "";
    private String status = "";
    private Integer split;

    public MatchController(Stage stage) {
        this.stage = stage;
        surface.setManaged(false);
        surface.getTransforms().add(viewScale);
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("Press F11 or Alt+Enter to return to windowed mode.");
        playback.bind(wait);
        wait.setOnFinished(event -> playAutomatedTurn());
        showMenu();
    }

    public Region root() {
        return viewport;
    }

    public void stop() {
        wait.stop();
        if (match != null) match.cancelCardFlight();
    }

    public void bindKeys(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            KeyCode key = event.getCode();
            if (key == KeyCode.F11 || (key == KeyCode.ENTER && event.isAltDown())) {
                stage.setFullScreen(!stage.isFullScreen());
                event.consume();
                return;
            }
            if (scene.getFocusOwner() instanceof ComboBox<?> options && options.isShowing()) {
                return;
            }
            if (dismiss != null) {
                if (key == KeyCode.ESCAPE) {
                    dismiss.run();
                    event.consume();
                }
                return;
            }
            if (key == KeyCode.ESCAPE && match != null && match.dismissSplit()) {
                event.consume();
                return;
            }
            if (!interactive()) return;
            int seat = SEAT_KEYS.indexOf(key);
            if (event.isShortcutDown() && seat >= 0) {
                shortcutField(seat);
            } else if (key == KeyCode.ESCAPE) {
                clearSelection();
            } else if (key == KeyCode.F && !event.isShortcutDown()) {
                fieldWithCard();
            } else if (key == KeyCode.ENTER && !(scene.getFocusOwner() instanceof Button)
                    && !(scene.getFocusOwner() instanceof ComboBox<?>) && !(scene.getFocusOwner() instanceof TextInputControl)) {
                playCard();
            } else {
                return;
            }
            event.consume();
        });
    }

    private void showMenu() {
        stop();
        dismiss = null;
        game = null;
        match = null;
        showPage(new MenuView(this::start, this::showRules, this::showSettings, stage::close, playerName));
    }

    private void start(String name) {
        try {
            game = new Game(name);
        } catch (IOException failure) {
            notice("Could not start a match", failure.getMessage(), "Close", this::closeNotice, null, null);
            return;
        }
        playerName = name;
        journal.clear();
        lastTraps = List.of();
        clearInput();
        status = "Select a card. An Ace or King can field your first marble.";
        log("Opening hands dealt.");
        match = new GameView(this, playback, game.getPlayers().get(0).getColour(), deckTheme);
        showPage(match);
        refresh();
        match.requestFocus();
    }

    @Override
    public void chooseCard(Card card) {
        if (!interactive()) return;
        selected = selected == card ? null : card;
        refresh();
    }

    @Override
    public void chooseMarble(Marble marble) {
        if (!interactive()) return;
        if (!marbles.remove(marble)) {
            if (marbles.size() == 2) {
                notice("Two marbles already selected", "Deselect one of the numbered marbles before choosing another.",
                        "Continue", this::closeNotice, null, null);
                return;
            }
            marbles.add(marble);
        }
        refresh();
    }

    @Override
    public void changeSplit(int distance) {
        if (interactive() && selected instanceof Seven && marbles.size() == 2) {
            split = distance;
            refresh();
        }
    }

    @Override
    public void playCard() {
        if (!interactive()) return;
        attempt(selected, marbles, split);
    }

    private void attempt(Card chosen, List<Marble> pieces, Integer distance) {
        TurnGuide.Cue cue = TurnGuide.assess(chosen, pieces, distance);
        if (cue.problem() != null) {
            retry(cue.problem());
            return;
        }
        int oldSplit = game.getBoard().getSplitDistance();
        PlayEffects before = PlayEffects.capture(game);
        try {
            game.deselectAll();
            game.selectCard(chosen);
            for (Marble marble : pieces) game.selectMarble(marble);
            if (distance != null) game.editSplitDistance(distance);
            game.playPlayerTurn();
        } catch (GameException invalidAction) {
            game.deselectAll();
            game.getBoard().setSplitDistance(oldSplit);
            retry(invalidAction.getMessage() + "\n\nAdjust your selection, choose another card, or discard to pass.");
            return;
        }
        completeTurn(playedCard(activePlayer(), chosen, before), game.getBoard().getTrapHits());
    }

    @Override
    public void discardCard() {
        if (!interactive()) return;
        Card chosen = selected;
        if (chosen == null) {
            retry("Select the card you want to discard first.");
            return;
        }
        notice("Discard " + cardName(chosen) + "?", "The card goes to the fire pit and your turn ends.",
                "Discard and pass", () -> pass(chosen), "Keep playing", this::closeNotice);
    }

    private void pass(Card chosen) {
        try {
            game.deselectAll();
            game.selectCard(chosen);
            completeTurn("You discarded " + cardName(chosen) + ".", List.of());
        } catch (GameException invalidSelection) {
            retry(invalidSelection.getMessage());
        }
    }

    private void retry(String message) {
        notice("Your turn is still open", message, "Back to your turn", this::closeNotice, null, null);
    }

    @Override
    public void clearSelection() {
        if (!interactive()) return;
        game.deselectAll();
        clearInput();
        refresh();
    }

    @Override
    public void showRules() {
        panel("How to play", InfoPanels.guide(), 680, "Back", this::closeNotice, null, null);
    }

    @Override
    public void showSettings() {
        panel("Settings", InfoPanels.settings(playback, deckTheme, this::changeDeckTheme), 570,
                "Done", this::closeNotice, null, null);
    }

    private void changeDeckTheme(DeckTheme theme) {
        if (theme == deckTheme) return;
        deckTheme = theme;
        if (match != null) {
            match.setDeckTheme(theme);
            refresh();
        }
    }

    @Override
    public void requestMenu() {
        if (game == null) return;
        notice("Leave this match?", "Returning to the menu ends the current match.",
                "Return to menu", this::showMenu, "Keep playing", this::closeNotice);
    }

    private void fieldWithCard() {
        Card field = selected instanceof Ace || selected instanceof King ? selected
                : activePlayer().getHand().stream().filter(card -> card instanceof Ace || card instanceof King)
                        .findFirst().orElse(null);
        if (field == null) {
            notice("Fielding needs an Ace or King", "Choose a different action or discard a card.",
                    "Continue", this::closeNotice, null, null);
            return;
        }
        attempt(field, List.of(), null);
    }

    private void shortcutField(int seat) {
        Player player = game.getPlayers().get(seat);
        try {
            game.fieldMarble(player.getColour());
            log(player.getName() + " fielded a marble using the demonstration shortcut.");
            refresh();
        } catch (GameException failure) {
            notice("Could not field a marble", failure.getMessage(), "Continue", this::closeNotice, null, null);
        }
    }

    private void playAutomatedTurn() {
        if (game == null || dismiss != null || game.checkWin() != null) return;
        Player active = activePlayer();
        if (game.isTurnSkipped()) {
            completeTurn(active.getName() + " skipped a turn after a discard.", List.of());
        } else if (active instanceof CPU cpu) {
            PlayEffects before = PlayEffects.capture(game);
            try {
                game.playPlayerTurn();
                Card card = cpu.getSelectedCard();
                String action = cpu.acted() ? playedCard(cpu, card, before)
                        : cpu.getName() + " discarded " + cardName(card) + ".";
                completeTurn(action, game.getBoard().getTrapHits());
            } catch (GameException failure) {
                completeTurn(cpu.getName() + " could not complete an action and discarded a card.", List.of());
            }
        }
    }

    private String playedCard(Player player, Card card, PlayEffects before) {
        return playerName(player) + " played " + cardName(card) + "." + before.describeChanges(game);
    }

    private void completeTurn(String action, List<TrapHit> traps) {
        Player actor = activePlayer();
        if (!game.isTurnSkipped()) {
            Card card = actor.getSelectedCard();
            if (card == null || !actor.getHand().contains(card)) card = actor.getHand().get(0);
            if (match.animateCard(actor, card, () -> finishTurn(action, traps))) return;
        }
        finishTurn(action, traps);
    }

    private void finishTurn(String action, List<TrapHit> traps) {
        game.endPlayerTurn();
        recordCompletedTurn(action, traps);
        Colour winner = game.checkWin();
        if (winner != null) {
            Player player = game.getPlayers().stream().filter(p -> p.getColour() == winner).findFirst().orElseThrow();
            notice(colourName(winner) + " wins", player.getName() + " filled all four safe cells.",
                    "Play again", () -> start(playerName), "Main menu", this::showMenu);
            return;
        }
        schedule();
    }

    private void recordCompletedTurn(String action, List<TrapHit> traps) {
        lastTraps = traps;
        log(action);
        for (TrapHit hit : traps) {
            Player player = game.getPlayers().stream().filter(candidate -> candidate.getColour() == hit.colour())
                    .findFirst().orElseThrow();
            log(playerName(player) + " hit a trap at track cell " + (hit.trackIndex() + 1) + " and went home.");
        }
        clearInput();
        status = nextStatus();
        refresh();
    }

    private String nextStatus() {
        if (game.isTurnSkipped()) return "This turn is skipped. The table will advance.";
        if (activePlayer() instanceof CPU) return activePlayer().getName() + " is choosing a move.";
        return "Choose a card and any marbles it needs.";
    }

    private void log(String text) {
        if (journal.size() >= LOG_LIMIT) journal.removeLast();
        journal.addFirst(text);
    }

    private void clearInput() {
        selected = null;
        marbles.clear();
        split = null;
    }

    private Player activePlayer() {
        return game.getPlayers().stream().filter(player -> player.getColour() == game.getActivePlayerColour())
                .findFirst().orElseThrow();
    }

    private static String playerName(Player player) {
        return player instanceof CPU ? player.getName() : "You";
    }

    private boolean interactive() {
        return game != null && dismiss == null && !match.cardInFlight() && game.checkWin() == null
                && !game.isTurnSkipped() && activePlayer() == game.getPlayers().get(0);
    }

    private void refresh() {
        if (match != null) {
            TurnGuide.Cue cue = TurnGuide.assess(selected, marbles, split);
            match.render(new GameView.State(game, selected, List.copyOf(marbles), split, interactive(),
                    status, List.copyOf(journal), lastTraps, cue.instruction(), cue.button()));
        }
    }

    private void schedule() {
        wait.stop();
        refresh();
        if (game != null && dismiss == null && game.checkWin() == null
                && (game.isTurnSkipped() || activePlayer() instanceof CPU)) {
            wait.play();
        }
    }

    private void notice(String heading, String body, String primaryText, Runnable primary, String secondaryText, Runnable secondary) {
        Label message = new Label(body);
        message.setWrapText(true);
        message.setMinHeight(Region.USE_PREF_SIZE);
        message.getStyleClass().add("notice-body");
        panel(heading, message, 620, primaryText, primary, secondaryText, secondary);
    }

    private void panel(String heading, Node contents, double width,
                       String primaryText, Runnable primary, String secondaryText, Runnable secondary) {
        if (match != null && match.cardInFlight()) return;
        wait.stop();
        if (match != null) match.dismissSplit();
        Label title = new Label(heading);
        title.getStyleClass().add("notice-title");
        Button action = new Button(primaryText);
        action.setId("notice-primary");
        action.getStyleClass().add("primary");
        Runnable accept = () -> {
            removeNotice();
            primary.run();
        };
        action.setOnAction(event -> accept.run());
        HBox buttons = new HBox(10, action);
        buttons.setAlignment(Pos.CENTER_LEFT);
        dismiss = accept;
        if (secondary != null) {
            Button alternative = new Button(secondaryText);
            alternative.setId("notice-secondary");
            Runnable cancel = () -> {
                removeNotice();
                secondary.run();
            };
            alternative.setOnAction(event -> cancel.run());
            buttons.getChildren().add(alternative);
            dismiss = cancel;
        }
        VBox panel = new VBox(16, title, contents, buttons);
        panel.getStyleClass().add("notice-panel");
        panel.setMaxWidth(width);
        panel.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane overlay = new StackPane(panel);
        overlay.setId("match-notice");
        overlay.getStyleClass().add("notice-overlay");
        surface.getChildren().get(0).setDisable(true);
        surface.getChildren().add(overlay);
        playback.reveal(panel, 0.6, 380);
        action.requestFocus();
    }

    private void removeNotice() {
        if (surface.getChildren().size() > 1) surface.getChildren().remove(1);
        Node page = surface.getChildren().get(0);
        page.setDisable(false);
        page.requestFocus();
        dismiss = null;
    }

    private void closeNotice() {
        schedule();
    }

    private void showPage(Node page) {
        surface.getChildren().setAll(page);
        playback.reveal(page, 0.55, 480);
    }

    private static String cardName(Card card) {
        return card == null ? "a card" : card.getName().replace("MarbleBurner", "Marble Burner").replace("MarbleSaver", "Marble Saver");
    }

    private static String colourName(Colour colour) {
        String text = colour.name();
        return text.charAt(0) + text.substring(1).toLowerCase(Locale.ROOT);
    }
}
