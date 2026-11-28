package view;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import engine.Game;
import engine.board.Board.TrapHit;
import engine.board.Cell;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import model.Colour;
import model.card.Card;
import model.player.Marble;
import model.player.Player;

final class BoardCanvas extends Region {
    private static final double SIZE = 600;
    private static final double CENTER = SIZE / 2;
    private static final double TRACK_RADIUS = 222;
    private static final Color MUTED_GOLD = Color.web("#8c794e");
    private static final Color HATCH = Color.web("#244549");
    private static final Point2D[] HOME = {
        new Point2D(70, 76), new Point2D(530, 76),
        new Point2D(530, 524), new Point2D(70, 524)
    };
    private static final Colour[] PREVIEW_COLOURS = { Colour.RED, Colour.BLUE, Colour.YELLOW, Colour.GREEN };

    private record Target(Point2D center, String description, Marble marble) {}

    private final Canvas canvas = new Canvas();
    private final Tooltip tooltip = new Tooltip();
    private final List<Target> targets = new ArrayList<>();
    private final Consumer<Marble> select;
    private double offsetX;
    private double offsetY;
    private double scale = 1;
    private Game game;
    private List<Marble> selected = List.of();
    private List<TrapHit> hits = List.of();
    private boolean interactive;

    BoardCanvas(Consumer<Marble> select) {
        this.select = select;
        getChildren().add(canvas);
        setMinSize(0, 0);
        canvas.setId("board-surface");
        if (select != null) {
            tooltip.setShowDelay(Duration.millis(200));
            Tooltip.install(canvas, tooltip);
            canvas.setOnMouseMoved(event -> {
                Target target = targetAt(event.getX(), event.getY());
                if (target == null) {
                    tooltip.hide();
                    tooltip.setText("");
                } else {
                    tooltip.setText(target.description());
                }
            });
            canvas.setOnMouseClicked(event -> {
                Target target = targetAt(event.getX(), event.getY());
                if (interactive && target != null && target.marble() != null) {
                    this.select.accept(target.marble());
                }
            });
        } else {
            canvas.setMouseTransparent(true);
        }
    }

    void render(Game game, List<Marble> selection, List<TrapHit> trapHits, boolean canSelect) {
        this.game = game;
        selected = selection;
        hits = trapHits;
        interactive = canSelect;
        paint();
    }

