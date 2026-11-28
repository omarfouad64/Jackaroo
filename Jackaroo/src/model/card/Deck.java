package model.card;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;

import engine.GameManager;
import engine.board.BoardManager;
import model.card.standard.Ace;
import model.card.standard.Five;
import model.card.standard.Four;
import model.card.standard.Jack;
import model.card.standard.King;
import model.card.standard.Queen;
import model.card.standard.Seven;
import model.card.standard.Standard;
import model.card.standard.Suit;
import model.card.standard.Ten;
import model.card.wild.Burner;
import model.card.wild.Saver;

public class Deck {
    private static final String CARDS_FILE = "Cards.csv";
    private static ArrayList<Card> cardsPool = new ArrayList<>();

    public static void loadCardPool(BoardManager boardManager, GameManager gameManager) throws IOException {
        ArrayList<Card> loaded = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Path.of(CARDS_FILE))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    // The description sits between three leading fields and the final rank/suit.
                    String[] fields = line.split(",", -1);
                    int code = Integer.parseInt(fields[0]);
                    int frequency = Integer.parseInt(fields[1]);
                    String name = fields[2];
                    boolean wild = code == 14 || code == 15;
                    int end = wild && !line.endsWith(",,") ? fields.length : fields.length - 2;
                    String description = fields[3].startsWith("\"")
                            ? String.join(",", Arrays.copyOfRange(fields, 3, end)) : fields[3];
                    if (description.startsWith("\"") && description.endsWith("\"") && description.length() >= 2) {
                        description = description.substring(1, description.length() - 1).replace("\"\"", "\"");
                    }
                    int rank = wild ? 0 : Integer.parseInt(fields[end]);
                    Suit suit = wild ? null : Suit.valueOf(fields[end + 1].toUpperCase(Locale.ROOT));
                    for (int i = 0; i < frequency; i++) {
                        loaded.add(createCard(code, name, description, rank, suit, boardManager, gameManager));
                    }
                } catch (IllegalArgumentException | IndexOutOfBoundsException invalidRow) {
                    throw new IOException("Invalid card data in " + CARDS_FILE + " at line " + lineNumber, invalidRow);
                }
            }
        }
        cardsPool = loaded;
    }

    private static Card createCard(int code, String name, String description, int rank, Suit suit,
                                   BoardManager board, GameManager game) {
        return switch (code) {
            case 0 -> new Standard(name, description, rank, suit, board, game);
            case 1 -> new Ace(name, description, suit, board, game);
            case 4 -> new Four(name, description, suit, board, game);
            case 5 -> new Five(name, description, suit, board, game);
            case 7 -> new Seven(name, description, suit, board, game);
            case 10 -> new Ten(name, description, suit, board, game);
            case 11 -> new Jack(name, description, suit, board, game);
            case 12 -> new Queen(name, description, suit, board, game);
            case 13 -> new King(name, description, suit, board, game);
            case 14 -> new Burner(name, description, board, game);
            case 15 -> new Saver(name, description, board, game);
            default -> throw new IllegalArgumentException("Unknown card code " + code);
        };
    }

    public static ArrayList<Card> drawCards() {
        Collections.shuffle(cardsPool);
        ArrayList<Card> drawn = new ArrayList<>(cardsPool.subList(0, 4));
        cardsPool.subList(0, 4).clear();
        return drawn;
    }

    public static void refillPool(ArrayList<Card> cards) {
        cardsPool.addAll(cards);
    }

    public static int getPoolSize() {
        return cardsPool.size();
    }
}
