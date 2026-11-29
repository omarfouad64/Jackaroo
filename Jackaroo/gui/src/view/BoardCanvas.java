package view;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import engine.Game;
import engine.board.Board.TrapHit;
import engine.board.Cell;
import engine.board.CellType;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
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
    private static final double PIT_CARD_WIDTH = 54;
    private static final double PIT_CARD_HEIGHT = 59;
    private static final double PIT_CARD_TOP = CENTER - 26;
    private static final Color MUTED_GOLD = Color.web("#8c794e");
    private static final Color HATCH = Color.web("#244549");
    private static final Color TRAP_INK = Color.web("#f5a278");
    private static final Point2D[] HOME = {
        new Point2D(70, 76), new Point2D(530, 76),
        new Point2D(530, 524), new Point2D(70, 524)
    };
    private static final String POSITION_HINT = "Hover a cell to see its position.";

    enum KeyIcon {
        TRACK, BASE, ENTRY, SAFE, HOME, TRAP;

        Canvas preview(Colour playerColour) {
            Canvas icon = new Canvas(38, 34);
            icon.setMouseTransparent(true);
            GraphicsContext g = icon.getGraphicsContext2D();
            Point2D center = new Point2D(icon.getWidth() / 2, icon.getHeight() / 2);
            Color colour = TableTheme.marble(playerColour);
            switch (this) {
                case TRACK -> trackMarker(g, center, CellType.NORMAL, colour);
                case BASE -> trackMarker(g, center, CellType.BASE, colour);
                case ENTRY -> trackMarker(g, center, CellType.ENTRY, colour);
                case SAFE -> safeMarker(g, center, colour);
                case HOME -> {
                    g.translate(center.getX(), center.getY());
                    g.scale(.38, .38);
                    homeTray(g, Point2D.ZERO, colour, false);
                    for (int i = 0; i < 4; i++) {
                        drawMarble(g, homeSlot(Point2D.ZERO, i), colour, 6.5);
                    }
                }
                case TRAP -> halo(g, center, 0, colour);
            }
            return icon;
        }
    }

    private record Target(Point2D center, String description, Marble marble) {}
    private record Location(Point2D point, int trackIndex) {}
    private record Travel(Location from, Location to) {
        Point2D at(double progress) {
            if (from.trackIndex() >= 0 && to.trackIndex() >= 0) {
                int steps = Math.floorMod(to.trackIndex() - from.trackIndex() + 50, 100) - 50;
                if (Math.abs(steps) <= 13) {
                    return trackPoint(from.trackIndex() + steps * progress, TRACK_RADIUS);
                }
            }
            return from.point().add(to.point().subtract(from.point()).multiply(progress));
        }
    }

    private final Canvas canvas = new Canvas();
    private final Tooltip tooltip = new Tooltip();
    private final List<Target> targets = new ArrayList<>();
    private final Consumer<Marble> select;
    private final Playback playback;
    private final DoubleProperty progress = new SimpleDoubleProperty(1);
    private Map<Marble, Location> positions = Map.of();
    private Map<Marble, Travel> moving = Map.of();
    private Timeline motion;
    private double offsetX;
    private double offsetY;
    private double scale = 1;
    private Game game;
    private List<Marble> selected = List.of();
    private List<TrapHit> hits = List.of();
    private boolean interactive;
    private boolean holdingBoard;
    private Colour pendingLanding;
    private Colour landing;
    private Marble hovered;
    private DeckTheme deckTheme;

    BoardCanvas(Consumer<Marble> select, Consumer<String> readout, Playback playback, DeckTheme deckTheme) {
        this.select = select;
        this.playback = playback;
        this.deckTheme = deckTheme;
        progress.addListener((property, previous, value) -> paint());
        getChildren().add(canvas);
        setMinSize(0, 0);
        canvas.setId("board-surface");
        tooltip.setShowDelay(Duration.millis(200));
        Tooltip.install(canvas, tooltip);
        canvas.setOnMouseMoved(event -> {
            Target target = targetAt(event.getX(), event.getY());
            updateHover(target);
            readout.accept(target == null ? POSITION_HINT : target.description());
            if (target == null) tooltip.hide();
            tooltip.setText(target == null ? "" : target.description());
        });
        canvas.setOnMouseExited(event -> {
            updateHover(null);
            tooltip.hide();
            readout.accept(POSITION_HINT);
        });
        canvas.setOnMouseClicked(event -> {
            Target target = targetAt(event.getX(), event.getY());
            if (interactive && target != null && target.marble() != null && !inMotion(target.marble())) {
                this.select.accept(target.marble());
            }
        });
    }

    void setDeckTheme(DeckTheme theme) {
        deckTheme = theme;
        paint();
    }

    void render(Game game, List<Marble> selection, List<TrapHit> trapHits, boolean canSelect) {
        boolean newTrap = !trapHits.isEmpty() && !hits.equals(trapHits);
        this.game = game;
        selected = selection;
        hits = trapHits;
        interactive = canSelect;
        if (!interactive) {
            hovered = null;
            canvas.setCursor(Cursor.DEFAULT);
        }
        Map<Marble, Location> next = readPositions();
        Map<Marble, Travel> travel = new IdentityHashMap<>();
        next.forEach((marble, end) -> {
            Location start = positions.get(marble);
            if (start != null && !start.equals(end)) travel.put(marble, new Travel(start, end));
        });
        positions = next;
        if (!travel.isEmpty() || newTrap || pendingLanding != null) {
            if (motion != null) {
                motion.stop();
                motion.rateProperty().unbind();
            }
            moving = travel;
            landing = pendingLanding;
            pendingLanding = null;
            progress.set(0);
            motion = new Timeline(new KeyFrame(Duration.millis(950),
                    new KeyValue(progress, 1, Interpolator.EASE_BOTH)));
            playback.bind(motion);
            motion.setOnFinished(event -> {
                moving = Map.of();
                landing = null;
            });
            motion.play();
        }
        paint();
    }

    Bounds firePitInScene() {
        if (canvas.getWidth() <= 0 || canvas.getHeight() <= 0) return null;
        return canvas.localToScene(new BoundingBox(offsetX + (CENTER - PIT_CARD_WIDTH / 2) * scale,
                offsetY + PIT_CARD_TOP * scale, PIT_CARD_WIDTH * scale, PIT_CARD_HEIGHT * scale));
    }

    void holdDuringFlight() {
        tooltip.hide();
        canvas.setMouseTransparent(true);
        holdingBoard = true;
        updateHover(null);
    }

    void releaseAfterFlight(Colour colour) {
        holdingBoard = false;
        canvas.setMouseTransparent(false);
        pendingLanding = colour;
        requestLayout();
    }

    private Map<Marble, Location> readPositions() {
        Map<Marble, Location> result = new IdentityHashMap<>();
        for (int i = 0; i < game.getBoard().getTrack().size(); i++) {
            Marble marble = game.getBoard().getTrack().get(i).getMarble();
            if (marble != null) result.put(marble, new Location(trackPoint(i, TRACK_RADIUS), i));
        }
        for (int seat = 0; seat < 4; seat++) {
            var marbles = game.getPlayers().get(seat).getMarbles();
            for (int i = 0; i < marbles.size(); i++) {
                result.put(marbles.get(i), new Location(homePoint(seat, i), -1));
            }
            var zone = game.getBoard().getSafeZones().get(seat);
            for (int i = 0; i < zone.getCells().size(); i++) {
                Marble marble = zone.getCells().get(i).getMarble();
                if (marble != null) result.put(marble, new Location(safePoint(seat, i), -1));
            }
        }
        return result;
    }

    private boolean inMotion(Marble marble) {
        return progress.get() < 1 && moving.containsKey(marble);
    }

    private void updateHover(Target target) {
        Marble candidate = interactive && target != null ? target.marble() : null;
        if (candidate != null && inMotion(candidate)) candidate = null;
        if (hovered != candidate) {
            hovered = candidate;
            canvas.setCursor(hovered == null ? Cursor.DEFAULT : Cursor.HAND);
            paint();
        }
    }

    @Override
    protected void layoutChildren() {
        if (holdingBoard) return;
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
        if (holdingBoard || game == null || canvas.getWidth() <= 0 || canvas.getHeight() <= 0) return;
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
        if (progress.get() < 1) {
            moving.forEach((marble, travel) -> drawMarble(g, travel.at(progress.get()),
                    TableTheme.marble(marble.getColour()), 7.7));
        }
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
        Player player = game.getPlayers().get(seat);
        boolean active = colour == game.getActivePlayerColour();
        homeTray(g, center, paint, active);
        int count = player.getMarbles().size();
        for (int i = 0; i < 4; i++) {
            Point2D slot = homePoint(seat, i);
            if (i < count) drawPiece(g, slot, player.getMarbles().get(i), 6.5);
            else ring(g, slot, 6.5, paint, 0.85);
        }
    }

    private static void homeTray(GraphicsContext g, Point2D center, Color colour, boolean active) {
        double x = center.getX() - 47;
        double y = center.getY() - 32;
        g.setFill(TableTheme.GROOVE);
        g.fillRoundRect(x, y, 94, 64, 15, 15);
        g.setStroke(colour);
        g.setLineWidth(active ? 2.5 : 1);
        g.strokeRoundRect(x, y, 94, 64, 15, 15);
        text(g, active ? "CURRENT HOME" : "HOME", center.getX(), center.getY() - 10, 10, colour, false);
    }

    private void drawSafe(GraphicsContext g, int seat, Colour colour) {
        int entry = Math.floorMod(seat * 25 - 2, 100);
        Point2D start = trackPoint(entry, TRACK_RADIUS - 12);
        Point2D end = trackPoint(entry, 119);
        Color paint = TableTheme.marble(colour);
        g.setStroke(TableTheme.GROOVE);
        g.setLineWidth(22);
        g.strokeLine(start.getX(), start.getY(), end.getX(), end.getY());
        g.setStroke(paint);
        g.setLineWidth(1.4);
        g.strokeLine(start.getX(), start.getY(), end.getX(), end.getY());
        for (int i = 0; i < 4; i++) {
            Point2D point = safePoint(seat, i);
            Cell cell = game.getBoard().getSafeZones().get(seat).getCells().get(i);
            Marble marble = cell.getMarble();
            safeMarker(g, point, paint);
            drawPiece(g, point, marble, 6.5);
            addTarget(point, TableTheme.colourName(colour) + " safe cell " + (i + 1), marble);
        }
    }

    private static void safeMarker(GraphicsContext g, Point2D point, Color colour) {
        disk(g, point, 8, TableTheme.GROOVE);
        ring(g, point, 8, colour, 1.25);
    }

    private void drawTrackCell(GraphicsContext g, int index) {
        Point2D point = trackPoint(index, TRACK_RADIUS);
        Cell cell = game.getBoard().getTrack().get(index);
        Marble marble = cell.getMarble();
        boolean base = cell.getCellType() == CellType.BASE;
        boolean entry = cell.getCellType() == CellType.ENTRY;
        Colour colour = base ? colourAt(index / 25) : colourAt((index / 25 + 1) % 4);
        trackMarker(g, point, cell.getCellType(), base || entry ? TableTheme.marble(colour) : MUTED_GOLD);
        if (hits.stream().anyMatch(hit -> hit.trackIndex() == index)) {
            halo(g, point, progress.get(), TRAP_INK);
        }
        drawPiece(g, point, marble, base ? 7.5 : 6.4);
        if (marble != null || base) {
            drawPosition(g, index, TableTheme.marble(marble == null ? colour : marble.getColour()));
        }
        String zone = "Track " + (index + 1);
        if (base || entry) {
            zone += " · " + TableTheme.colourName(colour) + (base ? " base" : " safe entry");
        }
        addTarget(point, zone, marble);
    }

    private static void trackMarker(GraphicsContext g, Point2D point, CellType type, Color colour) {
        switch (type) {
            case BASE -> {
                disk(g, point, 11, TableTheme.GROOVE);
                ring(g, point, 10, colour, 2.5);
            }
            case ENTRY -> diamond(g, point, 6.5, colour);
            default -> ring(g, point, 4.3, colour, 1.05);
        }
    }

    private static void drawPosition(GraphicsContext g, int index, Color ink) {
        // Stagger adjacent tags so the numbers stay readable when marbles cluster.
        Point2D point = trackPoint(index, TRACK_RADIUS + (index % 2 == 0 ? 21 : 33));
        g.setFill(TableTheme.GROOVE);
        g.fillRoundRect(point.getX() - 11, point.getY() - 7, 22, 14, 6, 6);
        text(g, Integer.toString(index + 1), point.getX(), point.getY() + 3.5, 10, ink, false);
    }

    private void drawCentre(GraphicsContext g) {
        g.setStroke(MUTED_GOLD);
        g.setLineWidth(1.2);
        g.strokePolygon(new double[]{CENTER, CENTER + 93, CENTER, CENTER - 93},
                new double[]{CENTER - 93, CENTER, CENTER + 93, CENTER}, 4);
        g.strokePolygon(new double[]{CENTER, CENTER + 81, CENTER, CENTER - 81},
                new double[]{CENTER - 81, CENTER, CENTER + 81, CENTER}, 4);
        if (landing != null && progress.get() < 1) {
            double radius = 68 + 30 * progress.get();
            g.setStroke(TableTheme.marble(landing).deriveColor(0, 1, 1, .85 * (1 - progress.get())));
            g.setLineWidth(2.2);
            g.strokePolygon(new double[]{CENTER, CENTER + radius, CENTER, CENTER - radius},
                    new double[]{CENTER - radius, CENTER, CENTER + radius, CENTER}, 4);
        }
        Card top = game.getFirePit().isEmpty() ? null : game.getFirePit().get(game.getFirePit().size() - 1);
        text(g, "FIRE PIT", CENTER, CENTER - 38, 10, TableTheme.GOLD, false);
        if (top == null) {
            text(g, "Empty", CENTER, CENTER + 10, 21, TableTheme.IVORY, true);
        } else {
            CardFace.paintFront(g, CENTER - PIT_CARD_WIDTH / 2, PIT_CARD_TOP, PIT_CARD_WIDTH, PIT_CARD_HEIGHT, top, deckTheme);
            text(g, CardFace.title(top), CENTER, CENTER + 50, 12, TableTheme.IVORY, false);
        }
    }

    private Colour colourAt(int seat) {
        return game.getPlayers().get(seat).getColour();
    }

    private void addTarget(Point2D point, String zone, Marble marble) {
        String description = marble == null ? zone : zone + " · " + TableTheme.colourName(marble.getColour()) + " marble";
        targets.add(new Target(point, description, marble));
    }

    private void drawPiece(GraphicsContext g, Point2D point, Marble marble, double radius) {
        if (marble == null || inMotion(marble)) return;
        Color colour = TableTheme.marble(marble.getColour());
        drawMarble(g, point, colour, radius);
        int order = selected.indexOf(marble);
        if (order >= 0) {
            ring(g, point, radius + 3, colour, 2.2);
            text(g, Integer.toString(order + 1), point.getX(), point.getY() + 3.5, 10, TableTheme.GROOVE, false);
        } else if (marble == hovered) {
            ring(g, point, radius + 3, colour, 1.3);
        }
    }

    private static Point2D trackPoint(double index, double radius) {
        double radians = Math.PI * 2 * index / 100 - Math.PI / 2;
        return new Point2D(CENTER + radius * Math.cos(radians), CENTER + radius * Math.sin(radians));
    }

    private static Point2D homePoint(int seat, int slot) {
        return homeSlot(HOME[seat], slot);
    }

    private static Point2D homeSlot(Point2D center, int slot) {
        return center.add((slot - 1.5) * 18, 12);
    }

    private static Point2D safePoint(int seat, int slot) {
        return trackPoint(Math.floorMod(seat * 25 - 2, 100), 194 - slot * 23);
    }

    private static void halo(GraphicsContext g, Point2D point, double progress, Color colour) {
        ring(g, point, 11, colour, 2);
        ring(g, point, 15 + 16 * progress, colour.deriveColor(0, 1, 1, Math.max(.20, 1 - progress)), 1.3);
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
