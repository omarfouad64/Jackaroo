package model.card.wild;

import java.util.ArrayList;

import engine.GameManager;
import engine.board.BoardManager;
import exception.ActionException;
import exception.InvalidMarbleException;
import model.player.Marble;

public class Saver extends Wild {

	public Saver(String name, String description, BoardManager boardManager, GameManager gameManager) {
		super(name, description, boardManager, gameManager);
	}
	
	public void act(ArrayList<Marble> marbles) throws ActionException, InvalidMarbleException {
		if (!boardManager.isOnTrack(marbles.get(0)) || !validateMarbleColours(marbles)) {
			throw new InvalidMarbleException("Saver requires one of your marbles on the track.");
		}
		boardManager.sendToSafe(marbles.get(0));
	}
}
