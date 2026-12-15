package hu.nye.rushhour.io;

import java.io.IOException;
import java.io.Reader;

import hu.nye.rushhour.model.Board;

/**
 * Reads a board (level data) from a character stream.
 * There is one implementation per supported file format (.txt, .xml, .json);
 * {@link BoardLoaderFactory} picks the right one from the file extension.
 */
public interface BoardLoader {

    /**
     * Reads and validates a board.
     *
     * @param reader the source of the level data
     * @return the loaded board
     * @throws BoardFormatException if the content is not a valid board
     * @throws IOException          if reading fails
     */
    Board load(Reader reader) throws IOException;
}
