package view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import model.Colour;
import model.card.Card;
import model.card.standard.Standard;

final class CardFace {
    private CardFace() {}

    static String rank(Card card) {
        if (card instanceof Standard standard) {
            return switch (standard.getRank()) {
                case 1 -> "A";
                case 11 -> "J";
                case 12 -> "Q";
                case 13 -> "K";
                default -> Integer.toString(standard.getRank());
            };
        }
        return card.getName().contains("Burner") ? "✦" : "✧";
    }

    static String suit(Card card) {
        if (card instanceof Standard standard) {
            return switch (standard.getSuit()) {
                case SPADE -> "♠";
                case HEART -> "♥";
                case CLUB -> "♣";
                case DIAMOND -> "♦";
            };
        }
        return "WILD";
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

    static void paintFront(GraphicsContext g, double x, double y, double width, double height, Card card) {
        g.save();
        g.translate(x, y);
        g.scale(width / 94, height / 104);
        frame(g, TableTheme.IVORY, TableTheme.GOLD);
        String suit = suit(card);
        g.setFill(suit.equals("♥") || suit.equals("♦") ? Color.web("#973f35") : TableTheme.GROOVE);
        g.setTextAlign(TextAlignment.CENTER);
        g.setFont(Font.font("Georgia", 38));
        g.fillText(rank(card), 47, 55, 80);
        g.setFont(Font.font(18));
        g.fillText(suit, 47, 82, 78);
        g.restore();
    }

    static void paintBack(GraphicsContext g, double width, double height, Colour colour) {
        Color ink = TableTheme.marble(colour);
        g.save();
        g.scale(width / 94, height / 104);
        frame(g, TableTheme.GROOVE, ink);
        g.setLineWidth(3);
        g.strokeRoundRect(12, 12, 70, 80, 9, 9);
        g.strokePolygon(new double[]{47, 71, 47, 23}, new double[]{29, 52, 75, 52}, 4);
        g.fillOval(41, 46, 12, 12);
        g.restore();
    }

    private static void frame(GraphicsContext g, Color fill, Color trim) {
        g.setFill(fill);
        g.fillRoundRect(1, 1, 92, 102, 10, 10);
        g.setStroke(trim);
        g.setLineWidth(5);
        g.strokeRoundRect(3, 3, 88, 98, 10, 10);
        g.setFill(trim);
    }
}
