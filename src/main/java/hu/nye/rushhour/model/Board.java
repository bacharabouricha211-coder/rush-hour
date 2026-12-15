package hu.nye.rushhour.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

/**
 * An immutable N x M Rush Hour board with the vehicles on it.
 *
 * Every "modifying" method ({@link #withVehicle}, {@link #withoutVehicle},
 * {@link #withVehicleMoved}) returns a new board, so a board can safely be
 * used as a game state: the machine player can create many candidate states without
 * touching the real one. The constructor guarantees that every board is valid:
 * all vehicles lie inside the grid and no two vehicles overlap.
 */
public final class Board {

    /** Largest number of columns, because columns are labelled with the letters a..z. */
    public static final int MAX_COLUMNS = 26;
    /** Largest number of rows supported by the text interface. */
    public static final int MAX_ROWS = 99;

    /** Number of rows (N). */
    private final int rows;
    /** Number of columns (M). */
    private final int cols;
    /** The vehicles by id, sorted by id. */
    private final Map<Character, Vehicle> vehicles;
    /** For each cell the id of the vehicle on it, or null if the cell is empty. */
    private final Character[][] occupancy;

    /**
     * Creates a board and validates it.
     *
     * @param rows     number of rows (N), 1..{@value #MAX_ROWS}
     * @param cols     number of columns (M), 1..{@value #MAX_COLUMNS}
     * @param vehicles the vehicles on the board (ids must be unique)
     * @throws IllegalArgumentException if the size is invalid, a vehicle is outside the grid,
     *                                  two vehicles overlap or an id is used twice
     */
    public Board(int rows, int cols, Collection<Vehicle> vehicles) {
        if (rows < 1 || rows > MAX_ROWS) {
            throw new IllegalArgumentException("Rows must be between 1 and " + MAX_ROWS + ", got " + rows);
        }
        if (cols < 1 || cols > MAX_COLUMNS) {
            throw new IllegalArgumentException("Columns must be between 1 and " + MAX_COLUMNS + ", got " + cols);
        }
        this.rows = rows;
        this.cols = cols;
        this.occupancy = new Character[rows][cols];
        Map<Character, Vehicle> map = new TreeMap<>();
        for (Vehicle v : vehicles) {
            if (map.containsKey(v.getId())) {
                throw new IllegalArgumentException("Vehicle id " + v.getId() + " is used more than once");
            }
            for (Position cell : v.cells()) {
                if (!isInside(cell)) {
                    throw new IllegalArgumentException("Vehicle " + v.getId() + " does not fit on the "
                            + rows + "x" + cols + " board (cell " + cell + " is outside)");
                }
                Character other = occupancy[cell.getRow()][cell.getCol()];
                if (other != null) {
                    throw new IllegalArgumentException(
                            "Vehicle " + v.getId() + " overlaps vehicle " + other + " at " + cell);
                }
                occupancy[cell.getRow()][cell.getCol()] = v.getId();
            }
            map.put(v.getId(), v);
        }
        this.vehicles = Collections.unmodifiableMap(map);
    }

    /**
     * Creates an empty board.
     *
     * @param rows number of rows
     * @param cols number of columns
     * @return a board without vehicles
     */
    public static Board empty(int rows, int cols) {
        return new Board(rows, cols, Collections.emptyList());
    }

    /**
     * Returns the number of rows (N).
     *
     * @return the row count
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns the number of columns (M).
     *
     * @return the column count
     */
    public int getCols() {
        return cols;
    }

    /**
     * Returns all vehicles, ordered by id.
     *
     * @return an unmodifiable collection of vehicles
     */
    public Collection<Vehicle> getVehicles() {
        return vehicles.values();
    }

    /**
     * Looks up a vehicle by id (case-insensitive).
     *
     * @param id the vehicle id
     * @return the vehicle, or empty if there is no such vehicle
     */
    public Optional<Vehicle> getVehicle(char id) {
        return Optional.ofNullable(vehicles.get(Character.toUpperCase(id)));
    }

    /**
     * Tells whether a vehicle with the given id is on the board.
     *
     * @param id the vehicle id
     * @return true if present
     */
    public boolean hasVehicle(char id) {
        return vehicles.containsKey(Character.toUpperCase(id));
    }

    /**
     * Tells whether a cell lies inside the grid.
     *
     * @param cell the cell to test
     * @return true if the cell is inside the grid
     */
    public boolean isInside(Position cell) {
        return cell.getRow() >= 0 && cell.getRow() < rows && cell.getCol() >= 0 && cell.getCol() < cols;
    }

    /**
     * Tells whether a cell is inside the grid and not covered by any vehicle.
     *
     * @param cell the cell to test
     * @return true if the cell is free
     */
    public boolean isEmpty(Position cell) {
        return isInside(cell) && occupancy[cell.getRow()][cell.getCol()] == null;
    }

    /**
     * Returns the vehicle covering a cell.
     *
     * @param cell the cell
     * @return the vehicle there, or empty if the cell is free or outside the board
     */
    public Optional<Vehicle> vehicleAt(Position cell) {
        if (!isInside(cell)) {
            return Optional.empty();
        }
        Character id = occupancy[cell.getRow()][cell.getCol()];
        return id == null ? Optional.empty() : getVehicle(id);
    }

    /**
     * Returns a new board with one more vehicle.
     *
     * @param vehicle the vehicle to add
     * @return the new board
     * @throws IllegalArgumentException if the id already exists or the vehicle does not fit
     */
    public Board withVehicle(Vehicle vehicle) {
        Collection<Vehicle> list = new ArrayList<>(vehicles.values());
        list.add(vehicle);
        return new Board(rows, cols, list);
    }

    /**
     * Returns a new board without the given vehicle.
     *
     * @param id the id of the vehicle to remove
     * @return the new board
     * @throws IllegalArgumentException if there is no such vehicle
     */
    public Board withoutVehicle(char id) {
        if (!hasVehicle(id)) {
            throw new IllegalArgumentException("There is no vehicle " + Character.toUpperCase(id));
        }
        Map<Character, Vehicle> copy = new TreeMap<>(vehicles);
        copy.remove(Character.toUpperCase(id));
        return new Board(rows, cols, copy.values());
    }

    /**
     * Returns a new board where one vehicle has been slid. This method only checks
     * that the result is a valid board; the full game rules (clear path, turn order)
     * are checked by {@link hu.nye.rushhour.rules.GameRules}.
     *
     * @param id        the vehicle id
     * @param direction the direction of the slide
     * @param steps     number of cells
     * @return the new board
     * @throws IllegalArgumentException if the vehicle does not exist or the result is invalid
     */
    public Board withVehicleMoved(char id, Direction direction, int steps) {
        Vehicle vehicle = getVehicle(id)
                .orElseThrow(() -> new IllegalArgumentException("There is no vehicle " + Character.toUpperCase(id)));
        Map<Character, Vehicle> copy = new TreeMap<>(vehicles);
        copy.put(vehicle.getId(), vehicle.moved(direction, steps));
        return new Board(rows, cols, copy.values());
    }

    /**
     * Two boards are equal if they have the same size and identical vehicles.
     * This makes boards usable as distinct "states" in a set or map.
     *
     * @param o the other object
     * @return true if equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Board)) {
            return false;
        }
        Board b = (Board) o;
        return rows == b.rows && cols == b.cols && vehicles.equals(b.vehicles);
    }

    /**
     * Computes a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, vehicles);
    }

    /**
     * Returns a compact description of the board.
     *
     * @return the board size and its vehicles
     */
    @Override
    public String toString() {
        return "Board " + rows + "x" + cols + " " + vehicles.values();
    }
}
