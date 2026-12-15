package hu.nye.rushhour.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Optional;
import java.util.Random;

import org.junit.Test;

import hu.nye.rushhour.TestBoards;
import hu.nye.rushhour.ai.MoveStrategy;
import hu.nye.rushhour.ai.RandomMoveStrategy;
import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Direction;
import hu.nye.rushhour.model.Move;
import hu.nye.rushhour.model.PlayerType;
import hu.nye.rushhour.rules.GameRules;
import hu.nye.rushhour.rules.IllegalMoveException;

/**
 * Tests for the turn handling and winning condition in {@link Game}.
 */
public class GameTest {

    /** A strategy that always takes the Machine's first legal move (deterministic). */
    private static final MoveStrategy FIRST_MOVE = (board, player) -> {
        var moves = GameRules.legalMoves(board, player);
        return moves.isEmpty() ? null : moves.get(0);
    };

    private final Board board = TestBoards.of(
            "AA....",
            "...C..",
            "...CBB");

    /** The Human moves first. */
    @Test
    public void humanMovesFirst() {
        Game game = new Game(board, FIRST_MOVE);
        assertEquals(PlayerType.HUMAN, game.getCurrentPlayer());
        assertFalse(game.isOver());
        assertTrue(game.getWinner().isEmpty());
    }

    /** Turns alternate between the players and are recorded in the history. */
    @Test
    public void turnsAlternate() {
        Game game = new Game(board, FIRST_MOVE);
        game.playHuman('A', Direction.RIGHT, 1);
        assertEquals(PlayerType.MACHINE, game.getCurrentPlayer());
        Optional<Move> machine = game.playMachine();
        assertTrue(machine.isPresent());
        assertEquals(PlayerType.HUMAN, game.getCurrentPlayer());
        assertEquals(2, game.getHistory().size());
        assertEquals("1. Human: A right 1", game.getHistory().get(0));
    }

    /** Driving Hero Car A out wins the game for the Human. */
    @Test
    public void humanWinsByExiting() {
        Game game = new Game(board, FIRST_MOVE);
        Move move = game.playHuman('A', Direction.RIGHT, 10);
        assertTrue(move.isExit());
        assertTrue(game.isOver());
        assertEquals(PlayerType.HUMAN, game.getWinner().orElseThrow());
        assertFalse(game.getBoard().hasVehicle('A'));
        assertTrue(game.legalMovesForCurrentPlayer().isEmpty());
    }

    /** The Machine wins when its strategy drives Hero Car B out. */
    @Test
    public void machineWinsByExiting() {
        MoveStrategy exitIfPossible = (b, p) -> GameRules.legalMoves(b, p).stream()
                .filter(Move::isExit).findFirst().orElse(GameRules.legalMoves(b, p).get(0));
        Board open = TestBoards.of(
                "AA.C..",
                "...C..",
                "....BB");
        Game game = new Game(open, exitIfPossible);
        game.playHuman('A', Direction.RIGHT, 1);
        Move machine = game.playMachine().orElseThrow();
        assertTrue(machine.isExit());
        assertEquals(PlayerType.MACHINE, game.getWinner().orElseThrow());
    }

    /** The Human cannot move twice in a row. */
    @Test
    public void humanCannotMoveOutOfTurn() {
        Game game = new Game(board, FIRST_MOVE);
        game.playHuman('A', Direction.RIGHT, 1);
        assertThrows(IllegalStateException.class, () -> game.playHuman('A', Direction.RIGHT, 1));
    }

    /** The Machine cannot move before the Human. */
    @Test
    public void machineCannotMoveOutOfTurn() {
        Game game = new Game(board, FIRST_MOVE);
        assertThrows(IllegalStateException.class, game::playMachine);
    }

    /** Nobody can move after the game is over. */
    @Test
    public void noMovesAfterGameOver() {
        Game game = new Game(board, FIRST_MOVE);
        game.playHuman('A', Direction.RIGHT, 5);
        assertThrows(IllegalStateException.class, game::playMachine);
        assertThrows(IllegalStateException.class, () -> game.playHuman('C', Direction.UP, 1));
    }

    /** An illegal move is rejected and does not change the game. */
    @Test
    public void illegalMoveDoesNotChangeState() {
        Game game = new Game(board, FIRST_MOVE);
        assertThrows(IllegalMoveException.class, () -> game.playHuman('C', Direction.UP, 3));
        assertEquals(board, game.getBoard());
        assertEquals(PlayerType.HUMAN, game.getCurrentPlayer());
        assertTrue(game.getHistory().isEmpty());
    }

    /** A board without both Hero Cars cannot be played. */
    @Test(expected = IllegalArgumentException.class)
    public void unplayableBoardIsRejected() {
        new Game(TestBoards.of("AA..", "...."), FIRST_MOVE);
    }

    /** A blocked player passes; if both are blocked the game is a draw. */
    @Test
    public void bothBlockedIsDraw() {
        Game game = new Game(TestBoards.of("AABB", "CCDD"), FIRST_MOVE);
        assertTrue(game.passIfBlocked());
        assertTrue(game.isDraw());
        assertTrue(game.isOver());
        assertTrue(game.getWinner().isEmpty());
        assertFalse(game.passIfBlocked());
    }

    /** A blocked Human passes and the turn goes to the Machine. */
    @Test
    public void blockedHumanPasses() {
        Board b = TestBoards.of(
                "BBAACC");
        Game game = new Game(b, FIRST_MOVE);
        assertTrue(game.passIfBlocked());
        assertEquals(PlayerType.MACHINE, game.getCurrentPlayer());
        assertFalse(game.isDraw());
        assertTrue(game.playMachine().orElseThrow().isExit());
    }

    /** A Human who is not blocked does not pass. */
    @Test
    public void unblockedHumanDoesNotPass() {
        Game game = new Game(board, FIRST_MOVE);
        assertFalse(game.passIfBlocked());
    }

    /** A random game always ends with a winner or a draw and only legal moves. */
    @Test
    public void randomSelfPlayAlwaysTerminatesLegally() {
        RandomMoveStrategy human = new RandomMoveStrategy(new Random(5));
        for (int round = 0; round < 50; round++) {
            Game game = new Game(board, new RandomMoveStrategy(new Random(round)));
            int turns = 0;
            while (!game.isOver() && turns < 10_000) {
                if (game.passIfBlocked()) {
                    continue;
                }
                if (game.getCurrentPlayer() == PlayerType.HUMAN) {
                    Move m = human.chooseMove(game.getBoard(), PlayerType.HUMAN);
                    game.playHuman(m.getVehicleId(), m.getDirection(), m.getSteps());
                } else {
                    game.playMachine();
                }
                turns++;
            }
            assertTrue("game " + round + " did not finish", game.isOver());
        }
    }
}
