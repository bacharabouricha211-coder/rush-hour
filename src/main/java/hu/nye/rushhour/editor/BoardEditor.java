package hu.nye.rushhour.editor;

import java.util.Objects;
import java.util.logging.Logger;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Orientation;
import hu.nye.rushhour.model.Position;
import hu.nye.rushhour.model.Vehicle;

/**
 * The game board editor: builds up a board step by step.
 *
 * The editor holds the board being edited. Because {@link Board} is immutable, every
 * edit replaces it with a new board; if an edit is invalid (e.g. a vehicle would overlap
 * another one) an exception is thrown and the current board is left unchanged.
 */
public class BoardEditor {

    /** Logger of this class. */
    private static final Logger LOGGER = Logger.getLogger(BoardEditor.class.getName());

    /** The board being edited (replaced on every edit). */
    private Board board;

    /**
     * Creates an editor that starts from an existing board.
     *
     * @param board the board to edit
     */
    public BoardEditor(Board board) {
        this.board = Objects.requireNonNull(board, "board");
    }

    /**
     * Returns the board as currently edited.
     *
     * @return the board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Replaces the whole board (e.g. after loading one from a file or the database).
     *
     * @param newBoard the new board
     */
    public void setBoard(Board newBoard) {
        this.board = Objects.requireNonNull(newBoard, "newBoard");
    }

    /**
     * Starts a new, empty board.
     *
     * @param rows number of rows (N)
     * @param cols number of columns (M)
     * @throws IllegalArgumentException if the size is invalid
     */
    public void newBoard(int rows, int cols) {
        board = Board.empty(rows, cols);
        LOGGER.info(() -> "Editor: new empty " + rows + "x" + cols + " board");
    }

    /**
     * Places a new vehicle on the board.
     *
     * @param id          vehicle id; {@code A} is the Human's Hero Car, {@code B} the Machine's
     * @param cell        top-left cell in user notation, e.g. {@code a3}
     * @param orientation {@code h} or {@code v}
     * @param length      number of cells
     * @throws IllegalArgumentException if the input is invalid or the vehicle does not fit
     */
    public void addVehicle(char id, String cell, String orientation, int length) {
        Vehicle vehicle = new Vehicle(id, Position.parse(cell), length, Orientation.parse(orientation));
        board = board.withVehicle(vehicle);
        LOGGER.info(() -> "Editor: added " + vehicle);
    }

    /**
     * Removes a vehicle from the board.
     *
     * @param id the vehicle id
     * @throws IllegalArgumentException if there is no such vehicle
     */
    public void removeVehicle(char id) {
        board = board.withoutVehicle(id);
        LOGGER.info(() -> "Editor: removed vehicle " + Character.toUpperCase(id));
    }

    /**
     * Removes every vehicle but keeps the board size.
     */
    public void clear() {
        board = Board.empty(board.getRows(), board.getCols());
        LOGGER.info("Editor: board cleared");
    }
}
