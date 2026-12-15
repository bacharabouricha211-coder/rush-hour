package hu.nye.rushhour.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

/**
 * Unit tests for {@link Board}.
 */
public class BoardTest {

    private final Vehicle a = new Vehicle('A', Position.parse("a2"), 2, Orientation.HORIZONTAL);
    private final Vehicle c = new Vehicle('C', Position.parse("d1"), 3, Orientation.VERTICAL);
    private final Board board = new Board(4, 6, Arrays.asList(a, c));

    /** Size and vehicles are stored. */
    @Test
    public void basicProperties() {
        assertEquals(4, board.getRows());
        assertEquals(6, board.getCols());
        assertEquals(2, board.getVehicles().size());
        assertEquals(a, board.getVehicle('a').orElseThrow());
        assertTrue(board.hasVehicle('C'));
        assertFalse(board.hasVehicle('Z'));
    }

    /** Cells inside and outside the grid. */
    @Test
    public void isInside() {
        assertTrue(board.isInside(new Position(0, 0)));
        assertTrue(board.isInside(new Position(3, 5)));
        assertFalse(board.isInside(new Position(4, 0)));
        assertFalse(board.isInside(new Position(0, 6)));
        assertFalse(board.isInside(new Position(-1, 0)));
        assertFalse(board.isInside(new Position(0, -1)));
    }

    /** Empty and occupied cells. */
    @Test
    public void isEmptyAndVehicleAt() {
        assertFalse(board.isEmpty(Position.parse("b2")));
        assertTrue(board.isEmpty(Position.parse("c2")));
        assertFalse(board.isEmpty(new Position(9, 9)));
        assertEquals('C', board.vehicleAt(Position.parse("d3")).orElseThrow().getId());
        assertTrue(board.vehicleAt(Position.parse("f4")).isEmpty());
        assertTrue(board.vehicleAt(new Position(-1, 0)).isEmpty());
    }

    /** Adding a vehicle creates a new board and leaves the old one unchanged. */
    @Test
    public void withVehicleIsImmutable() {
        Board bigger = board.withVehicle(new Vehicle('B', Position.parse("e4"), 2, Orientation.HORIZONTAL));
        assertEquals(3, bigger.getVehicles().size());
        assertEquals(2, board.getVehicles().size());
    }

    /** Removing a vehicle. */
    @Test
    public void withoutVehicle() {
        Board smaller = board.withoutVehicle('c');
        assertFalse(smaller.hasVehicle('C'));
        assertTrue(smaller.isEmpty(Position.parse("d1")));
    }

    /** Removing a missing vehicle fails. */
    @Test(expected = IllegalArgumentException.class)
    public void withoutMissingVehicleFails() {
        board.withoutVehicle('Q');
    }

    /** Moving a vehicle updates the occupancy. */
    @Test
    public void withVehicleMoved() {
        Board moved = board.withVehicleMoved('A', Direction.RIGHT, 1);
        assertTrue(moved.isEmpty(Position.parse("a2")));
        assertEquals('A', moved.vehicleAt(Position.parse("c2")).orElseThrow().getId());
    }

    /** Moving a missing vehicle fails. */
    @Test(expected = IllegalArgumentException.class)
    public void movingMissingVehicleFails() {
        board.withVehicleMoved('Q', Direction.RIGHT, 1);
    }

    /** Moving onto another vehicle produces an invalid board and fails. */
    @Test(expected = IllegalArgumentException.class)
    public void movingIntoOverlapFails() {
        board.withVehicleMoved('A', Direction.RIGHT, 2);
    }

    /** Vehicles may not overlap. */
    @Test(expected = IllegalArgumentException.class)
    public void overlappingVehiclesAreRejected() {
        board.withVehicle(new Vehicle('X', Position.parse("c2"), 2, Orientation.HORIZONTAL));
    }

    /** Vehicles must fit inside the grid. */
    @Test(expected = IllegalArgumentException.class)
    public void vehicleOutsideGridIsRejected() {
        board.withVehicle(new Vehicle('X', Position.parse("f3"), 2, Orientation.HORIZONTAL));
    }

    /** Ids must be unique. */
    @Test(expected = IllegalArgumentException.class)
    public void duplicateIdIsRejected() {
        board.withVehicle(new Vehicle('A', Position.parse("a4"), 2, Orientation.HORIZONTAL));
    }

    /** Board sizes must be positive. */
    @Test(expected = IllegalArgumentException.class)
    public void zeroRowsAreRejected() {
        Board.empty(0, 5);
    }

    /** At most 26 columns (a..z). */
    @Test(expected = IllegalArgumentException.class)
    public void tooManyColumnsAreRejected() {
        Board.empty(3, Board.MAX_COLUMNS + 1);
    }

    /** At most 99 rows. */
    @Test(expected = IllegalArgumentException.class)
    public void tooManyRowsAreRejected() {
        Board.empty(Board.MAX_ROWS + 1, 3);
    }

    /** Boards with the same content are equal regardless of insertion order. */
    @Test
    public void equalsAndHashCode() {
        Board same = new Board(4, 6, Arrays.asList(c, a));
        assertEquals(board, same);
        assertEquals(board.hashCode(), same.hashCode());
        assertNotEquals(board, Board.empty(4, 6));
        assertNotEquals(board, new Board(5, 6, Arrays.asList(a, c)));
        assertTrue(board.toString().startsWith("Board 4x6"));
    }
}
