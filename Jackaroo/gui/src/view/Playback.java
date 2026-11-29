package view;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.util.Duration;

/** One rate for CPU thinking time and JavaFX animations in the current session. */
public final class Playback {
    private final IntegerProperty rate = new SimpleIntegerProperty(1);

    public int speed() {
        return rate.get();
    }

    public void setSpeed(int speed) {
        if (speed != 1 && speed != 2 && speed != 4) {
            throw new IllegalArgumentException("Game speed must be 1, 2, or 4.");
        }
        rate.set(speed);
    }

    public void bind(Animation animation) {
        animation.rateProperty().bind(rate);
    }

    public void reveal(Node node, double startOpacity, int milliseconds) {
        var fade = new FadeTransition(Duration.millis(milliseconds), node);
        fade.setFromValue(startOpacity);
        fade.setToValue(1);
        fade.setInterpolator(Interpolator.EASE_OUT);
        bind(fade);
        fade.play();
    }

    public <T> void animateDropdown(ComboBox<T> options) {
        options.setSkin(new ComboBoxListViewSkin<>(options) {
            private final Node list = getPopupContent();
            private final Timeline opening = new Timeline(new KeyFrame(Duration.millis(360),
                    new KeyValue(list.opacityProperty(), 1, Interpolator.EASE_OUT),
                    new KeyValue(list.translateYProperty(), 0, Interpolator.EASE_OUT)));

            {
                bind(opening);
            }

            @Override
            public void show() {
                opening.stop();
                list.setOpacity(0.55);
                list.setTranslateY(-5);
                super.show();
                opening.play();
            }

            @Override
            public void hide() {
                super.hide();
                opening.stop();
                list.setOpacity(1);
                list.setTranslateY(0);
            }
        });
    }
}
