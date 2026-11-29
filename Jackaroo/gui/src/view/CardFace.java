package view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import model.Colour;
import model.card.Card;
import model.card.standard.Standard;
import model.card.standard.Suit;
import model.card.wild.Burner;

final class CardFace {
    private static final double WIDTH = 94;
    private static final double HEIGHT = 104;
    private static final Font INDEX = Font.font("Georgia", FontWeight.BOLD, 24);
    private static final Font NUMBER = Font.font("Georgia", FontWeight.BOLD, 37);
    private static final Font WILD_LABEL = Font.font("Georgia", FontWeight.BOLD, 12);
    private static final Palette BRASS = new Palette(
            "#fff5d9", "#dcc090", "#986e36", "#35241c", "#8a302a", "#b07b38",
            "#62362a", "#263f3d", "#f2cf9f", "#34201a", "#784331");
    private static final Palette NIGHT = new Palette(
            "#253758", "#111831", "#97b6c9", "#f1f3ff", "#ffb0ac", "#86cbd7",
            "#36557e", "#543d74", "#dce6fa", "#11182b", "#283654");

    private record Palette(Color paper, Color shade, Color trim, Color ink, Color red, Color accent,
                           Color coat, Color lining, Color skin, Color back, Color backLight) {
        Palette(String paper, String shade, String trim, String ink, String red, String accent,
                String coat, String lining, String skin, String back, String backLight) {
            this(Color.web(paper), Color.web(shade), Color.web(trim), Color.web(ink), Color.web(red),
                    Color.web(accent), Color.web(coat), Color.web(lining), Color.web(skin),
                    Color.web(back), Color.web(backLight));
        }
    }

    private CardFace() {}

    private static String rank(int rank) {
        return switch (rank) {
            case 1 -> "A";
            case 11 -> "J";
            case 12 -> "Q";
            case 13 -> "K";
            default -> Integer.toString(rank);
        };
    }

    static String title(Card card) {
        return card.getName().replace("MarbleBurner", "Marble Burner").replace("MarbleSaver", "Marble Saver");
    }

    static String detail(Card card) {
        if (card instanceof Standard standard) {
            return title(card) + " of " + TableTheme.titleCase(standard.getSuit().name()) + "s";
        }
        return title(card) + " · Wild";
    }

    static void paintFront(GraphicsContext g, double x, double y, double width, double height, Card card,
                           DeckTheme theme) {
        if (card instanceof Standard standard) {
            paintSample(g, x, y, width, height, standard.getRank(), standard.getSuit(), theme);
            return;
        }

        Palette p = palette(theme);
        boolean burner = card instanceof Burner;
        g.save();
        scale(g, x, y, width, height);
        frame(g, p.paper, p.shade, p.trim);
        plate(g, p, theme, 47, 46, 49, 58);
        paintWild(g, p, burner);
        label(g, burner ? "BURNER" : "SAVER", 47, 94, WILD_LABEL, burner ? p.red : p.ink, 73);
        g.restore();
    }

    static void paintSample(GraphicsContext g, double x, double y, double width, double height, int rank,
                            Suit suit, DeckTheme theme) {
        Palette p = palette(theme);
        Color ink = suit == Suit.HEART || suit == Suit.DIAMOND ? p.red : p.ink;
        g.save();
        scale(g, x, y, width, height);
        frame(g, p.paper, p.shade, p.trim);

        if (rank >= 11) {
            plate(g, p, theme, 53, 51, 58, 70);
            portrait(g, p, theme, rank);
            label(g, rank(rank), 19, 33, INDEX, ink, 23);
            pip(g, suit, 18, 45, 13, ink);
        } else {
            plate(g, p, theme, 47, 51, 58, 70);
            label(g, rank(rank), 47, 55, NUMBER, ink, 52);
            pip(g, suit, 47, 71, rank == 1 ? 22 : 17, ink);
        }

        pip(g, suit, 77, 87, 13, ink);
        mark(g, 16, 88, 4, p.trim);
        mark(g, 78, 16, 4, p.trim);
        g.restore();
    }

