package view;

import java.util.function.IntConsumer;

import javafx.animation.PauseTransition;
import javafx.beans.value.ChangeListener;
import javafx.css.PseudoClass;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.util.Duration;

final class SplitChooser extends Region {
    private static final PseudoClass CHOSEN = PseudoClass.getPseudoClass("chosen");
    private static final PseudoClass OPEN = PseudoClass.getPseudoClass("open");

    private final Button trigger = new Button();
    private final HBox options = new HBox(4);
    private final PauseTransition leaveDelay = new PauseTransition(Duration.millis(160));
    private final EventHandler<MouseEvent> outsidePress = this::closeOnOutsidePress;
    private final ChangeListener<Node> focusChanged = (property, previous, current) -> {
        if (isWithin(this, previous) && !isWithin(this, current)) dismiss();
    };
    private final Playback playback;
    private boolean pinned;

    SplitChooser(Playback playback, IntConsumer changeSplit) {
        this.playback = playback;
        setPickOnBounds(false);
        trigger.setId("split-distance");
        trigger.getStyleClass().add("split-trigger");
        trigger.setAccessibleHelp("Open the choices for the first marble's steps.");
        trigger.setOnMouseEntered(event -> open());
        trigger.setOnMouseExited(event -> scheduleClose());
        trigger.setOnAction(event -> {
            if (pinned) {
                dismiss();
            } else {
                pinned = true;
                open();
                if (!trigger.isHover() && options.isVisible()) {
                    firstChoice().requestFocus();
                }
            }
        });
        supportEnter(trigger);

        options.setAlignment(Pos.CENTER);
        options.getStyleClass().add("split-popover");
        options.setManaged(false);
        options.setVisible(false);
        options.setOnMouseEntered(event -> leaveDelay.stop());
        options.setOnMouseExited(event -> scheduleClose());
        for (int distance = 1; distance <= 6; distance++) {
            int steps = distance;
            Button choice = new Button(Integer.toString(steps));
            choice.setId("split-step-" + steps);
            choice.getStyleClass().add("split-option");
            choice.setAccessibleText(steps + " steps for marble 1, " + (7 - steps) + " for marble 2");
            choice.setOnAction(event -> {
                dismiss();
                trigger.requestFocus();
                changeSplit.accept(steps);
            });
            supportEnter(choice);
            options.getChildren().add(choice);
        }
        leaveDelay.setOnFinished(event -> {
            if (!pinned && !trigger.isHover() && !options.isHover()
                    && !isWithin(options, getScene().getFocusOwner())) dismiss();
        });
        sceneProperty().addListener((property, oldScene, scene) -> {
            if (oldScene != null) {
                oldScene.removeEventFilter(MouseEvent.MOUSE_PRESSED, outsidePress);
                oldScene.focusOwnerProperty().removeListener(focusChanged);
            }
            dismiss();
        });
        getChildren().addAll(trigger, options);
        render(null, false);
    }

    void render(Integer distance, boolean available) {
        if (!available) dismiss();
        setManaged(available);
        setVisible(available);
        trigger.setText(distance == null ? "Seven split  ⌃" : "Seven split  ·  " + distance + " + " + (7 - distance));
        trigger.setAccessibleText(distance == null ? "Seven split, choose steps"
                : "Seven split, " + distance + " steps for marble 1, " + (7 - distance) + " for marble 2");
        for (int i = 0; i < options.getChildren().size(); i++) {
            options.getChildren().get(i).pseudoClassStateChanged(CHOSEN, distance != null && distance == i + 1);
        }
    }

    boolean dismiss() {
        leaveDelay.stop();
        pinned = false;
        if (!options.isVisible()) return false;
        if (getScene() != null) {
            getScene().focusOwnerProperty().removeListener(focusChanged);
            if (isWithin(options, getScene().getFocusOwner()) && isVisible()) trigger.requestFocus();
            getScene().removeEventFilter(MouseEvent.MOUSE_PRESSED, outsidePress);
        }
        options.setVisible(false);
        trigger.pseudoClassStateChanged(OPEN, false);
        return true;
    }

    @Override
    protected double computePrefWidth(double height) {
        return trigger.prefWidth(height);
    }

    @Override
    protected double computePrefHeight(double width) {
        return trigger.prefHeight(width);
    }

    @Override
    protected void layoutChildren() {
        trigger.resizeRelocate(0, 0, getWidth(), getHeight());
        double popupWidth = snapSizeX(options.prefWidth(-1));
        double popupHeight = snapSizeY(options.prefHeight(popupWidth));
        options.resizeRelocate(snapPositionX(getWidth() + 5), snapPositionY((getHeight() - popupHeight) / 2),
                popupWidth, popupHeight);
    }

    private void open() {
        leaveDelay.stop();
        if (!isVisible() || isDisabled() || options.isVisible() || getScene() == null) return;
        options.setVisible(true);
        trigger.pseudoClassStateChanged(OPEN, true);
        getScene().addEventFilter(MouseEvent.MOUSE_PRESSED, outsidePress);
        getScene().focusOwnerProperty().addListener(focusChanged);
        playback.reveal(options, 0.55, 220);
    }

    private void scheduleClose() {
        if (!pinned) leaveDelay.playFromStart();
    }

    private void closeOnOutsidePress(MouseEvent event) {
        if (!(event.getTarget() instanceof Node target) || !isWithin(this, target)) dismiss();
    }

    private Button firstChoice() {
        return (Button) options.getChildren().get(0);
    }

    private static boolean isWithin(Node parent, Node child) {
        for (Node ancestor = child; ancestor != null; ancestor = ancestor.getParent()) {
            if (ancestor == parent) return true;
        }
        return false;
    }

    private static void supportEnter(Button button) {
        button.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                button.fire();
                event.consume();
            }
        });
    }
}
