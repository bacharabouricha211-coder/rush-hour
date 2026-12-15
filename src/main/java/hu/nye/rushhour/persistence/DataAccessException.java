package hu.nye.rushhour.persistence;

/**
 * Unchecked wrapper for database errors, so callers are not forced to handle
 * {@link java.sql.SQLException} everywhere.
 */
public class DataAccessException extends RuntimeException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message what was being done
     * @param cause   the original database error
     */
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
