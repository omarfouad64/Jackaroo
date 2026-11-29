package view;

public enum DeckTheme {
    BRASS_COURT("Brass Court", "Engraved courtiers on warm ivory"),
    NIGHT_OBSERVATORY("Night Observatory", "Silver portraits and midnight star charts");

    private final String displayName;
    private final String description;

    DeckTheme(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String description() {
        return description;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