    static void paintBack(GraphicsContext g, double width, double height, Colour colour, DeckTheme theme) {
        Palette p = palette(theme);
        Color rim = TableTheme.marble(colour);
        g.save();
        scale(g, 0, 0, width, height);
        frame(g, p.backLight, p.back, rim);
        if (theme == DeckTheme.BRASS_COURT) {
            g.setStroke(p.accent);
            g.setLineWidth(1.7);
            for (int i = 0; i < 3; i++) {
                g.strokeOval(18 + i * 7, 24 + i * 4, 58 - i * 14, 56 - i * 8);
            }
            gem(g, 47, 52, 19, p.skin, p.coat);
            for (int x : new int[]{20, 74}) {
                mark(g, x, 21, 5, p.accent);
                mark(g, x, 83, 5, p.accent);
            }
        } else {
            g.setStroke(p.trim);
            g.setLineWidth(2);
            g.strokeOval(19, 24, 56, 56);
            g.save();
            g.translate(47, 52);
            g.rotate(-37);
            g.strokeOval(-32, -13, 64, 26);
            g.restore();
            mark(g, 47, 52, 18, p.skin);
            mark(g, 24, 74, 6, p.accent);
            mark(g, 70, 30, 6, p.accent);
        }
        g.restore();
    }

    private static Palette palette(DeckTheme theme) {
        return theme == DeckTheme.NIGHT_OBSERVATORY ? NIGHT : BRASS;
    }

    private static void scale(GraphicsContext g, double x, double y, double width, double height) {
        g.translate(x, y);
        g.scale(width / WIDTH, height / HEIGHT);
    }

