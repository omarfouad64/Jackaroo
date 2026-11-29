package view;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import model.Colour;
import model.card.Card;

final class CardFlight extends Canvas {
    private static final double WIDTH = 94;
    private static final double HEIGHT = 104;
    private final Timeline motion;

    CardFlight(Card card, Colour colour, boolean faceDown, Bounds start, Bounds end,
               double startAngle, DeckTheme deckTheme, Playback playback, Runnable landed) {
        super(WIDTH, HEIGHT);
        setId("card-flight");
        setManaged(false);
        setMouseTransparent(true);
        setEffect(new DropShadow(15, Color.web("#061515bf")));
        Point2D from = new Point2D(start.getCenterX(), start.getCenterY());
        Point2D to = new Point2D(end.getCenterX(), end.getCenterY());
        Point2D control = from.midpoint(to).add(faceDown ? 22 : -40, faceDown ? -86 : -32);
        DoubleProperty progress = new SimpleDoubleProperty();
        progress.addListener((property, previous, value) -> {
            double t = value.doubleValue();
            position(from, control, to, start, end, startAngle, faceDown, t);
            if (faceDown && previous.doubleValue() < .51 && t >= .51) {
                getGraphicsContext2D().clearRect(0, 0, WIDTH, HEIGHT);
                CardFace.paintFront(getGraphicsContext2D(), 0, 0, WIDTH, HEIGHT, card, deckTheme);
            }
        });
        if (faceDown) {
            CardFace.paintBack(getGraphicsContext2D(), WIDTH, HEIGHT, colour, deckTheme);
        } else {
            CardFace.paintFront(getGraphicsContext2D(), 0, 0, WIDTH, HEIGHT, card, deckTheme);
        }
        position(from, control, to, start, end, startAngle, faceDown, 0);
        motion = new Timeline(new KeyFrame(Duration.millis(840),
                new KeyValue(progress, 1, Interpolator.SPLINE(.30, .08, .25, 1))));
        playback.bind(motion);
        motion.setOnFinished(event -> landed.run());
    }

    void play() {
        motion.play();
    }

    void stop() {
        motion.stop();
        motion.rateProperty().unbind();
    }

    private void position(Point2D from, Point2D control, Point2D to, Bounds start, Bounds end,
                          double startAngle, boolean faceDown, double t) {
        double remaining = 1 - t;
        Point2D point = from.multiply(remaining * remaining).add(control.multiply(2 * remaining * t))
                .add(to.multiply(t * t));
        double flipProgress = Math.max(0, Math.min(1, (t - .30) / .42));
        double flip = faceDown ? Math.max(.045, Math.abs(Math.cos(Math.PI * flipProgress))) : 1;
        double lift = Math.sin(t * Math.PI);
        double swell = faceDown ? 16 * lift : 0;
        setTranslateX(point.getX() - WIDTH / 2);
        setTranslateY(point.getY() - HEIGHT / 2);
        setScaleX((start.getWidth() * remaining + end.getWidth() * t + swell) / WIDTH * flip);
        setScaleY((start.getHeight() * remaining + end.getHeight() * t + swell) / HEIGHT);
        setRotate(startAngle * remaining + (faceDown ? -14 : 10) * lift);
    }
}
