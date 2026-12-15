package hu.nye.rushhour.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import hu.nye.rushhour.TestBoards;
import hu.nye.rushhour.model.Board;

/**
 * Tests for the text drawing of boards.
 */
public class BoardRendererTest {

    /** The exact drawing of a small board, including both exits. */
    @Test
    public void rendersBoardWithExits() {
        String expected = String.join("\n",
                "             a b c d ",
                "           +---------+",
                "         1 | A A . .    ==> exit of A (Human)",
                " B <==   2   B B C . |",
                "         3 | . . C . |",
                "           +---------+",
                "");
        Board board = TestBoards.of("AA..", "BBC.", "..C.");
        assertEquals(expected, BoardRenderer.render(board));
    }

    /** Without Hero Cars no exits are drawn. */
    @Test
    public void noExitsWithoutHeroes() {
        String out = BoardRenderer.render(Board.empty(2, 3));
        assertFalse(out.contains("exit"));
        assertFalse(out.contains("<=="));
        assertTrue(out.contains("a b c"));
    }
}