    private static void frame(GraphicsContext g, Color paper, Color shade, Color trim) {
        g.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, paper), new Stop(1, shade)));
        g.fillRoundRect(1, 1, 92, 102, 11, 11);
        g.setStroke(trim);
        g.setLineWidth(3.6);
        g.strokeRoundRect(3, 3, 88, 98, 10, 10);
        g.setStroke(trim.deriveColor(0, 1, 1, .68));
        g.setLineWidth(.9);
        g.strokeRoundRect(8, 8, 78, 88, 7, 7);
    }

    private static void plate(GraphicsContext g, Palette p, DeckTheme theme,
                              double x, double y, double width, double height) {
        g.save();
        g.translate(x, y);
        g.setFill(p.shade.deriveColor(0, 1, 1, .64));
        g.fillOval(-width / 2, -height / 2, width, height);
        g.setStroke(p.trim.deriveColor(0, 1, 1, .69));
        g.setLineWidth(1.1);
        g.strokeOval(-width / 2, -height / 2, width, height);
        if (theme == DeckTheme.BRASS_COURT) {
            g.strokeOval(5 - width / 2, 5 - height / 2, width - 10, height - 10);
            for (int direction : new int[]{-1, 1}) {
                for (int i = -1; i <= 1; i++) {
                    double side = direction * (width / 2 - 5);
                    g.strokeLine(side - direction * 4, i * 7 - 3, side, i * 7 + 2);
                }
            }
        } else {
            g.strokeLine(0, -height / 2, 0, height / 2);
            g.strokeLine(-width / 2, 0, width / 2, 0);
            mark(g, -width / 3, -height / 4, 4, p.accent);
            mark(g, width / 3, height / 4, 4, p.accent);
        }
        g.restore();
    }

    private static void portrait(GraphicsContext g, Palette p, DeckTheme theme, int rank) {
        g.save();
        g.translate(53, 51);

        if (theme == DeckTheme.BRASS_COURT) {
            brassCostume(g, p, rank);
        } else {
            nightCostume(g, p, rank);
        }
        face(g, p, rank);
        if (theme == DeckTheme.BRASS_COURT) {
            brassHeadpiece(g, p, rank);
        } else {
            nightHeadpiece(g, p, rank);
        }
        g.restore();
    }

    private static void brassCostume(GraphicsContext g, Palette p, int rank) {
        switch (rank) {
            case 11 -> {
                polygon(g, p.lining, -22, 27, -15, 11, -4, 6, 6, 6, 19, 15, 24, 27, 7, 33, -10, 31);
                polygon(g, p.accent, -16, 13, -8, 7, 5, 24, 15, 13, 20, 16, 6, 31);
            }
            case 12 -> {
                polygon(g, p.coat, -26, 23, -21, 15, -12, 13, -7, 7, 8, 7, 13, 13, 23, 15, 26, 22,
                        11, 31, -12, 31);
                polygon(g, p.skin, -19, 15, -11, 7, 1, 16, 11, 7, 21, 15, 1, 24);
            }
            default -> {
                polygon(g, p.coat, -24, 23, -21, 14, -9, 8, 8, 8, 21, 14, 25, 23, 11, 31, -11, 31);
                polygon(g, p.accent, -21, 14, -9, 8, 3, 19, 8, 8, 21, 14, 15, 22, 2, 25, -14, 22);
                polygon(g, p.lining, -16, 23, -10, 25, 8, 29, 2, 33, -8, 31);
            }
        }

        g.setStroke(p.skin.deriveColor(0, 1, 1, .72));
        g.setLineWidth(.85);
        for (int i = 0; i < 4; i++) {
            double offset = i * 3;
            g.strokeLine(-17 + offset, 23, -15 + offset, 29);
            g.strokeLine(18 - offset, 23, 15 - offset, 29);
        }
        gem(g, 2, 23, 4, p.accent, p.coat);
    }

    private static void nightCostume(GraphicsContext g, Palette p, int rank) {
        switch (rank) {
            case 11 -> {
                polygon(g, p.coat, -23, 26, -17, 13, -7, 8, 7, 8, 22, 17, 26, 27, 5, 33, -12, 31);
                polygon(g, p.trim, -12, 10, -6, 7, 12, 26, 9, 31, 5, 32);
            }
            case 12 -> {
                polygon(g, p.lining, -24, 23, -17, 11, -9, 8, 9, 8, 17, 11, 24, 23, 13, 29, 0, 33, -13, 29);
                g.setStroke(p.accent);
                g.setLineWidth(1.7);
                g.strokeOval(-15, 11, 30, 13);
                mark(g, 0, 25, 5, p.skin);
            }
            default -> {
                polygon(g, p.coat, -25, 26, -19, 13, -13, 12, -12, 6, 11, 6, 12, 11, 21, 13, 25, 26,
                        10, 32, -10, 32);
                polygon(g, p.trim, -17, 13, -10, 10, 0, 23, 10, 10, 17, 13, 12, 18, 0, 28, -11, 19);
                gem(g, 0, 21, 5, p.skin, p.lining);
            }
        }

        mark(g, -15, 24, 3, p.trim);
        mark(g, 17, 23, 3, p.trim);
    }

    private static void face(GraphicsContext g, Palette p, int rank) {
        g.save();
        if (rank == 12) {
            g.scale(-1, 1);
        }
        polygon(g, p.skin, -4, 3, 5, 3, 6, 12, -5, 13);
        polygon(g, p.skin, -10, -18, 3, -21, 10, -14, 10, -8, 14, -3, 10, -1, 10, 4, 5, 8,
                -3, 6, -10, 1, -11, -7);
        polygon(g, p.back, -11, -17, -4, -19, -5, -10, -8, -4, -5, 6, -11, 2, -13, -7);
        g.setStroke(p.back);
        g.setLineWidth(1.25);
        g.strokeLine(4, -8, 9, -8);
        if (rank == 13) {
            polygon(g, p.back, -7, -2, -3, 2, 4, 3, 10, 0, 11, 5, 8, 11, 3, 16, -4, 11);
            g.setStroke(p.trim);
            g.strokeLine(-3, 6, 1, 11);
            g.strokeLine(1, 6, 5, 10);
        }
        g.restore();
    }

    private static void brassHeadpiece(GraphicsContext g, Palette p, int rank) {
        switch (rank) {
            case 11 -> {
                polygon(g, p.coat, -15, -14, -9, -23, 3, -23, 11, -17, 15, -14, 7, -11);
                polygon(g, p.accent, -10, -18, -19, -23, -17, -35, -9, -28, -7, -21);
                g.setStroke(p.skin);
                g.setLineWidth(1.05);
                g.strokeLine(-15, -30, -10, -21);
            }
            case 12 -> {
                polygon(g, p.coat, -16, -17, -11, -26, 10, -26, 16, -17, 15, -3, 11, 10, 8, -15,
                        -6, -17, -12, -6);
                polygon(g, p.accent, -14, -19, -16, -28, -7, -23, 0, -34, 7, -23, 16, -28, 13, -19);
                gem(g, 0, -23, 3, p.skin, p.coat);
            }
            default -> {
                polygon(g, p.accent, -13, -15, -16, -29, -9, -24, -5, -32, 0, -26, 6, -32, 10, -24,
                        15, -29, 12, -17);
                polygon(g, p.coat, -14, -19, 13, -21, 12, -17, -13, -15);
                gem(g, 0, -24, 4, p.skin, p.coat);
            }
        }
    }

    private static void nightHeadpiece(GraphicsContext g, Palette p, int rank) {
        switch (rank) {
            case 11 -> {
                polygon(g, p.coat, -12, 3, -19, -6, -17, -20, -7, -28, 6, -28, 15, -19, 18, -9,
                        9, -12, 4, -21, -5, -17, -8, -5);
                g.setStroke(p.trim);
                g.setLineWidth(1.5);
                g.strokeLine(-15, -12, -5, -23);
                mark(g, -11, -19, 4, p.skin);
            }
            case 12 -> {
                g.setFill(p.accent);
                g.fillOval(-16, -32, 29, 23);
                g.setFill(p.shade);
                g.fillOval(-8, -34, 22, 17);
                polygon(g, p.lining, -14, -17, -6, -23, 9, -20, 14, -12, 13, 0, 9, 9, 5, -15, -7, -16);
                mark(g, -12, -20, 4, p.skin);
                mark(g, 14, -25, 4, p.skin);
            }
            default -> {
                g.setStroke(p.trim);
                g.setLineWidth(1.65);
                g.strokeOval(-17, -32, 34, 29);
                polygon(g, p.lining, -14, -15, -12, -23, 12, -23, 13, -15, 0, -18);
                mark(g, 0, -26, 9, p.skin);
            }
        }
    }

    private static void paintWild(GraphicsContext g, Palette p, boolean burner) {
        g.save();
        g.translate(47, 45);
        if (burner) {
            g.setFill(p.red);
            g.beginPath();
            g.moveTo(0, -22);
            g.bezierCurveTo(12, -13, 7, -5, 11, -4);
            g.bezierCurveTo(15, -4, 15, -8, 15, -9);
            g.bezierCurveTo(27, 5, 12, 19, 0, 19);
            g.bezierCurveTo(-17, 19, -25, 3, -12, -8);
            g.bezierCurveTo(-10, 0, -5, -1, 0, -22);
            g.fill();
            orb(g, 0, 8, 8, p.skin, p.coat);
        } else {
            polygon(g, p.lining, 0, -24, 20, -16, 16, 7, 0, 23, -16, 7, -20, -16);
            polygon(g, p.trim, 0, -19, 15, -13, 12, 4, 0, 17, -12, 4, -15, -13);
            polygon(g, p.lining, 0, -15, 11, -11, 9, 3, 0, 13, -9, 3, -11, -11);
            orb(g, 0, -3, 8, p.skin, p.coat);
        }
        g.restore();
    }

    private static void orb(GraphicsContext g, double x, double y, double radius, Color light, Color shadow) {
        g.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, light), new Stop(1, shadow)));
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        mark(g, x - radius / 3, y - radius / 3, radius / 3, light);
    }

    private static void pip(GraphicsContext g, Suit suit, double x, double y, double size, Color ink) {
        g.save();
        g.translate(x, y);
        g.scale(size / 20, size / 20);
        g.setFill(ink);
        switch (suit) {
            case DIAMOND -> polygon(g, ink, 0, -10, 8, 0, 0, 10, -8, 0);
            case HEART, SPADE -> {
                if (suit == Suit.SPADE) {
                    polygon(g, ink, -4, 10, 0, 2, 4, 10);
                    g.rotate(180);
                }
                g.beginPath();
                g.moveTo(0, 9);
                g.bezierCurveTo(-2, 7, -10, 2, -10, -3);
                g.bezierCurveTo(-10, -9, -3, -10, 0, -5);
                g.bezierCurveTo(3, -10, 10, -9, 10, -3);
                g.bezierCurveTo(10, 2, 2, 7, 0, 9);
                g.fill();
            }
            case CLUB -> {
                polygon(g, ink, -4, 10, 0, 0, 4, 10);
                g.fillOval(-5, -10, 10, 10);
                g.fillOval(-10, -3, 11, 10);
                g.fillOval(-1, -3, 11, 10);
            }
        }
        g.restore();
    }

    private static void label(GraphicsContext g, String value, double x, double y, Font font,
                              Color color, double maxWidth) {
        g.setFill(color);
        g.setTextAlign(TextAlignment.CENTER);
        g.setFont(font);
        g.fillText(value, x, y, maxWidth);
    }

    private static void gem(GraphicsContext g, double x, double y, double size, Color light, Color shade) {
        polygon(g, light, x, y - size, x + size, y, x, y + size, x - size, y);
        polygon(g, shade, x, y - size, x + size, y, x, y + size, x + size * .32, y);
    }

    private static void mark(GraphicsContext g, double x, double y, double size, Color color) {
        double waist = size * .24;
        polygon(g, color, x, y - size, x + waist, y - waist, x + size, y, x + waist, y + waist,
                x, y + size, x - waist, y + waist, x - size, y, x - waist, y - waist);
    }

    private static void polygon(GraphicsContext g, Color fill, double... points) {
        g.setFill(fill);
        g.beginPath();
        g.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) {
            g.lineTo(points[i], points[i + 1]);
        }
        g.closePath();
        g.fill();
    }
}
