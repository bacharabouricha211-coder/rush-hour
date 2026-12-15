package hu.nye.rushhour.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import org.junit.Before;
import org.junit.Test;

import hu.nye.rushhour.TestBoards;
import hu.nye.rushhour.ai.MoveStrategy;
import hu.nye.rushhour.io.DefaultBoards;
import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.PlayerType;
import hu.nye.rushhour.persistence.InMemoryBoardRepository;
import hu.nye.rushhour.rules.GameRules;

/**
 * Tests of the command interface: commands are typed in and the output is checked.
 */
public class CommandLineInterfaceTest {

    /** Deterministic Machine: always the first legal move. */
    private static final MoveStrategy FIRST_MOVE = (board, player) -> {
        var moves = GameRules.legalMoves(board, player);
        return moves.isEmpty() ? null : moves.get(0);
    };

    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private InMemoryBoardRepository repository;
    private CommandLineInterface cli;

    /** Creates a fresh interface on a small board before each test. */
    @Before
    public void setUp() {
        repository = new InMemoryBoardRepository();
        cli = create(TestBoards.of(
                "AA....",
                "...C..",
                "...CBB"));
    }

    /**
     * Creates an interface with empty input that writes to {@link #buffer}.
     *
     * @param board the starting board
     * @return the interface
     */
    private CommandLineInterface create(Board board) {
        return new CommandLineInterface(new BufferedReader(new StringReader("")),
                new PrintStream(buffer, true, StandardCharsets.UTF_8), board, repository, FIRST_MOVE);
    }

