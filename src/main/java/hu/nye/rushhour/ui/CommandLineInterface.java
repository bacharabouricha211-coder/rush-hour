package hu.nye.rushhour.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

import hu.nye.rushhour.ai.MoveStrategy;
import hu.nye.rushhour.editor.BoardEditor;
import hu.nye.rushhour.game.Game;
import hu.nye.rushhour.io.BoardLoaderFactory;
import hu.nye.rushhour.io.DefaultBoards;
import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Direction;
import hu.nye.rushhour.model.Move;
import hu.nye.rushhour.model.PlayerType;
import hu.nye.rushhour.persistence.BoardRepository;
import hu.nye.rushhour.persistence.DataAccessException;
import hu.nye.rushhour.rules.IllegalMoveException;

/**
 * The text command interface of the program: the board editor and the game in one console.
 *
 * The program has two modes: editor mode (build, load and save boards) and
 * game mode (play the current board against the Machine).
 */
public class CommandLineInterface {

    /** Logger of this class. */
    private static final Logger LOGGER = Logger.getLogger(CommandLineInterface.class.getName());
    /** Allowed characters of a board name. */
    private static final String NAME_PATTERN = "[A-Za-z0-9_-]{1,100}";

    /**
     * The code run by a command.
     */
    @FunctionalInterface
    private interface CommandAction {
        /**
         * Executes the command.
         *
         * @param args the words typed after the command name
         * @throws IOException if a file operation fails
         */
        void execute(List<String> args) throws IOException;
    }

    /**
     * One console command.
     */
    private static final class Command {
        /** What the user types. */
        private final String name;
        /** Argument part of the usage text. */
        private final String arguments;
        /** Help text. */
        private final String description;
        /** Exact number of arguments required. */
        private final int argCount;
        /** True if not allowed during a game. */
        private final boolean editorOnly;
        /** True if only allowed during a game. */
        private final boolean gameOnly;
        /** The code to run. */
        private final CommandAction action;

        /**
         * Creates a command.
         *
         * @param name        what the user types
         * @param arguments   the argument part of the usage text
         * @param description help text
         * @param argCount    exact number of arguments required
         * @param editorOnly  true if the command is not allowed during a game
         * @param gameOnly    true if the command is only allowed during a game
         * @param action      the code to run
         */
        Command(String name, String arguments, String description, int argCount,
                boolean editorOnly, boolean gameOnly, CommandAction action) {
            this.name = name;
            this.arguments = arguments;
            this.description = description;
            this.argCount = argCount;
            this.editorOnly = editorOnly;
            this.gameOnly = gameOnly;
            this.action = action;
        }

        /**
         * Returns the full usage text, e.g. {@code move <id> <direction> <steps>}.
         *
         * @return the usage text
         */
        String usage() {
            return arguments.isEmpty() ? name : name + " " + arguments;
        }
    }

    /** Command input. */
    private final BufferedReader in;
    /** Output for the user. */
    private final PrintStream out;
    /** Storage of saved boards. */
    private final BoardRepository repository;
    /** How the Machine chooses its moves. */
    private final MoveStrategy machineStrategy;
    /** The board editor. */
    private final BoardEditor editor;
    /** The command table: command name to command. */
    private final Map<String, Command> commands = new LinkedHashMap<>();
    /** The running game, or null in editor mode. */
    private Game game;
    /** False once the user quits. */
    private boolean running = true;

    /**
     * Creates the interface.
     *
     * @param in              where commands are read from
     * @param out             where output is written
     * @param startBoard      the board loaded into the editor at start
     * @param repository      where boards are saved
     * @param machineStrategy how the Machine chooses its moves
     */
    public CommandLineInterface(BufferedReader in, PrintStream out, Board startBoard,
                                BoardRepository repository, MoveStrategy machineStrategy) {
        this.in = Objects.requireNonNull(in, "in");
        this.out = Objects.requireNonNull(out, "out");
        this.repository = Objects.requireNonNull(repository, "repository");
        this.machineStrategy = Objects.requireNonNull(machineStrategy, "machineStrategy");
        this.editor = new BoardEditor(startBoard);
        registerCommands();
    }

