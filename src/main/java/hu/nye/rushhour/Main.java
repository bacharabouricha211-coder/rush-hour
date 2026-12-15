package hu.nye.rushhour;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;

import hu.nye.rushhour.ai.RandomMoveStrategy;
import hu.nye.rushhour.io.BoardLoaderFactory;
import hu.nye.rushhour.io.DefaultBoards;
import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.persistence.BoardRepository;
import hu.nye.rushhour.persistence.DataAccessException;
import hu.nye.rushhour.persistence.InMemoryBoardRepository;
import hu.nye.rushhour.persistence.JdbcBoardRepository;
import hu.nye.rushhour.ui.CommandLineInterface;

/**
 * Entry point of the Two-player Rush Hour program.
 *
 * Usage: {@code java -jar rush-hour.jar [level-file]}. If a valid {@code .txt},
 * {@code .xml} or {@code .json} level file is given it is loaded into the editor,
 * otherwise the hard-coded default board is used.
 */
public final class Main {

    /** Logger of this class. */
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    /**
     * Not meant to be instantiated.
     */
    private Main() {
    }

    /**
     * Starts the program.
     *
     * @param args optional path of a level file
     * @throws IOException if the console cannot be read
     */
    public static void main(String[] args) throws IOException {
        configureLogging();
        LOGGER.info("Program started");
        Board startBoard = loadStartBoard(args);
        BoardRepository repository = openRepository();
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        new CommandLineInterface(console, System.out, startBoard, repository, new RandomMoveStrategy()).run();
        LOGGER.info("Program finished");
    }

    /**
     * Loads {@code logging.properties} from the classpath. Log messages go to
     * {@code logs/rushhour.log}; nothing is printed to the console.
     */
    private static void configureLogging() {
        try {
            Files.createDirectories(Path.of("logs"));
            try (InputStream config = Main.class.getResourceAsStream("/logging.properties")) {
                if (config != null) {
                    LogManager.getLogManager().readConfiguration(config);
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: logging could not be configured: " + e.getMessage());
        }
    }

    /**
     * Chooses the starting board: the level file from the command line if it is valid,
     * otherwise the default board.
     *
     * @param args the command-line arguments
     * @return the starting board
     */
    static Board loadStartBoard(String[] args) {
        if (args.length > 0) {
            try {
                Board board = BoardLoaderFactory.load(Path.of(args[0]));
                LOGGER.info(() -> "Level loaded from " + args[0]);
                return board;
            } catch (IOException | IllegalArgumentException e) {
                System.out.println("Could not load level file '" + args[0] + "': " + e.getMessage());
                System.out.println("Using the default board instead.");
                LOGGER.log(Level.WARNING, "Invalid level file " + args[0], e);
            }
        }
        return DefaultBoards.standard();
    }

    /**
     * Opens the SQL database; falls back to an in-memory store if that is impossible.
     *
     * @return the repository to use
     */
    private static BoardRepository openRepository() {
        try {
            return new JdbcBoardRepository();
        } catch (DataAccessException e) {
            System.out.println("Warning: the database could not be opened (" + e.getMessage()
                    + "). Saved boards will be lost when the program ends.");
            LOGGER.log(Level.WARNING, "Database unavailable", e);
            return new InMemoryBoardRepository();
        }
    }
}
