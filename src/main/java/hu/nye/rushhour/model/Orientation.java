package hu.nye.rushhour.model;

/**
 * The fixed axis along which a vehicle can slide.
 * A vehicle's orientation never changes during the game (vehicles cannot rotate).
 */
public enum Orientation {
    /** The vehicle lies in one row and slides left or right. */
    HORIZONTAL,
    /** The vehicle lies in one column and slides up or down. */
    VERTICAL;

    /**
     * Parses an orientation from user or file input.
     * Accepts {@code h}, {@code v}, {@code horizontal}, {@code vertical} (case-insensitive).
     *
     * @param text the text to parse
     * @return the matching orientation
     * @throws IllegalArgumentException if the text is not a known orientation
     */
    public static Orientation parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Orientation is missing");
        }
        switch (text.trim().toLowerCase()) {
            case "h":
            case "horizontal":
                return HORIZONTAL;
            case "v":
            case "vertical":
                return VERTICAL;
            default:
                throw new IllegalArgumentException("Unknown orientation '" + text + "' (use h or v)");
        }
    }
}