    /**
     * Registers every command (the "command table").
     */
    private void registerCommands() {
        register(new Command("help", "", "Show this list of commands", 0, false, false, a -> printHelp()));
        register(new Command("show", "", "Show the current board", 0, false, false, a -> showBoard()));
        register(new Command("new", "<rows> <columns>", "Start a new empty board, e.g. new 6 12",
                2, true, false, this::newBoard));
        register(new Command("add", "<id> <cell> <h|v> <length>",
                "Place a vehicle; A = your Hero Car, B = Machine's Hero Car, e.g. add A a3 h 2",
                4, true, false, this::addVehicle));
        register(new Command("remove", "<id>", "Remove a vehicle, e.g. remove C", 1, true, false, this::removeVehicle));
        register(new Command("clear", "", "Remove all vehicles (keeps the size)", 0, true, false, a -> clearBoard()));
        register(new Command("default", "", "Load the built-in default 6x12 board", 0, true, false,
                a -> loadDefault()));
        register(new Command("loadfile", "<path>", "Load a board from a .txt, .xml or .json file",
                1, true, false, this::loadFile));
        register(new Command("save", "<name>", "Save the edited board into the database", 1, true, false,
                this::saveBoard));
        register(new Command("load", "<name>", "Load a saved board from the database", 1, true, false,
                this::loadBoard));
        register(new Command("list", "", "List the boards saved in the database", 0, false, false,
                a -> listBoards()));
        register(new Command("delete", "<name>", "Delete a saved board from the database", 1, true, false,
                this::deleteBoard));
        register(new Command("play", "", "Start a game on the current board (you move first)", 0, true, false,
                a -> startGame()));
        register(new Command("moves", "", "List all your legal moves", 0, false, true, a -> listMoves()));
        register(new Command("move", "<id> <direction> <steps>",
                "Slide a vehicle, e.g. move A right 2 (direction: left/right/up/down or l/r/u/d)",
                3, false, true, this::move));
        register(new Command("history", "", "Show the moves of the current game", 0, false, true,
                a -> showHistory()));
        register(new Command("stop", "", "Give up the current game and return to the editor", 0, false, true,
                a -> stopGame()));
        register(new Command("quit", "", "Exit the program", 0, false, false, a -> quit()));
    }

    /**
     * Adds a command to the command table.
     *
     * @param command the command
     */
    private void register(Command command) {
        commands.put(command.name, command);
    }

    /**
     * Runs the read-execute loop until {@code quit} or the end of input.
     *
     * @throws IOException if reading the input fails
     */
    public void run() throws IOException {
        printWelcome();
        while (running) {
            out.print(isPlaying() ? "game> " : "editor> ");
            out.flush();
            String line = in.readLine();
            if (line == null) {
                break;
            }
            execute(line);
        }
        out.println("Goodbye!");
    }

    /**
     * Parses and executes one input line. Errors are reported to the user, never thrown.
     *
     * @param line the line typed by the user
     */
    public void execute(String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        List<String> words = Arrays.asList(trimmed.split("\\s+"));
        String name = words.get(0).toLowerCase(Locale.ROOT);
        if ("exit".equals(name)) {
            name = "quit";
        }
        Command command = commands.get(name);
        if (command == null) {
            out.println("Unknown command '" + words.get(0) + "'. Type 'help' to see all commands.");
            return;
        }
        List<String> args = words.subList(1, words.size());
        if (args.size() != command.argCount) {
            out.println("Usage: " + command.usage());
            return;
        }
        if (command.editorOnly && isPlaying()) {
            out.println("'" + command.name + "' is not available during a game. Type 'stop' to leave the game.");
            return;
        }
        if (command.gameOnly && !isPlaying()) {
            out.println("'" + command.name + "' is only available during a game. Type 'play' to start one.");
            return;
        }
        try {
            command.action.execute(args);
        } catch (IllegalMoveException | IllegalArgumentException | IllegalStateException e) {
            out.println("Error: " + e.getMessage());
        } catch (IOException e) {
            out.println("Error: " + e.getMessage());
            LOGGER.log(Level.WARNING, "File operation failed", e);
        } catch (DataAccessException e) {
            out.println("Database error: " + e.getMessage());
            LOGGER.log(Level.WARNING, "Database operation failed", e);
        }
    }

    /**
     * Tells whether a game is in progress.
     *
     * @return true in game mode
     */
    public boolean isPlaying() {
        return game != null;
    }

    /**
     * Tells whether the loop is still running (false after {@code quit}).
     *
     * @return true until the user quits
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Returns the board shown to the user: the game board in game mode, otherwise the edited board.
     *
     * @return the current board
     */
    public Board getCurrentBoard() {
        return isPlaying() ? game.getBoard() : editor.getBoard();
    }

