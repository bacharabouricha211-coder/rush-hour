package hu.nye.rushhour.io;

import java.util.List;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Orientation;
import hu.nye.rushhour.model.Position;
import hu.nye.rushhour.model.Vehicle;

/**
 * The hard-coded default level, used when no valid level file is given.
 */
public final class DefaultBoards {

    /** Number of rows of the default board. */
    public static final int DEFAULT_ROWS = 6;
    /** Number of columns of the default board. */
    public static final int DEFAULT_COLUMNS = 12;

    /**
     * Utility class, not meant to be instantiated.
     */
    private DefaultBoards() {
    }

    /**
     * Builds the default 6 x 12 two-player board.
     *
     * @return a new default board
     */
    public static Board standard() {
        return new Board(DEFAULT_ROWS, DEFAULT_COLUMNS, List.of(
                v('A', "a3", 2, Orientation.HORIZONTAL),
                v('B', "k4", 2, Orientation.HORIZONTAL),
                v('C', "c1", 3, Orientation.VERTICAL),
                v('D', "g1", 3, Orientation.HORIZONTAL),
                v('E', "e2", 2, Orientation.VERTICAL),
                v('F', "i2", 3, Orientation.VERTICAL),
                v('G', "k2", 2, Orientation.VERTICAL),
                v('H', "b4", 2, Orientation.VERTICAL),
                v('I', "f4", 3, Orientation.VERTICAL),
                v('J', "c5", 2, Orientation.HORIZONTAL),
                v('K', "h5", 2, Orientation.HORIZONTAL),
                v('L', "k6", 2, Orientation.HORIZONTAL)));
    }

    /**
     * Shorthand for creating a vehicle from a user coordinate.
     *
     * @param id          vehicle id
     * @param cell        top-left cell, e.g. {@code a3}
     * @param length      vehicle length
     * @param orientation vehicle orientation
     * @return the vehicle
     */
    private static Vehicle v(char id, String cell, int length, Orientation orientation) {
        return new Vehicle(id, Position.parse(cell), length, orientation);
    }
}
