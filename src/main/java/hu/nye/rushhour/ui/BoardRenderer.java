package hu.nye.rushhour.ui;

import java.util.Optional;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.PlayerType;
import hu.nye.rushhour.model.Position;
import hu.nye.rushhour.model.Vehicle;

/**
 * Draws a board as text for the console.
 *
 * Columns are labelled with letters, rows with numbers. The frame is opened where a
 * Hero Car can leave the board, and the exit is labelled:
 */
public final class BoardRenderer {

    /** Left margin in front of the row numbers. */
    private static final String MARGIN = "        ";
    /** Left margin marking the Machine's exit row. */
    private static final String MACHINE_EXIT_MARK = " B <==  ";

    /**
     * Utility class, not meant to be instantiated.
     */
    private BoardRenderer() {
    }

    /**
     * Renders the board.
     *
     * @param board the board to draw
     * @return a multi-line string (ending with a line break)
     */
    public static String render(Board board) {
        int humanExitRow = heroRow(board, PlayerType.HUMAN);
        int machineExitRow = heroRow(board, PlayerType.MACHINE);
        StringBuilder sb = new StringBuilder();
        sb.append(MARGIN).append("     ");
        for (int col = 0; col < board.getCols(); col++) {
            sb.append((char) ('a' + col)).append(' ');
        }
        sb.append('\n');
        String border = MARGIN + "   +" + "-".repeat(board.getCols() * 2 + 1) + "+\n";
        sb.append(border);
        for (int row = 0; row < board.getRows(); row++) {
            boolean machineExit = row == machineExitRow;
            boolean humanExit = row == humanExitRow;
            sb.append(machineExit ? MACHINE_EXIT_MARK : MARGIN);
            sb.append(String.format("%2d", row + 1));
            sb.append(machineExit ? "  " : " |");
            for (int col = 0; col < board.getCols(); col++) {
                Optional<Vehicle> v = board.vehicleAt(new Position(row, col));
                sb.append(' ').append(v.map(Vehicle::getId).orElse('.'));
            }
            sb.append(humanExit ? "    ==> exit of A (Human)" : " |");
            sb.append('\n');
        }
        sb.append(border);
        return sb.toString();
    }

    /**
     * Finds the row of a player's Hero Car (its exit row).
     *
     * @param board  the board
     * @param player the player
     * @return the 0-based row, or -1 if the Hero Car is not on the board
     */
    private static int heroRow(Board board, PlayerType player) {
        return board.getVehicle(player.getHeroId()).map(v -> v.getPosition().getRow()).orElse(-1);
    }
}