    /**
     * Returns the running game.
     *
     * @return the game, or empty in editor mode
     */
    public Optional<Game> getGame() {
        return Optional.ofNullable(game);
    }


    /**
     * {@code new <rows> <columns>}.
     *
     * @param args rows and columns
     */
    private void newBoard(List<String> args) {
        editor.newBoard(parseInt(args.get(0), "rows"), parseInt(args.get(1), "columns"));
        showBoard();
    }

    /**
     * {@code add <id> <cell> <h|v> <length>}.
     *
     * @param args id, cell, orientation and length
     */
    private void addVehicle(List<String> args) {
        editor.addVehicle(parseId(args.get(0)), args.get(1), args.get(2), parseInt(args.get(3), "length"));
        showBoard();
    }

    /**
     * {@code remove <id>}.
     *
     * @param args the id
     */
    private void removeVehicle(List<String> args) {
        editor.removeVehicle(parseId(args.get(0)));
        showBoard();
    }

    /**
     * {@code clear}.
     */
    private void clearBoard() {
        editor.clear();
        showBoard();
    }

    /**
     * {@code default}.
     */
    private void loadDefault() {
        editor.setBoard(DefaultBoards.standard());
        out.println("Default board loaded.");
        showBoard();
    }

    /**
     * {@code loadfile <path>}.
     *
     * @param args the file path
     * @throws IOException if the file cannot be read or is invalid
     */
    private void loadFile(List<String> args) throws IOException {
        Board board = BoardLoaderFactory.load(Path.of(args.get(0)));
        editor.setBoard(board);
        LOGGER.info(() -> "Board loaded from file " + args.get(0));
        out.println("Board loaded from " + args.get(0) + ".");
        showBoard();
    }

    /**
     * {@code save <name>}.
     *
     * @param args the board name
     */
    private void saveBoard(List<String> args) {
        String name = parseName(args.get(0));
        repository.save(name, editor.getBoard());
        out.println("Board saved as '" + name + "'.");
    }

    /**
     * {@code load <name>}.
     *
     * @param args the board name
     */
    private void loadBoard(List<String> args) {
        String name = parseName(args.get(0));
        Optional<Board> board = repository.findByName(name);
        if (board.isEmpty()) {
            out.println("There is no saved board called '" + name + "'. Type 'list' to see the saved boards.");
            return;
        }
        editor.setBoard(board.get());
        out.println("Board '" + name + "' loaded.");
        showBoard();
    }

    /**
     * {@code list}.
     */
    private void listBoards() {
        List<String> names = repository.findAllNames();
        if (names.isEmpty()) {
            out.println("No boards saved yet. Use 'save <name>' to save one.");
            return;
        }
        out.println("Saved boards:");
        names.forEach(n -> out.println("  - " + n));
    }

    /**
     * {@code delete <name>}.
     *
     * @param args the board name
     */
    private void deleteBoard(List<String> args) {
        String name = parseName(args.get(0));
        if (repository.delete(name)) {
            out.println("Board '" + name + "' deleted.");
        } else {
            out.println("There is no saved board called '" + name + "'.");
        }
    }


    /**
     * {@code play}: starts a game on the edited board.
     */
    private void startGame() {
        game = new Game(editor.getBoard(), machineStrategy);
        out.println();
        out.println("=== New game: Human (A) vs Machine (B) ===");
        out.println("Drive Hero Car A out through the RIGHT edge of its row before the Machine drives");
        out.println("Hero Car B out through the LEFT edge. You may move ANY vehicle. You move first.");
        showBoard();
        if (game.passIfBlocked()) {
            out.println("You have no legal move, so you pass.");
            machineTurns();
        }
    }

    /**
     * {@code moves}: lists the Human's legal moves.
     */
    private void listMoves() {
        List<Move> moves = game.legalMovesForCurrentPlayer();
        out.println("Your legal moves (" + moves.size() + "):");
        for (Move m : moves) {
            out.println("  move " + m.getVehicleId() + " " + m.getDirection().name().toLowerCase() + " "
                    + m.getSteps() + (m.isExit() ? "   <-- WINNING MOVE" : ""));
        }
    }

