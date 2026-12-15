package hu.nye.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * An immutable vehicle: a straight 1-dimensional block of {@code length} cells.
 *
 * The {@code position} is the top-left cell of the vehicle (its left end for a
 * horizontal vehicle, its top end for a vertical one). The orientation is fixed,
 * so moving a vehicle never changes its shape, only its position.
 */
public final class Vehicle {

    /** The smallest allowed vehicle length. */
    public static final int MIN_LENGTH = 2;

    /** Upper-case identifier. */
    private final char id;
    /** Top-left cell. */
    private final Position position;
    /** Number of cells. */
    private final int length;
    /** Fixed axis of movement. */
    private final Orientation orientation;

    /**
     * Creates a vehicle.
     *
     * @param id          single-character identifier, upper-cased (e.g. {@code A}, {@code C})
     * @param position    top-left cell of the vehicle
     * @param length      number of cells (at least {@value #MIN_LENGTH})
     * @param orientation horizontal or vertical
     * @throws IllegalArgumentException if the id is not a letter/digit or the length is too small
     */
    public Vehicle(char id, Position position, int length, Orientation orientation) {
        if (!Character.isLetterOrDigit(id)) {
            throw new IllegalArgumentException("Vehicle id must be a letter or digit, got '" + id + "'");
        }
        if (length < MIN_LENGTH) {
            throw new IllegalArgumentException(
                    "Vehicle " + id + " must be at least " + MIN_LENGTH + " cells long, got " + length);
        }
        this.id = Character.toUpperCase(id);
        this.position = Objects.requireNonNull(position, "position");
        this.length = length;
        this.orientation = Objects.requireNonNull(orientation, "orientation");
    }

    /**
     * Returns the identifier of the vehicle.
     *
     * @return the upper-case id character
     */
    public char getId() {
        return id;
    }

    /**
     * Returns the top-left cell of the vehicle.
     *
     * @return the anchor position
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Returns the number of cells the vehicle occupies.
     *
     * @return the length
     */
    public int getLength() {
        return length;
    }

    /**
     * Returns the fixed orientation of the vehicle.
     *
     * @return the orientation
     */
    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * Lists every cell covered by this vehicle, starting at the anchor.
     *
     * @return an unmodifiable list of {@code length} positions
     */
    public List<Position> cells() {
        Direction along = orientation == Orientation.HORIZONTAL ? Direction.RIGHT : Direction.DOWN;
        List<Position> cells = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            cells.add(position.step(along, i));
        }
        return Collections.unmodifiableList(cells);
    }

    /**
     * Returns the cell at the end of the vehicle that faces the given direction
     * (the "front" when driving that way).
     *
     * @param direction a direction along the vehicle's axis
     * @return the leading cell
     * @throws IllegalArgumentException if the direction is not along the vehicle's axis
     */
    public Position frontCell(Direction direction) {
        requireAlongAxis(direction);
        List<Position> cells = cells();
        boolean forward = direction == Direction.RIGHT || direction == Direction.DOWN;
        return forward ? cells.get(length - 1) : cells.get(0);
    }

    /**
     * Checks whether the vehicle can move in the given direction at all,
     * i.e. whether the direction is along its axis.
     *
     * @param direction the direction to check
     * @return true if the vehicle slides along that direction's axis
     */
    public boolean canMove(Direction direction) {
        return direction.getAxis() == orientation;
    }

    /**
     * Returns a copy of this vehicle moved by a number of steps. The original is unchanged.
     *
     * @param direction a direction along the vehicle's axis
     * @param steps     number of cells to move
     * @return the moved vehicle
     * @throws IllegalArgumentException if the direction is not along the vehicle's axis
     */
    public Vehicle moved(Direction direction, int steps) {
        requireAlongAxis(direction);
        return new Vehicle(id, position.step(direction, steps), length, orientation);
    }

    /**
     * Checks whether the vehicle covers a given cell.
     *
     * @param cell the cell to test
     * @return true if the cell is part of the vehicle
     */
    public boolean occupies(Position cell) {
        return cells().contains(cell);
    }

    /**
     * Throws if the direction does not match the orientation.
     *
     * @param direction the direction to validate
     */
    private void requireAlongAxis(Direction direction) {
        if (!canMove(direction)) {
            throw new IllegalArgumentException("Vehicle " + id + " is " + orientation.name().toLowerCase()
                    + " and cannot move " + direction.name().toLowerCase());
        }
    }

    /**
     * Two vehicles are equal when id, position, length and orientation are equal.
     *
     * @param o the other object
     * @return true if equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Vehicle)) {
            return false;
        }
        Vehicle v = (Vehicle) o;
        return id == v.id && length == v.length && position.equals(v.position) && orientation == v.orientation;
    }

    /**
     * Computes a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, position, length, orientation);
    }

    /**
     * Returns a readable description such as {@code A@a3 len=2 HORIZONTAL}.
     *
     * @return the description
     */
    @Override
    public String toString() {
        return id + "@" + position + " len=" + length + " " + orientation;
    }
}
