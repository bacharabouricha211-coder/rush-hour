package hu.nye.rushhour.rules;

/**
 * Thrown when a player tries a move that breaks the rules of the game.
 * The message explains the reason in a user-friendly way.
 */
public class IllegalMoveException extends RuntimeException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message the reason the move is illegal
     */
    public IllegalMoveException(String message) {
        super(message);
    }
}
