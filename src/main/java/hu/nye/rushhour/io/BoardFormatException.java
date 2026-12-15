package hu.nye.rushhour.io;

import java.io.IOException;

/**
 * Thrown when a level file cannot be turned into a valid board
 * (syntax error, missing field, overlapping vehicles, ...).
 */
public class BoardFormatException extends IOException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message what is wrong with the file
     */
    public BoardFormatException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a cause.
     *
     * @param message what is wrong with the file
     * @param cause   the underlying error
     */
    public BoardFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
