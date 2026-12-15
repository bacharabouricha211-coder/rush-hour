package hu.nye.rushhour.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

/**
 * Unit tests for {@link Position}.
 */
public class PositionTest {

    /** A user coordinate is converted to 0-based indexes. */
    @Test
    public void parseConvertsLetterAndNumberToIndexes() {
        Position p = Position.parse("c5");
        assertEquals(4, p.getRow());
        assertEquals(2, p.getCol());
    }

    /** Parsing is case-insensitive and supports two-digit rows. */
    @Test
    public void parseAcceptsUpperCaseAndLongRowNumbers() {
        assertEquals(new Position(11, 11), Position.parse("L12"));
    }

    /** The coordinate text round-trips. */
    @Test
    public void toCoordinateIsInverseOfParse() {
        assertEquals("k4", Position.parse("k4").toCoordinate());
        assertEquals("a1", new Position(0, 0).toString());
    }

    /** Stepping moves by the direction's delta. */
    @Test
    public void stepMovesInDirection() {
        Position p = new Position(2, 2);
        assertEquals(new Position(2, 5), p.step(Direction.RIGHT, 3));
        assertEquals(new Position(2, 0), p.step(Direction.LEFT, 2));
        assertEquals(new Position(1, 2), p.step(Direction.UP, 1));
        assertEquals(new Position(4, 2), p.step(Direction.DOWN, 2));
    }

    /** Equal coordinates are equal and have equal hash codes. */
    @Test
    public void equalsAndHashCode() {
        assertEquals(new Position(1, 2), new Position(1, 2));
        assertEquals(new Position(1, 2).hashCode(), new Position(1, 2).hashCode());
        assertNotEquals(new Position(1, 2), new Position(2, 1));
    }

    /** Text without a letter is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void parseRejectsMissingLetter() {
        Position.parse("33");
    }

    /** Row 0 does not exist for the user. */
    @Test(expected = IllegalArgumentException.class)
    public void parseRejectsRowZero() {
        Position.parse("a0");
    }

    /** Null input is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void parseRejectsNull() {
        Position.parse(null);
    }
}
