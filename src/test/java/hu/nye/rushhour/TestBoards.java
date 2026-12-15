package hu.nye.rushhour;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;

import hu.nye.rushhour.io.TextBoardLoader;
import hu.nye.rushhour.model.Board;

/**
 * Test helper: builds boards from readable text pictures, one string per row.
 */
public final class TestBoards {

    /**
     * Not meant to be instantiated.
     */
    private TestBoards() {
    }

    /**
     * Builds a board from text rows such as {@code "AA.C.."}.
     *
     * @param rows the rows of the picture
     * @return the board
     */
    public static Board of(String... rows) {
        try {
            return new TextBoardLoader().load(new StringReader(String.join("\n", rows)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
