package view;

import javafx.scene.paint.Color;
import model.Colour;

final class TableTheme {
    static final Color GROOVE = Color.web("#0b2426");
    static final Color SURFACE = Color.web("#133739");
    static final Color GOLD = Color.web("#d2ad73");
    static final Color IVORY = Color.web("#f4e5cb");

    private TableTheme() {}

    static Color marble(Colour colour) {
        return switch (colour) {
            case RED -> Color.web("#ec8b72");
            case GREEN -> Color.web("#a5cc87");
            case BLUE -> Color.web("#82b8d4");
            case YELLOW -> Color.web("#edbf62");
        };
    }

    static String cssColour(Colour colour) {
        Color paint = marble(colour);
        return String.format(java.util.Locale.ROOT, "#%02x%02x%02x",
                Math.round(paint.getRed() * 255), Math.round(paint.getGreen() * 255),
                Math.round(paint.getBlue() * 255));
    }

    static String colourName(Colour colour) {
        return titleCase(colour.name());
    }

    static String titleCase(String name) {
        return name.substring(0, 1) + name.substring(1).toLowerCase(java.util.Locale.ROOT);
    }
}
