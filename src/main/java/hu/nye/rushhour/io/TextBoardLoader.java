package hu.nye.rushhour.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Orientation;
import hu.nye.rushhour.model.Position;
import hu.nye.rushhour.model.Vehicle;

/**
 * Loads a board from a plain-text picture of the grid ({@code .txt}).
 *
 * Format: one line per row, one character per cell. A dot ({@code .}) is an empty
 * cell, any letter or digit is a cell of the vehicle with that id. Spaces between cells
 * are ignored, and lines starting with {@code #} are comments. The size of the board,
 * and the length and orientation of every vehicle, are worked out from the picture.
 */
public class TextBoardLoader implements BoardLoader {

    /**
     * Creates a text level loader.
     */
    public TextBoardLoader() {
    }

    /**
     * Reads the grid picture and builds the board.
     *
     * @param reader the text source
     * @return the board
     * @throws BoardFormatException if the picture is not a valid board
     * @throws IOException          if reading fails
     */
    @Override
    public Board load(Reader reader) throws IOException {
        List<String> lines = readGridLines(reader);
        if (lines.isEmpty()) {
            throw new BoardFormatException("The text level is empty");
        }
        int cols = lines.get(0).length();
        Map<Character, List<Position>> cellsById = new TreeMap<>();
        for (int row = 0; row < lines.size(); row++) {
            String line = lines.get(row);
            if (line.length() != cols) {
                throw new BoardFormatException("Line " + (row + 1) + " has " + line.length()
                        + " cells, but the first line has " + cols);
            }
            for (int col = 0; col < cols; col++) {
                char c = line.charAt(col);
                if (c == '.') {
                    continue;
                }
                if (!Character.isLetterOrDigit(c)) {
                    throw new BoardFormatException("Unexpected character '" + c + "' at line " + (row + 1));
                }
                cellsById.computeIfAbsent(Character.toUpperCase(c), k -> new ArrayList<>())
                        .add(new Position(row, col));
            }
        }
        List<Vehicle> vehicles = new ArrayList<>();
        for (Map.Entry<Character, List<Position>> entry : cellsById.entrySet()) {
            vehicles.add(toVehicle(entry.getKey(), entry.getValue()));
        }
        try {
            return new Board(lines.size(), cols, vehicles);
        } catch (IllegalArgumentException e) {
            throw new BoardFormatException(e.getMessage(), e);
        }
    }

    /**
     * Reads all non-empty, non-comment lines with the spaces removed.
     *
     * @param reader the source
     * @return the grid lines
     * @throws IOException if reading fails
     */
    private List<String> readGridLines(Reader reader) throws IOException {
        List<String> lines = new ArrayList<>();
        BufferedReader in = new BufferedReader(reader);
        String line;
        while ((line = in.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            lines.add(trimmed.replaceAll("\\s+", ""));
        }
        return lines;
    }

    /**
     * Turns the cells of one id into a vehicle, checking they form one straight,
     * gap-free line. Cells are given in reading order (row by row, left to right).
     *
     * @param id    the vehicle id
     * @param cells the cells marked with that id
     * @return the vehicle
     * @throws BoardFormatException if the cells do not form a valid vehicle
     */
    private Vehicle toVehicle(char id, List<Position> cells) throws BoardFormatException {
        if (cells.size() < Vehicle.MIN_LENGTH) {
            throw new BoardFormatException("Vehicle " + id + " must cover at least " + Vehicle.MIN_LENGTH + " cells");
        }
        Position first = cells.get(0);
        Position second = cells.get(1);
        Orientation orientation = first.getRow() == second.getRow() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
        for (int i = 0; i < cells.size(); i++) {
            Position expected = orientation == Orientation.HORIZONTAL
                    ? new Position(first.getRow(), first.getCol() + i)
                    : new Position(first.getRow() + i, first.getCol());
            if (!cells.get(i).equals(expected)) {
                throw new BoardFormatException("Vehicle " + id + " is not a straight, unbroken line");
            }
        }
        return new Vehicle(id, first, cells.size(), orientation);
    }
}
