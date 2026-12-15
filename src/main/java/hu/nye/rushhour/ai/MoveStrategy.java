package hu.nye.rushhour.ai;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Move;
import hu.nye.rushhour.model.PlayerType;

/**
 * Decides which move a computer-controlled player makes.
 */
public interface MoveStrategy {

    /**
     * Chooses a move for the player.
     *
     * @param board  the current board
     * @param player the player who is moving
     * @return a legal move, or {@code null} if the player has no legal move at all
     */
    Move chooseMove(Board board, PlayerType player);
}
