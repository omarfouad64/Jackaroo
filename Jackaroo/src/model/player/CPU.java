package model.player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import engine.board.BoardManager;
import exception.GameException;
import model.Colour;
import model.card.Card;

public class CPU extends Player {
    private final BoardManager boardManager;
    private boolean acted;

    public CPU(String name, Colour colour, BoardManager boardManager) {
        super(name, colour);
        this.boardManager = boardManager;
    }

    @Override
    public void play() throws GameException {
        acted = false;
        ArrayList<Card> hand = new ArrayList<>(getHand());
        Collections.shuffle(hand);
        ArrayList<Marble> pieces = boardManager.getActionableMarbles();
        Collections.shuffle(pieces);
        List<Integer> sizes = new ArrayList<>(List.of(0, 1, 2));
        Collections.shuffle(sizes);

        for (Card card : hand) {
            selectCard(card);
            for (int size : sizes) {
                if (size <= pieces.size() && card.validateMarbleSize(new ArrayList<>(pieces.subList(0, size)))
                        && trySelections(card, pieces, size)) {
                    acted = true;
                    return;
                }
            }
        }
        if (!hand.isEmpty()) {
            selectCard(hand.get(0));
        }
    }

    public boolean acted() {
        return acted;
    }

    private boolean trySelections(Card card, List<Marble> pieces, int count) {
        if (count == 0) {
            return tryAction(card, List.of());
        }
        for (Marble first : pieces) {
            if (count == 1 && tryAction(card, List.of(first))) {
                return true;
            }
            if (count == 2) {
                for (Marble second : pieces) {
                    if (first != second && tryAction(card, List.of(first, second))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean tryAction(Card card, List<Marble> pieces) {
        ArrayList<Marble> selection = new ArrayList<>(pieces);
        if (!card.validateMarbleColours(selection)) {
            return false;
        }
        try {
            card.act(selection);
            return true;
        } catch (GameException invalidAction) {
            return false;
        }
    }
}
