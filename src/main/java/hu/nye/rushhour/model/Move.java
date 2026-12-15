package hu.nye.rushhour.model;

import java.util.Objects;

/**
 * An immutable description of one turn: which vehicle slides, in which direction,
 * and how far.
 *
 * An exit move is the winning move in which a player drives their own
 * Hero Car out of the board through their exit. For an exit move {@code steps} is the
 * number of cells needed for the front of the car to cross the board edge.
 */
public final class Move {

    /** Id of the moved vehicle. */
    private final char vehicleId;
    /** Direction of the slide. */
    private final Direction direction;
    /** Number of cells moved. */
    private final int steps;
    /** True if the Hero Car leaves the board with this move. */
    private final boolean exit;

    /**
     * Creates a move.
     *
     * @param vehicleId id of the vehicle to move
     * @param direction direction of the slide
     * @param steps     number of cells (must be positive)
     * @param exit      true if this move drives the Hero Car out of the board
     * @throws IllegalArgumentException if steps is not positive
     */
    public Move(char vehicleId, Direction direction, int steps, boolean exit) {
        if (steps <= 0) {
            throw new IllegalArgumentException("A move must be at least 1 step, got " + steps);
        }
        this.vehicleId = Character.toUpperCase(vehicleId);
        this.direction = Objects.requireNonNull(direction, "direction");
        this.steps = steps;
        this.exit = exit;
    }

    /**
     * Creates an ordinary (non-exit) move.
     *
     * @param vehicleId id of the vehicle to move
     * @param direction direction of the slide
     * @param steps     number of cells
     * @return the move
     */
    public static Move slide(char vehicleId, Direction direction, int steps) {
        return new Move(vehicleId, direction, steps, false);
    }

    /**
     * Returns the id of the moved vehicle.
     *
     * @return the vehicle id
     */
    public char getVehicleId() {
        return vehicleId;
    }

    /**
     * Returns the direction of the slide.
     *
     * @return the direction
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Returns the number of cells moved.
     *
     * @return the step count
     */
    public int getSteps() {
        return steps;
    }

    /**
     * Tells whether this move drives a Hero Car out of the board (a winning move).
     *
     * @return true for an exit move
     */
    public boolean isExit() {
        return exit;
    }

    /**
     * Compares all fields of two moves.
     *
     * @param o the other object
     * @return true if equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move)) {
            return false;
        }
        Move m = (Move) o;
        return vehicleId == m.vehicleId && steps == m.steps && exit == m.exit && direction == m.direction;
    }

    /**
     * Computes a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, direction, steps, exit);
    }

    /**
     * Returns the move in command syntax, e.g. {@code A right 2} or {@code A right 3 (EXIT)}.
     *
     * @return the readable move
     */
    @Override
    public String toString() {
        return vehicleId + " " + direction.name().toLowerCase() + " " + steps + (exit ? " (EXIT)" : "");
    }
}
