package view;

import javafx.scene.paint.Color;
import model.Colour;

final class TableTheme {
    static final Color GROOVE = Color.web("#0b2426");
    static final Color SURFACE = Color.web("#133739");
    static final Color GOLD = Color.web("#d2ad73");
    static final Color IVORY = Color.web("#f4e5cb");
    private static final Color RED = Color.web("#ff5963");
    private static final Color GREEN = Color.web("#5ee56e");
    private static final Color BLUE = Color.web("#49b5ff");
    private static final Color YELLOW = Color.web("#ffda46");

    private TableTheme() {}

    static Color marble(Colour colour) {
        return switch (colour) {
            case RED -> RED;
            case GREEN -> GREEN;
            case BLUE -> BLUE;
            case YELLOW -> YELLOW;
        };
    }

    static String seatStyle(Colour colour) {
        return "-rally-seat-colour: #" + marble(colour).toString().substring(2, 8) + ";";
    }

    static String colourName(Colour colour) {
        return titleCase(colour.name());
    }

    static String titleCase(String name) {
        return name.substring(0, 1) + name.substring(1).toLowerCase(java.util.Locale.ROOT);
    }
}
