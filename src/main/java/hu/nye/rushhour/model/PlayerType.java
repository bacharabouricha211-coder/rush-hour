package hu.nye.rushhour.model;

/**
 * The two players of Two-player Rush Hour.
 *
 * Each player owns one Hero Car and one exit. The Human controls Hero Car
 * {@code A} and must drive it out through the right edge of its row; the Machine
 * controls Hero Car {@code B} and must drive it out through the left edge of its row.
 */
public enum PlayerType {
    /** The human user; moves first. */
    HUMAN('A', Direction.RIGHT, "Human"),
    /** The computer opponent. */
    MACHINE('B', Direction.LEFT, "Machine");

    /** Id of this player's Hero Car. */
    private final char heroId;
    /** Direction of this player's exit. */
    private final Direction exitDirection;
    /** Name shown to the user. */
    private final String displayName;

    /**
     * Creates a player constant.
     *
     * @param heroId        id of this player's Hero Car
     * @param exitDirection direction through which the Hero Car leaves the board
     * @param displayName   name shown to the user
     */
    PlayerType(char heroId, Direction exitDirection, String displayName) {
        this.heroId = heroId;
        this.exitDirection = exitDirection;
        this.displayName = displayName;
    }

    /**
     * Returns the id of this player's Hero Car.
     *
     * @return {@code A} for the Human, {@code B} for the Machine
     */
    public char getHeroId() {
        return heroId;
    }

    /**
     * Returns the direction of this player's exit.
     *
     * @return {@link Direction#RIGHT} for the Human, {@link Direction#LEFT} for the Machine
     */
    public Direction getExitDirection() {
        return exitDirection;
    }

    /**
     * Returns the name shown to the user.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the other player.
     *
     * @return the opponent of this player
     */
    public PlayerType opponent() {
        return this == HUMAN ? MACHINE : HUMAN;
    }
}
