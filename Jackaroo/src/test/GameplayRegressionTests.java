package test;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import org.junit.Test;

import engine.Game;
import engine.board.Board;
import engine.board.Cell;
import exception.IllegalMovementException;
import model.card.Card;
import model.card.Deck;
import model.card.standard.Ace;
import model.player.Marble;
import model.player.Player;

public class GameplayRegressionTests {
    @Test
    public void csvAceFieldsAndGoesToFirePit() throws Exception {
        Game game = new Game("Nour");
        Player human = game.getPlayers().get(0);
        ArrayList<Card> candidates = new ArrayList<>();
        game.getPlayers().forEach(player -> candidates.addAll(player.getHand()));
        while (Deck.getPoolSize() >= 4) {
            candidates.addAll(Deck.drawCards());
        }
        Card ace = candidates.stream().filter(Ace.class::isInstance).findFirst().orElseThrow();
        human.setHand(new ArrayList<>(List.of(ace)));

        game.selectCard(ace);
        game.playPlayerTurn();
        assertEquals(3, human.getMarbles().size());
        assertSame(ace, human.getSelectedCard());
        assertEquals(human.getColour(), game.getBoard().getTrack().get(0).getMarble().getColour());

        game.endPlayerTurn();
        assertTrue(human.getHand().isEmpty());
        assertNull(human.getSelectedCard());
        assertSame(ace, game.getFirePit().get(0));
        assertEquals(game.getPlayers().get(1).getColour(), game.getActivePlayerColour());
    }

    @Test
    public void discardSkipsTheTargetWithoutDiscardingTwice() throws Exception {
        Game game = new Game("Nour");
        Player target = game.getPlayers().get(1);
        game.discardCard(target.getColour());
        game.endPlayerTurn();
        assertTrue(game.isTurnSkipped());
        assertEquals(3, target.getHand().size());
        assertEquals(2, game.getFirePit().size());

        game.endPlayerTurn();
        assertEquals(3, target.getHand().size());
        assertEquals(2, game.getFirePit().size());
        assertEquals(game.getPlayers().get(2).getColour(), game.getActivePlayerColour());
    }

    @Test
    public void splitRollsBackATrapHitIfTheSecondMoveFails() throws Exception {
        Game game = new Game("Nour");
        Player human = game.getPlayers().get(0);
        Board board = game.getBoard();
        Marble first = human.getMarbles().remove(0);
        Marble second = human.getMarbles().remove(0);
        board.getTrack().get(5).setMarble(first);
        board.getTrack().get(8).setTrap(true);
        board.getSafeZones().get(0).getCells().get(3).setMarble(second);

        assertThrows(IllegalMovementException.class, () -> board.moveSplit(first, second));
        assertSame(first, board.getTrack().get(5).getMarble());
        assertTrue(board.getTrack().get(8).isTrap());
        assertEquals(2, human.getMarbles().size());
        assertTrue(board.getTrapHits().isEmpty());

        board.moveBy(first, 3, false);
        assertTrue(human.getMarbles().contains(first));
        assertFalse(board.getTrack().get(8).isTrap());
        assertEquals(8, board.getTrapHits().get(0).trackIndex());
    }

    @Test
    public void cardAndMarbleCountsSurviveManyRounds() throws Exception {
        Game game = new Game("Nour");
        for (int slot = 0; slot < 240 && game.checkWin() == null; slot++) {
            if (!game.isTurnSkipped() && game.getActivePlayerColour() != game.getPlayers().get(0).getColour()) {
                game.playPlayerTurn();
            }
            game.endPlayerTurn();
            assertEquals(102, Deck.getPoolSize() + game.getFirePit().size()
                    + game.getPlayers().stream().mapToInt(player -> player.getHand().size()).sum());
            assertFalse(game.getFirePit().contains(null));
            Set<Marble> pieces = Collections.newSetFromMap(new IdentityHashMap<>());
            game.getPlayers().forEach(player -> pieces.addAll(player.getMarbles()));
            game.getBoard().getTrack().stream().map(Cell::getMarble)
                    .filter(java.util.Objects::nonNull).forEach(pieces::add);
            game.getBoard().getSafeZones().stream().flatMap(zone -> zone.getCells().stream())
                    .map(Cell::getMarble).filter(java.util.Objects::nonNull).forEach(pieces::add);
            assertEquals(16, pieces.size());
        }
        assertTrue(game.getRoundNumber() > 1);
    }
}