    /**
     * {@code move <id> <direction> <steps>}: the Human's move, followed by the Machine's answer.
     *
     * @param args id, direction and steps
     */
    private void move(List<String> args) {
        Move move = game.playHuman(parseId(args.get(0)), Direction.parse(args.get(1)),
                parseInt(args.get(2), "steps"));
        out.println("You moved " + move + ".");
        if (game.isOver()) {
            finishGame();
            return;
        }
        machineTurns();
    }

    /**
     * Lets the Machine play until it is the Human's turn again (the Human passes
     * automatically if they have no legal move), then shows the board.
     */
    private void machineTurns() {
        while (!game.isOver() && game.getCurrentPlayer() == PlayerType.MACHINE) {
            Optional<Move> machineMove = game.playMachine();
            out.println(machineMove.map(m -> "Machine moved " + m + ".")
                    .orElse("Machine has no legal move and passes."));
            if (!game.isOver() && game.passIfBlocked()) {
                out.println("You have no legal move, so you pass.");
            }
        }
        if (game.isOver()) {
            finishGame();
        } else {
            showBoard();
        }
    }

    /**
     * Announces the result and returns to editor mode.
     */
    private void finishGame() {
        showBoard();
        if (game.isDraw()) {
            out.println("*** Draw: both players are blocked. ***");
        } else if (game.getWinner().orElseThrow() == PlayerType.HUMAN) {
            out.println("*** Congratulations, you WIN! Hero Car A escaped after "
                    + game.getHistory().size() + " move(s) in total. ***");
        } else {
            out.println("*** The Machine wins: Hero Car B escaped. Better luck next time! ***");
        }
        game = null;
        out.println("Back in the editor. Type 'play' to play this board again.");
    }

    /**
     * {@code history}.
     */
    private void showHistory() {
        if (game.getHistory().isEmpty()) {
            out.println("No moves yet.");
        }
        game.getHistory().forEach(out::println);
    }

    /**
     * {@code stop}: abandons the game.
     */
    private void stopGame() {
        LOGGER.info("Game abandoned by the user");
        game = null;
        out.println("Game stopped. Back in the editor.");
    }


    /**
     * {@code quit}.
     */
    private void quit() {
        running = false;
    }

    /**
     * Prints the welcome text and the starting board.
     */
    private void printWelcome() {
        out.println("==============================================");
        out.println("        TWO-PLAYER RUSH HOUR  (Human vs Machine)");
        out.println("==============================================");
        out.println("You are in the board EDITOR. Edit the board or type 'play' to start.");
        out.println("Type 'help' for all commands.");
        showBoard();
    }

    /**
     * {@code help}: prints the commands available in the current mode.
     */
    private void printHelp() {
        out.println(isPlaying() ? "Game commands:" : "Editor commands:");
        for (Command c : commands.values()) {
            boolean available = isPlaying() ? !c.editorOnly : !c.gameOnly;
            if (available) {
                out.printf("  %-30s %s%n", c.usage(), c.description);
            }
        }
        out.println("Cells are written as column letter + row number, e.g. a3.");
    }

    /**
     * {@code show}: prints the current board.
     */
    private void showBoard() {
        out.print(BoardRenderer.render(getCurrentBoard()));
        if (isPlaying() && !game.isOver()) {
            out.println("Turn: " + game.getCurrentPlayer().getDisplayName());
        }
    }


    /**
     * Parses a whole number typed by the user.
     *
     * @param text the text
     * @param what what the number means (for the error message)
     * @return the number
     * @throws IllegalArgumentException if it is not a whole number
     */
    private static int parseInt(String text, String what) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' is not a valid number of " + what);
        }
    }

    /**
     * Parses a one-character vehicle id.
     *
     * @param text the text
     * @return the id
     * @throws IllegalArgumentException if it is not exactly one letter or digit
     */
    private static char parseId(String text) {
        if (text.length() != 1 || !Character.isLetterOrDigit(text.charAt(0))) {
            throw new IllegalArgumentException("A vehicle id is a single letter or digit, got '" + text + "'");
        }
        return Character.toUpperCase(text.charAt(0));
    }

    /**
     * Validates a board name.
     *
     * @param text the name
     * @return the name
     * @throws IllegalArgumentException if it contains invalid characters
     */
    private static String parseName(String text) {
        if (!text.matches(NAME_PATTERN)) {
            throw new IllegalArgumentException("Board names may contain letters, digits, '-' and '_' only");
        }
        return text;
    }
}
