package hu.nye.rushhour.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Unit tests for the small enums {@link Direction}, {@link Orientation} and {@link PlayerType}.
 */
public class EnumsTest {

    /** Directions are parsed from full names and first letters. */
    @Test
    public void directionParse() {
        assertEquals(Direction.LEFT, Direction.parse("left"));
        assertEquals(Direction.RIGHT, Direction.parse("R"));
        assertEquals(Direction.UP, Direction.parse(" Up "));
        assertEquals(Direction.DOWN, Direction.parse("d"));
    }

    /** Unknown direction text is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void directionParseRejectsUnknown() {
        Direction.parse("north");
    }

    /** Null direction text is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void directionParseRejectsNull() {
        Direction.parse(null);
    }

    /** Each direction belongs to the right axis. */
    @Test
    public void directionAxis() {
        assertEquals(Orientation.HORIZONTAL, Direction.LEFT.getAxis());
        assertEquals(Orientation.HORIZONTAL, Direction.RIGHT.getAxis());
        assertEquals(Orientation.VERTICAL, Direction.UP.getAxis());
        assertEquals(Orientation.VERTICAL, Direction.DOWN.getAxis());
    }

    /** Orientations are parsed from short and long forms. */
    @Test
    public void orientationParse() {
        assertEquals(Orientation.HORIZONTAL, Orientation.parse("h"));
        assertEquals(Orientation.VERTICAL, Orientation.parse("VERTICAL"));
    }

    /** Unknown orientation text is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void orientationParseRejectsUnknown() {
        Orientation.parse("diagonal");
    }

    /** Null orientation text is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void orientationParseRejectsNull() {
        Orientation.parse(null);
    }

    /** Each player owns the right Hero Car and exit. */
    @Test
    public void playerTypeHeroesAndExits() {
        assertEquals('A', PlayerType.HUMAN.getHeroId());
        assertEquals(Direction.RIGHT, PlayerType.HUMAN.getExitDirection());
        assertEquals('B', PlayerType.MACHINE.getHeroId());
        assertEquals(Direction.LEFT, PlayerType.MACHINE.getExitDirection());
        assertEquals(PlayerType.MACHINE, PlayerType.HUMAN.opponent());
        assertEquals(PlayerType.HUMAN, PlayerType.MACHINE.opponent());
        assertEquals("Human", PlayerType.HUMAN.getDisplayName());
    }
}
