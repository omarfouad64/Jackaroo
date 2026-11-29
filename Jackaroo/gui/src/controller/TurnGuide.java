package controller;

import java.util.ArrayList;
import java.util.List;

import model.card.Card;
import model.card.standard.Ace;
import model.card.standard.Five;
import model.card.standard.Jack;
import model.card.standard.King;
import model.card.standard.Queen;
import model.card.standard.Seven;
import model.card.standard.Ten;
import model.card.wild.Burner;
import model.player.Marble;

final class TurnGuide {
    record Cue(String instruction, String button, String problem) {}

    private TurnGuide() {}

    static Cue assess(Card card, List<Marble> pieces, Integer split) {
        if (card == null) {
            return new Cue("Choose a card from your hand to see its actions.", "Play card",
                    "Select a card from your hand first.");
        }
        int count = pieces.size();
        boolean fields = card instanceof Ace || card instanceof King;
        boolean forcesDiscard = card instanceof Ten || card instanceof Queen;
        String instruction = instructions(card, fields, forcesDiscard);
        String button = switch (count) {
            case 0 -> fields ? "Field marble" : forcesDiscard ? "Force discard" : "Play card";
            case 2 -> card instanceof Seven ? "Split seven" : card instanceof Jack ? "Swap marbles" : "Play card";
            default -> "Play card";
        };
        ArrayList<Marble> selection = new ArrayList<>(pieces);
        String problem = null;
        if (!card.validateMarbleSize(selection)) {
            problem = count == 0 ? "No marble is selected. " + instruction
                    : "Too many marbles are selected. Click a numbered marble again to deselect it. " + instruction;
        } else if (!card.validateMarbleColours(selection)) {
            problem = "Change which marbles are selected. " + instruction;
        } else if (card instanceof Seven && count == 2 && split == null) {
            problem = "Hover over or open Seven split, then choose the steps for marble #1. Marble #2 moves the remaining steps.";
        }
        return new Cue(instruction, button, problem);
    }

    private static String instructions(Card card, boolean fields, boolean forcesDiscard) {
        if (fields) return "Select one of your marbles to move it, or leave every marble deselected to field from home.";
        if (forcesDiscard) return "Select one of your marbles to move it, or leave every marble deselected to force a discard.";
        if (card instanceof Jack) return "Select one of your marbles to move, or add an opponent's track marble to swap.";
        if (card instanceof Seven) return "Select one marble to move seven. With two selected, hover over or open Seven split to choose the steps.";
        if (card instanceof Five) return "Select one marble on the track. It can belong to any player.";
        if (card instanceof Burner) return "Select one opponent's track marble to send it home.";
        return "Select one of your marbles on the board.";
    }
}
