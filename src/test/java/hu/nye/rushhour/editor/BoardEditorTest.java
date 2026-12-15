package hu.nye.rushhour.editor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Orientation;
import hu.nye.rushhour.model.Position;
import hu.nye.rushhour.model.Vehicle;

/**
 * Tests for the {@link BoardEditor}.
 */
public class BoardEditorTest {

    private final BoardEditor editor = new BoardEditor(Board.empty(6, 12));

    /** A new board has the given size and no vehicles. */
    @Test
    public void newBoard() {
        editor.newBoard(4, 8);
        assertEquals(4, editor.getBoard().getRows());
        assertEquals(8, editor.getBoard().getCols());
        assertTrue(editor.getBoard().getVehicles().isEmpty());
    }

    /** Vehicles are placed from user notation. */
    @Test
    public void addVehicle() {
        editor.addVehicle('a', "a3", "h", 2);
        Vehicle a = editor.getBoard().getVehicle('A').orElseThrow();
        assertEquals(Position.parse("a3"), a.getPosition());
        assertEquals(Orientation.HORIZONTAL, a.getOrientation());
        assertEquals(2, a.getLength());
    }

    /** An invalid edit throws and leaves the board unchanged. */
    @Test
    public void invalidEditKeepsBoard() {
        editor.addVehicle('A', "a3", "h", 2);
        Board before = editor.getBoard();
        assertThrows(IllegalArgumentException.class, () -> editor.addVehicle('C', "b1", "v", 3));
        assertThrows(IllegalArgumentException.class, () -> editor.addVehicle('C', "l1", "h", 2));
        assertThrows(IllegalArgumentException.class, () -> editor.addVehicle('C', "zz", "h", 2));
        assertThrows(IllegalArgumentException.class, () -> editor.addVehicle('C', "c1", "x", 2));
        assertEquals(before, editor.getBoard());
    }

    /** Vehicles can be removed. */
    @Test
    public void removeVehicle() {
        editor.addVehicle('C', "c1", "v", 3);
        editor.removeVehicle('c');
        assertFalse(editor.getBoard().hasVehicle('C'));
        assertThrows(IllegalArgumentException.class, () -> editor.removeVehicle('C'));
    }

    /** Clearing keeps the size but removes all vehicles. */
    @Test
    public void clear() {
        editor.addVehicle('A', "a3", "h", 2);
        editor.clear();
        assertTrue(editor.getBoard().getVehicles().isEmpty());
        assertEquals(12, editor.getBoard().getCols());
    }

    /** The whole board can be replaced. */
    @Test
    public void setBoard() {
        Board other = Board.empty(2, 2);
        editor.setBoard(other);
        assertEquals(other, editor.getBoard());
    }
}