    @Override
    protected void layoutChildren() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
        paint();
    }

    private Target targetAt(double x, double y) {
        Point2D logical = new Point2D((x - offsetX) / scale, (y - offsetY) / scale);
        return targets.stream()
                .filter(target -> target.center().distance(logical) <= 9)
                .min(java.util.Comparator.comparingDouble(target -> target.center().distance(logical)))
                .orElse(null);
    }

    private void paint() {
        if (canvas.getWidth() <= 0 || canvas.getHeight() <= 0) return;
        double side = Math.min(canvas.getWidth(), canvas.getHeight());
        scale = side / SIZE;
        offsetX = (canvas.getWidth() - side) / 2;
        offsetY = (canvas.getHeight() - side) / 2;
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.save();
        g.translate(offsetX, offsetY);
        g.scale(scale, scale);
        targets.clear();

        drawInlay(g);
        for (int seat = 0; seat < 4; seat++) {
            Colour colour = colourAt(seat);
            drawHome(g, seat, colour);
            drawSafe(g, seat, colour);
        }
        for (int i = 0; i < 100; i++) {
            drawTrackCell(g, i);
        }
        drawCentre(g);
        g.restore();
    }

    private void drawInlay(GraphicsContext g) {
        g.setFill(new RadialGradient(0, 0, CENTER, CENTER, 310, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#1d4646")), new Stop(1, Color.web("#102e31"))));
        g.fillRoundRect(4, 4, 592, 592, 42, 42);
        g.setStroke(HATCH);
        g.setLineWidth(1);
        for (int offset = -180; offset <= 180; offset += 12) {
            g.strokeLine(110, 300 + offset, 300 + offset, 490);
            g.strokeLine(300 + offset, 110, 490, 300 + offset);
        }
        g.setStroke(MUTED_GOLD);
        g.strokeRoundRect(11, 11, 578, 578, 37, 37);
        g.setStroke(Color.web("#634f37"));
        g.strokeRoundRect(17, 17, 566, 566, 29, 29);
        g.setFill(TableTheme.GROOVE);
        g.fillOval(61, 61, 478, 478);
        g.setStroke(MUTED_GOLD);
        g.strokeOval(63, 63, 474, 474);
        g.setFill(TableTheme.SURFACE);
        g.fillOval(90, 90, 420, 420);
        g.setStroke(Color.web("#5c624a"));
        g.strokeOval(90, 90, 420, 420);
        g.setStroke(Color.web("#6f674b"));
        g.setLineDashes(1, 5);
        g.strokeOval(124, 124, 352, 352);
        g.setLineDashes();
    }

    private void drawHome(GraphicsContext g, int seat, Colour colour) {
        Point2D center = HOME[seat];
        Color paint = TableTheme.marble(colour);
        Player player = game == null ? null : game.getPlayers().get(seat);
        boolean active = player != null && colour == game.getActivePlayerColour();
        g.setFill(TableTheme.GROOVE);
        g.fillRoundRect(center.getX() - 47, center.getY() - 32, 94, 64, 15, 15);
        g.setStroke(active ? paint : MUTED_GOLD);
        g.strokeRoundRect(center.getX() - 47, center.getY() - 32, 94, 64, 15, 15);
        text(g, "HOME", center.getX(), center.getY() - 10, 10, paint, false);
        int count = player == null ? 4 : player.getMarbles().size();
        for (int i = 0; i < 4; i++) {
            Point2D slot = center.add((i - 1.5) * 18, 12);
            if (i < count) drawMarble(g, slot, paint, 6.5);
            else ring(g, slot, 6.5, paint.deriveColor(0, 1, 1, 0.38), 1.2);
        }
    }

    private void drawSafe(GraphicsContext g, int seat, Colour colour) {
        int entry = Math.floorMod(seat * 25 - 2, 100);
        Point2D start = trackPoint(entry, TRACK_RADIUS - 12);
        Point2D end = trackPoint(entry, 119);
        Color paint = TableTheme.marble(colour);
        g.setStroke(TableTheme.GROOVE);
        g.setLineWidth(22);
        g.strokeLine(start.getX(), start.getY(), end.getX(), end.getY());
        g.setStroke(paint.deriveColor(0, 1, 1, 0.48));
        g.setLineWidth(1.4);
        g.strokeLine(start.getX(), start.getY(), end.getX(), end.getY());
        for (int i = 0; i < 4; i++) {
            Point2D point = trackPoint(entry, 194 - i * 23);
            Cell cell = game == null ? null : game.getBoard().getSafeZones().get(seat).getCells().get(i);
            Marble marble = cell == null ? null : cell.getMarble();
            disk(g, point, 8, TableTheme.GROOVE);
            ring(g, point, 8, paint, 1.25);
            drawPiece(g, point, marble, 6.5);
            addTarget(point, TableTheme.colourName(colour) + " safe cell " + (i + 1), marble);
        }
    }

    private void drawTrackCell(GraphicsContext g, int index) {
        Point2D point = trackPoint(index, TRACK_RADIUS);
        Cell cell = game == null ? null : game.getBoard().getTrack().get(index);
        Marble marble = cell == null ? null : cell.getMarble();
        boolean base = index % 25 == 0;
        boolean entry = index % 25 == 23;
        Colour colour = base ? colourAt(index / 25) : colourAt((index / 25 + 1) % 4);
        Color stroke = (base || entry) ? TableTheme.marble(colour) : MUTED_GOLD;
        if (base) {
            disk(g, point, 11, TableTheme.GROOVE);
            ring(g, point, 10, stroke, 2.5);
        } else if (entry) {
            diamond(g, point, 6.5, stroke);
        } else {
            ring(g, point, 4.3, stroke, 1.05);
        }
        if (hits.stream().anyMatch(hit -> hit.trackIndex() == index)) {
            halo(g, point);
        }
        if (game == null && index % 25 == 6) {
            drawMarble(g, point, TableTheme.marble(colourAt(index / 25)), 7.1);
        } else {
            drawPiece(g, point, marble, base ? 7.5 : 6.4);
        }
        String zone = base ? TableTheme.colourName(colour) + " base"
                : entry ? TableTheme.colourName(colour) + " safe entry" : "Track " + (index + 1);
        addTarget(point, zone, marble);
    }

    private void drawCentre(GraphicsContext g) {
        Point2D center = new Point2D(CENTER, CENTER);
        g.setStroke(MUTED_GOLD);
        g.setLineWidth(1.2);
        g.strokePolygon(new double[]{CENTER, CENTER + 93, CENTER, CENTER - 93},
                new double[]{CENTER - 93, CENTER, CENTER + 93, CENTER}, 4);
        g.strokePolygon(new double[]{CENTER, CENTER + 81, CENTER, CENTER - 81},
                new double[]{CENTER - 81, CENTER, CENTER + 81, CENTER}, 4);
        if (game == null) {
            diamond(g, center, 26, TableTheme.GOLD);
            diamond(g, center, 18, TableTheme.GROOVE);
            diamond(g, center, 9, TableTheme.GOLD);
            return;
        }
        Card top = game.getFirePit().isEmpty() ? null : game.getFirePit().get(game.getFirePit().size() - 1);
        text(g, "FIRE PIT", CENTER, CENTER - 38, 10, TableTheme.GOLD, false);
        if (top == null) {
            text(g, "Empty", CENTER, CENTER + 10, 21, TableTheme.IVORY, true);
        } else {
            g.setFill(TableTheme.IVORY);
            g.fillRoundRect(CENTER - 27, CENTER - 26, 54, 59, 8, 8);
            text(g, CardFace.rank(top), CENTER, CENTER + 3, 23, TableTheme.GROOVE, true);
            text(g, CardFace.suit(top), CENTER, CENTER + 22, 12, TableTheme.GROOVE, false);
            text(g, CardFace.title(top), CENTER, CENTER + 50, 12, TableTheme.IVORY, false);
        }
    }

    private Colour colourAt(int seat) {
        return game == null ? PREVIEW_COLOURS[seat] : game.getPlayers().get(seat).getColour();
    }

    private void addTarget(Point2D point, String zone, Marble marble) {
        if (select != null) {
            String description = marble == null ? zone : zone + " · " + TableTheme.colourName(marble.getColour()) + " marble";
            targets.add(new Target(point, description, marble));
        }
    }

    private void drawPiece(GraphicsContext g, Point2D point, Marble marble, double radius) {
        if (marble == null) return;
        drawMarble(g, point, TableTheme.marble(marble.getColour()), radius);
        int order = selected.indexOf(marble);
        if (order >= 0) {
            ring(g, point, radius + 3, TableTheme.IVORY, 2.2);
            text(g, Integer.toString(order + 1), point.getX(), point.getY() + 3.5, 10, TableTheme.GROOVE, false);
        }
    }

    private static Point2D trackPoint(int index, double radius) {
        double radians = Math.PI * 2 * index / 100 - Math.PI / 2;
        return new Point2D(CENTER + radius * Math.cos(radians), CENTER + radius * Math.sin(radians));
    }

    private static void halo(GraphicsContext g, Point2D point) {
        ring(g, point, 11, Color.web("#f5a278"), 2);
        ring(g, point, 15, Color.web("#f5a27888"), 1);
    }

    private static void drawMarble(GraphicsContext g, Point2D point, Color paint, double radius) {
        disk(g, point.add(1.4, 2), radius + 1, TableTheme.GROOVE);
        disk(g, point, radius, paint);
        disk(g, point.add(-radius * .27, -radius * .34), radius * .28, paint.interpolate(Color.WHITE, .60));
    }

    private static void disk(GraphicsContext g, Point2D point, double radius, Color colour) {
        g.setFill(colour);
        g.fillOval(point.getX() - radius, point.getY() - radius, radius * 2, radius * 2);
    }

    private static void ring(GraphicsContext g, Point2D point, double radius, Color colour, double width) {
        g.setStroke(colour);
        g.setLineWidth(width);
        g.strokeOval(point.getX() - radius, point.getY() - radius, radius * 2, radius * 2);
    }

    private static void diamond(GraphicsContext g, Point2D point, double radius, Color colour) {
        g.setFill(colour);
        double x = point.getX(), y = point.getY();
        g.fillPolygon(new double[]{x, x + radius, x, x - radius}, new double[]{y - radius, y, y + radius, y}, 4);
    }

    private static void text(GraphicsContext g, String text, double x, double y, double size, Color colour, boolean serif) {
        g.setFill(colour);
        g.setTextAlign(TextAlignment.CENTER);
        g.setFont(Font.font(serif ? "Georgia" : "System", FontWeight.BOLD, size));
        g.fillText(text, x, y);
    }
}
