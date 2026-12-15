package hu.nye.rushhour.io;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import hu.nye.rushhour.model.Board;

/**
 * Chooses the right {@link BoardLoader} for a level file based on its extension.
 */
public final class BoardLoaderFactory {

    /**
     * Utility class, not meant to be instantiated.
     */
    private BoardLoaderFactory() {
    }

    /**
     * Returns the loader for a file name.
     *
     * @param fileName the file name or path (only the extension matters)
     * @return a loader for {@code .txt}, {@code .xml} or {@code .json}
     * @throws IllegalArgumentException for any other extension
     */
    public static BoardLoader forFileName(String fileName) {
        String name = fileName.toLowerCase(Locale.ROOT);
        if (name.endsWith(".txt")) {
            return new TextBoardLoader();
        }
        if (name.endsWith(".xml")) {
            return new XmlBoardLoader();
        }
        if (name.endsWith(".json")) {
            return new JsonBoardLoader();
        }
        throw new IllegalArgumentException("Unsupported level file '" + fileName + "' (use .txt, .xml or .json)");
    }

    /**
     * Loads a board from a file, picking the loader by extension.
     *
     * @param file the level file
     * @return the board
     * @throws IOException              if the file cannot be read or is not a valid board
     * @throws IllegalArgumentException if the extension is not supported
     */
    public static Board load(Path file) throws IOException {
        BoardLoader loader = forFileName(file.getFileName().toString());
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return loader.load(reader);
        }
    }
}
