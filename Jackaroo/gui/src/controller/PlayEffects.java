package controller;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import engine.Game;
import engine.board.Cell;
import model.Colour;
import model.player.CPU;
import model.player.Marble;
import model.player.Player;

/** Captures the match state before a card acts and describes effects before the turn advances. */
record PlayEffects(Map<Marble, Cell> positions, Map<Colour, Integer> handSizes) {
    static PlayEffects capture(Game game) {
        Map<Marble, Cell> positions = new HashMap<>();
        recordPositions(positions, game.getBoard().getTrack());
        game.getBoard().getSafeZones().forEach(zone -> recordPositions(positions, zone.getCells()));

        Map<Colour, Integer> handSizes = new EnumMap<>(Colour.class);
        for (Player player : game.getPlayers()) {
            handSizes.put(player.getColour(), player.getHand().size());
        }
        return new PlayEffects(positions, handSizes);
    }

    String describeChanges(Game game) {
        PlayEffects after = capture(game);
        EnumSet<Colour> changedMarbles = EnumSet.noneOf(Colour.class);
        positions.forEach((marble, cell) -> {
            if (after.positions.get(marble) != cell) changedMarbles.add(marble.getColour());
        });
        after.positions.forEach((marble, cell) -> {
            if (!positions.containsKey(marble)) changedMarbles.add(marble.getColour());
        });

        List<String> affectedOwners = new ArrayList<>();
        StringBuilder effects = new StringBuilder();
        for (Player player : game.getPlayers()) {
            Colour colour = player.getColour();
            String name = player instanceof CPU ? player.getName() : "You";
            if (changedMarbles.contains(colour)) affectedOwners.add(player instanceof CPU ? name : "you");
            if (after.handSizes.get(colour) < handSizes.get(colour)) {
                effects.append(' ').append(name).append(" lost a card and will skip a turn.");
            }
        }
        if (!affectedOwners.isEmpty()) {
            effects.append(" Marbles changed position for ").append(joinNames(affectedOwners)).append('.');
        }
        return effects.toString();
    }

    private static void recordPositions(Map<Marble, Cell> positions, List<Cell> cells) {
        for (Cell cell : cells) {
            Marble marble = cell.getMarble();
            if (marble != null) positions.put(marble, cell);
        }
    }

    private static String joinNames(List<String> names) {
        int lastIndex = names.size() - 1;
        if (lastIndex == 0) return names.get(0);
        return String.join(", ", names.subList(0, lastIndex)) + " and " + names.get(lastIndex);
    }
}
