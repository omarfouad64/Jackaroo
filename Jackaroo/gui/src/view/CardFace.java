package view;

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
}
