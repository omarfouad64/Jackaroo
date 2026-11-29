package view;

import javafx.animation.Animation;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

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
}
