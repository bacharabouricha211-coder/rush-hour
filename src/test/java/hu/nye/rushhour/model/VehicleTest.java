package hu.nye.rushhour.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

/**
 * Unit tests for {@link Vehicle} and {@link Move}.
 */
public class VehicleTest {

    private final Vehicle horizontal = new Vehicle('a', Position.parse("b3"), 3, Orientation.HORIZONTAL);
    private final Vehicle vertical = new Vehicle('C', Position.parse("e2"), 2, Orientation.VERTICAL);

    /** Ids are stored upper-case. */
    @Test
    public void idIsUpperCased() {
        assertEquals('A', horizontal.getId());
    }

    /** A horizontal vehicle covers consecutive columns of one row. */
    @Test
    public void cellsOfHorizontalVehicle() {
        assertEquals(Arrays.asList(Position.parse("b3"), Position.parse("c3"), Position.parse("d3")),
                horizontal.cells());
    }

    /** A vertical vehicle covers consecutive rows of one column. */
    @Test
    public void cellsOfVerticalVehicle() {
        assertEquals(Arrays.asList(Position.parse("e2"), Position.parse("e3")), vertical.cells());
    }

    /** The front cell depends on the driving direction. */
    @Test
    public void frontCell() {
        assertEquals(Position.parse("d3"), horizontal.frontCell(Direction.RIGHT));
        assertEquals(Position.parse("b3"), horizontal.frontCell(Direction.LEFT));
        assertEquals(Position.parse("e3"), vertical.frontCell(Direction.DOWN));
        assertEquals(Position.parse("e2"), vertical.frontCell(Direction.UP));
    }

    /** A vehicle can only move along its own axis. */
    @Test
    public void canMoveOnlyAlongAxis() {
        assertTrue(horizontal.canMove(Direction.LEFT));
        assertTrue(horizontal.canMove(Direction.RIGHT));
        assertFalse(horizontal.canMove(Direction.UP));
        assertTrue(vertical.canMove(Direction.DOWN));
        assertFalse(vertical.canMove(Direction.RIGHT));
    }

    /** Moving returns a new vehicle and leaves the original unchanged. */
    @Test
    public void movedReturnsNewVehicle() {
        Vehicle moved = horizontal.moved(Direction.RIGHT, 2);
        assertEquals(Position.parse("d3"), moved.getPosition());
        assertEquals(Position.parse("b3"), horizontal.getPosition());
        assertEquals(3, moved.getLength());
        assertEquals(Orientation.HORIZONTAL, moved.getOrientation());
    }

    /** Moving across the axis is rejected (vehicles cannot rotate). */
    @Test(expected = IllegalArgumentException.class)
    public void movedAcrossAxisIsRejected() {
        horizontal.moved(Direction.UP, 1);
    }

    /** The front cell is only defined along the axis. */
    @Test(expected = IllegalArgumentException.class)
    public void frontCellAcrossAxisIsRejected() {
        vertical.frontCell(Direction.LEFT);
    }

    /** occupies() matches the cells of the vehicle. */
    @Test
    public void occupies() {
        assertTrue(horizontal.occupies(Position.parse("c3")));
        assertFalse(horizontal.occupies(Position.parse("e3")));
    }

    /** Vehicles shorter than 2 are rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void tooShortVehicleIsRejected() {
        new Vehicle('X', new Position(0, 0), 1, Orientation.HORIZONTAL);
    }

    /** Ids must be letters or digits. */
    @Test(expected = IllegalArgumentException.class)
    public void invalidIdIsRejected() {
        new Vehicle('.', new Position(0, 0), 2, Orientation.HORIZONTAL);
    }

    /** Value equality of vehicles. */
    @Test
    public void equalsAndHashCode() {
        Vehicle same = new Vehicle('A', Position.parse("b3"), 3, Orientation.HORIZONTAL);
        assertEquals(horizontal, same);
        assertEquals(horizontal.hashCode(), same.hashCode());
        assertNotEquals(horizontal, horizontal.moved(Direction.RIGHT, 1));
        assertEquals("A@b3 len=3 HORIZONTAL", horizontal.toString());
    }

    /** Moves are value objects with a readable text form. */
    @Test
    public void moveValueObject() {
        Move m = Move.slide('c', Direction.UP, 2);
        assertEquals('C', m.getVehicleId());
        assertEquals(Direction.UP, m.getDirection());
        assertEquals(2, m.getSteps());
        assertFalse(m.isExit());
        assertEquals(Move.slide('C', Direction.UP, 2), m);
        assertEquals(m.hashCode(), Move.slide('C', Direction.UP, 2).hashCode());
        assertNotEquals(new Move('C', Direction.UP, 2, true), m);
        assertEquals("C up 2", m.toString());
        assertEquals("A right 3 (EXIT)", new Move('A', Direction.RIGHT, 3, true).toString());
    }

    /** A move must have at least one step. */
    @Test(expected = IllegalArgumentException.class)
    public void moveWithZeroStepsIsRejected() {
        Move.slide('A', Direction.LEFT, 0);
    }
}
