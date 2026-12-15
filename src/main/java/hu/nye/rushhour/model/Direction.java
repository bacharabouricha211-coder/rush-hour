package hu.nye.rushhour.model;

/**
 * One of the four directions in which a vehicle can slide.
 * Each direction knows its row/column delta and the orientation a vehicle
 * must have to move that way.
 */
public enum Direction {
    /** Towards column a (decreasing column index). */
    LEFT(0, -1, Orientation.HORIZONTAL),
    /** Towards the last column (increasing column index). */
    RIGHT(0, 1, Orientation.HORIZONTAL),
    /** Towards row 1 (decreasing row index). */
    UP(-1, 0, Orientation.VERTICAL),
    /** Towards the last row (increasing row index). */
    DOWN(1, 0, Orientation.VERTICAL);

    /** Row change of one step. */
    private final int rowDelta;
    /** Column change of one step. */
    private final int colDelta;
    /** Orientation a vehicle needs to move this way. */
    private final Orientation axis;

    /**
     * Creates a direction constant.
     *
     * @param rowDelta change of the row index for one step
     * @param colDelta change of the column index for one step
     * @param axis     orientation a vehicle needs to move in this direction
     */
    Direction(int rowDelta, int colDelta, Orientation axis) {
        this.rowDelta = rowDelta;
        this.colDelta = colDelta;
        this.axis = axis;
    }

    /**
     * Returns the row change of one step.
     *
     * @return -1, 0 or 1
     */
    public int getRowDelta() {
        return rowDelta;
    }

    /**
     * Returns the column change of one step.
     *
     * @return -1, 0 or 1
     */
    public int getColDelta() {
        return colDelta;
    }

    /**
     * Returns the orientation a vehicle needs to slide in this direction.
     *
     * @return the axis of this direction
     */
    public Orientation getAxis() {
        return axis;
    }

    /**
     * Parses a direction from user input. Accepts the full name or its first letter
     * ({@code l}, {@code r}, {@code u}, {@code d}), case-insensitive.
     *
     * @param text the text to parse
     * @return the matching direction
     * @throws IllegalArgumentException if the text is not a known direction
     */
    public static Direction parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Direction is missing");
        }
        switch (text.trim().toLowerCase()) {
            case "l":
            case "left":
                return LEFT;
            case "r":
            case "right":
                return RIGHT;
            case "u":
            case "up":
                return UP;
            case "d":
            case "down":
                return DOWN;
            default:
                throw new IllegalArgumentException(
                        "Unknown direction '" + text + "' (use left, right, up or down)");
        }
    }
}