    /**
     * Runs one command and returns what it printed.
     *
     * @param line the command
     * @return the output
     */
    private String run(String line) {
        buffer.reset();
        cli.execute(line);
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /** help lists the commands of the current mode. */
    @Test
    public void helpListsCommands() {
        String out = run("help");
        assertTrue(out.contains("add <id> <cell> <h|v> <length>"));
        assertFalse(out.contains("  move <id>"));
        run("play");
        String gameHelp = run("help");
        assertTrue(gameHelp.contains("move <id> <direction> <steps>"));
        assertFalse(gameHelp.contains("add <id>"));
    }

    /** Unknown commands and wrong argument counts give helpful messages. */
    @Test
    public void badInputIsExplained() {
        assertTrue(run("fly").contains("Unknown command"));
        assertTrue(run("add A").contains("Usage: add <id> <cell> <h|v> <length>"));
        assertEquals("", run("   "));
    }

    /** The editor commands change the board. */
    @Test
    public void editorCommands() {
        run("new 3 5");
        run("add A a1 h 2");
        String out = run("add B d3 h 2");
        assertTrue(out, out.contains("B <=="));
        assertTrue(cli.getCurrentBoard().hasVehicle('B'));
        run("remove b");
        assertFalse(cli.getCurrentBoard().hasVehicle('B'));
        run("clear");
        assertTrue(cli.getCurrentBoard().getVehicles().isEmpty());
        run("default");
        assertEquals(DefaultBoards.standard(), cli.getCurrentBoard());
    }

    /** Invalid editor input is reported as an error, not a crash. */
    @Test
    public void editorErrors() {
        assertTrue(run("add Q c2 h 2").contains("Error: Vehicle Q overlaps vehicle C at d2"));
        assertTrue(run("new x 5").contains("not a valid number"));
        assertTrue(run("add AB a1 h 2").contains("single letter"));
        assertTrue(run("loadfile nothing.xml").startsWith("Error"));
        assertTrue(run("loadfile level.csv").contains("Unsupported"));
    }

    /** Boards are saved to, listed from, loaded from and deleted from the repository. */
    @Test
    public void databaseCommands() {
        assertTrue(run("list").contains("No boards saved"));
        assertTrue(run("save my-board").contains("saved as 'my-board'"));
        assertTrue(run("list").contains("my-board"));
        Board saved = cli.getCurrentBoard();
        run("default");
        assertTrue(run("load my-board").contains("loaded"));
        assertEquals(saved, cli.getCurrentBoard());
        assertTrue(run("load other").contains("no saved board"));
        assertTrue(run("save bad;name").contains("letters, digits"));
        assertTrue(run("delete my-board").contains("deleted"));
        assertTrue(run("delete my-board").contains("no saved board"));
    }

    /** A full game: the Human moves, the Machine answers, the Human wins. */
    @Test
    public void playAndWin() {
        assertTrue(run("play").contains("Turn: Human"));
        assertTrue(cli.isPlaying());
        String out = run("move a right 1");
        assertTrue(out, out.contains("You moved A right 1."));
        assertTrue(out, out.contains("Machine moved"));
        assertEquals(PlayerType.HUMAN, cli.getGame().orElseThrow().getCurrentPlayer());
        String win = run("move A right 6");
        assertTrue(win, win.contains("you WIN"));
        assertFalse(cli.isPlaying());
    }

    /** The Machine can win, and the interface returns to the editor. */
    @Test
    public void machineWins() {
        cli = create(TestBoards.of(
                "BB.CAA",
                "...C..",
                ".DD..."));
        run("play");
        String out = run("move D right 1");
        assertTrue(out, out.contains("The Machine wins"));
        assertFalse(cli.isPlaying());
    }

    /** Illegal moves are explained and do not end the turn. */
    @Test
    public void illegalMoveIsExplained() {
        run("play");
        assertTrue(run("move C left 1").contains("vertical"));
        assertTrue(run("move C up 5").contains("would leave the board"));
        assertTrue(run("move C sideways 1").contains("Unknown direction"));
        assertTrue(run("move C up two").contains("not a valid number"));
        assertEquals(PlayerType.HUMAN, cli.getGame().orElseThrow().getCurrentPlayer());
    }

    /** Editor-only and game-only commands are blocked in the other mode. */
    @Test
    public void modeRestrictions() {
        assertTrue(run("move A right 1").contains("only available during a game"));
        assertTrue(run("moves").contains("only available during a game"));
        run("play");
        assertTrue(run("add D a3 h 2").contains("not available during a game"));
        assertTrue(run("moves").contains("move A right 5   <-- WINNING MOVE"));
        assertTrue(run("history").contains("No moves yet"));
        run("move A right 1");
        assertTrue(run("history").contains("1. Human: A right 1"));
        assertTrue(run("stop").contains("Back in the editor"));
        assertFalse(cli.isPlaying());
    }

    /** A board without Hero Cars cannot be played. */
    @Test
    public void playNeedsHeroes() {
        run("new 3 3");
        assertTrue(run("play").contains("no Hero Car A"));
        assertFalse(cli.isPlaying());
    }

    /** A blocked Human passes automatically when the game starts. */
    @Test
    public void blockedHumanPassesAtStart() {
        cli = create(TestBoards.of("BBAACC"));
        String out = run("play");
        assertTrue(out, out.contains("You have no legal move, so you pass."));
        assertTrue(out, out.contains("The Machine wins"));
    }

    /** run() reads commands until quit and says goodbye. */
    @Test
    public void runLoopUntilQuit() throws IOException {
        CommandLineInterface loop = new CommandLineInterface(
                new BufferedReader(new StringReader("show\nexit\nshow\n")),
                new PrintStream(buffer, true, StandardCharsets.UTF_8), DefaultBoards.standard(), repository,
                FIRST_MOVE);
        loop.run();
        String out = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains("TWO-PLAYER RUSH HOUR"));
        assertTrue(out.trim().endsWith("Goodbye!"));
        assertFalse(loop.isRunning());
    }

    /** run() also ends cleanly at the end of the input. */
    @Test
    public void runLoopEndsAtEndOfInput() throws IOException {
        cli.run();
        assertTrue(buffer.toString(StandardCharsets.UTF_8).trim().endsWith("Goodbye!"));
    }
}
