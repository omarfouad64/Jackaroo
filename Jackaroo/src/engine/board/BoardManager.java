package engine.board;

import java.util.ArrayList;

import exception.CannotFieldException;
import exception.IllegalDestroyException;
import exception.IllegalMovementException;
import exception.IllegalSwapException;
import exception.InvalidMarbleException;
import model.player.Marble;

public interface BoardManager {
	int getSplitDistance();
	
	void moveBy(Marble marble, int steps, boolean destroy) throws IllegalMovementException, IllegalDestroyException;

	default void moveSplit(Marble first, Marble second) throws IllegalMovementException, IllegalDestroyException {
		moveBy(first, getSplitDistance(), false);
		moveBy(second, 7 - getSplitDistance(), false);
	}

	default boolean isOnTrack(Marble marble) {
		return getActionableMarbles().contains(marble);
	}
	
	void swap(Marble marble_1, Marble marble_2) throws IllegalSwapException;
	 
	void destroyMarble(Marble marble) throws IllegalDestroyException;
	 
	void sendToBase(Marble marble) throws CannotFieldException, IllegalDestroyException;
	 
	void sendToSafe(Marble marble) throws InvalidMarbleException;
	 
	ArrayList<Marble> getActionableMarbles();
}
