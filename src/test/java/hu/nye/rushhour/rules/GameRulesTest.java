package hu.nye.rushhour.rules;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import hu.nye.rushhour.TestBoards;
import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Direction;
import hu.nye.rushhour.model.Move;
import hu.nye.rushhour.model.PlayerType;
import hu.nye.rushhour.model.Position;

/**
 * Exhaustive tests of the game's business logic in {@link GameRules}.
 */
public class GameRulesTest {

    /**
     */
    private final Board board = TestBoards.of(
            "AA.C..",
            "...C..",
            "....BB");

    /** Every legal Human move on the sample board, in generation order. */
    @Test
    public void legalMovesForHumanAreComplete() {
        List<Move> expected = Arrays.asList(
                Move.slide('A', Direction.RIGHT, 1),
                Move.slide('B', Direction.LEFT, 1),
                Move.slide('B', Direction.LEFT, 2),
                Move.slide('B', Direction.LEFT, 3),
                Move.slide('B', Direction.LEFT, 4),
                Move.slide('C', Direction.DOWN, 1));
        assertEquals(expected, GameRules.legalMoves(board, PlayerType.HUMAN));
    }

    /** The Machine additionally gets the winning exit move for its own Hero Car B. */
    @Test
    public void legalMovesForMachineIncludeOwnExit() {
        List<Move> moves = GameRules.legalMoves(board, PlayerType.MACHINE);
        assertEquals(7, moves.size());
        assertTrue(moves.contains(new Move('B', Direction.LEFT, 5, true)));
    }

    /** A player can never drive the opponent's Hero Car out. */
    @Test
    public void opponentHeroCannotExit() {
        assertTrue(GameRules.legalMoves(board, PlayerType.HUMAN).stream().noneMatch(Move::isExit));
    }

    /** The Hero Car cannot exit while the path to the edge is blocked. */
    @Test
    public void blockedHeroHasNoExitMove() {
        assertFalse(GameRules.legalMoves(board, PlayerType.HUMAN).stream()
                .anyMatch(m -> m.getVehicleId() == 'A' && m.isExit()));
    }

    /** With a clear row the Human can slide A any distance or drive it out. */
    @Test
    public void clearPathAllowsLongSlidesAndExit() {
        Board open = TestBoards.of(
                "AA....",
                "...C..",
                "...CBB");
        List<Move> moves = GameRules.legalMoves(open, PlayerType.HUMAN);
        for (int steps = 1; steps <= 4; steps++) {
            assertTrue(moves.contains(Move.slide('A', Direction.RIGHT, steps)));
        }
        assertTrue(moves.contains(new Move('A', Direction.RIGHT, 5, true)));
    }

    /** A Hero Car cannot leave through the wrong edge. */
    @Test
    public void heroCannotLeaveThroughWrongEdge() {
        Board b = TestBoards.of(
                "..AA..",
                "BB....");
        List<Move> human = GameRules.legalMoves(b, PlayerType.HUMAN);
        assertTrue(human.contains(Move.slide('A', Direction.LEFT, 2)));
        assertFalse(human.contains(new Move('A', Direction.LEFT, 3, true)));
        assertTrue(human.contains(new Move('A', Direction.RIGHT, 3, true)));
        assertTrue(GameRules.legalMoves(b, PlayerType.MACHINE).contains(new Move('B', Direction.LEFT, 1, true)));
    }

    /** Vehicles cannot jump over other vehicles. */
    @Test
    public void vehiclesCannotJump() {
        Board b = TestBoards.of(
                "AA.CC.",
                ".....D",
                "BB...D");
        assertFalse(GameRules.isLegal(b, PlayerType.HUMAN, Move.slide('A', Direction.RIGHT, 4)));
        assertTrue(GameRules.isLegal(b, PlayerType.HUMAN, Move.slide('A', Direction.RIGHT, 1)));
    }

    /** Vehicles only move along their axis. */
    @Test
    public void vehiclesCannotMoveAcrossAxis() {
        assertTrue(GameRules.legalMoves(board, PlayerType.HUMAN).stream()
                .noneMatch(m -> m.getVehicleId() == 'C' && m.getDirection().getAxis()
                        != hu.nye.rushhour.model.Orientation.VERTICAL));
    }

    /** Applying a slide moves the vehicle on a new board. */
    @Test
    public void applySlide() {
        Board after = GameRules.apply(board, PlayerType.HUMAN, Move.slide('C', Direction.DOWN, 1));
        assertTrue(after.isEmpty(Position.parse("d1")));
        assertEquals('C', after.vehicleAt(Position.parse("d3")).orElseThrow().getId());
        assertEquals('C', board.vehicleAt(Position.parse("d1")).orElseThrow().getId());
    }

    /** Applying the exit move removes the Hero Car from the board. */
    @Test
    public void applyExitRemovesHero() {
        Board after = GameRules.apply(board, PlayerType.MACHINE, new Move('B', Direction.LEFT, 5, true));
        assertFalse(after.hasVehicle('B'));
    }

    /** Applying an illegal move throws. */
    @Test(expected = IllegalMoveException.class)
    public void applyIllegalMoveThrows() {
        GameRules.apply(board, PlayerType.HUMAN, Move.slide('A', Direction.RIGHT, 2));
    }

    /** The opponent's Hero Car may be moved (but not out). */
    @Test
    public void humanMayMoveOpponentsHero() {
        assertTrue(GameRules.isLegal(board, PlayerType.HUMAN, Move.slide('B', Direction.LEFT, 4)));
    }

    /** resolve() returns an ordinary slide when the request is legal. */
    @Test
    public void resolveOrdinarySlide() {
        assertEquals(Move.slide('B', Direction.LEFT, 2),
                GameRules.resolve(board, PlayerType.HUMAN, 'b', Direction.LEFT, 2));
    }

    /** resolve() turns a long enough Hero Car request towards the exit into the exit move. */
    @Test
    public void resolveTurnsOvershootIntoExit() {
        Move exit = new Move('B', Direction.LEFT, 5, true);
        assertEquals(exit, GameRules.resolve(board, PlayerType.MACHINE, 'B', Direction.LEFT, 5));
        assertEquals(exit, GameRules.resolve(board, PlayerType.MACHINE, 'B', Direction.LEFT, 99));
    }

    /** resolve() explains a blocked path. */
    @Test
    public void resolveExplainsBlocker() {
        IllegalMoveException e = assertThrows(IllegalMoveException.class,
                () -> GameRules.resolve(board, PlayerType.HUMAN, 'A', Direction.RIGHT, 3));
        assertTrue(e.getMessage(), e.getMessage().contains("blocked by vehicle C at d1"));
        assertTrue(e.getMessage(), e.getMessage().contains("at most 1 step"));
    }

    /** resolve() explains a slide off the board for a neutral vehicle. */
    @Test
    public void resolveExplainsEdge() {
        IllegalMoveException e = assertThrows(IllegalMoveException.class,
                () -> GameRules.resolve(board, PlayerType.HUMAN, 'C', Direction.UP, 1));
        assertTrue(e.getMessage(), e.getMessage().contains("would leave the board"));
        assertTrue(e.getMessage(), e.getMessage().contains("cannot move up at all"));
    }

    /** resolve() explains that the opponent's Hero Car cannot be driven out. */
    @Test
    public void resolveExplainsOpponentHeroExit() {
        IllegalMoveException e = assertThrows(IllegalMoveException.class,
                () -> GameRules.resolve(board, PlayerType.HUMAN, 'B', Direction.LEFT, 5));
        assertTrue(e.getMessage(), e.getMessage().contains("opponent's Hero Car"));
    }

    /** resolve() explains that the own Hero Car can only use its own exit. */
    @Test
    public void resolveExplainsWrongExit() {
        IllegalMoveException e = assertThrows(IllegalMoveException.class,
                () -> GameRules.resolve(board, PlayerType.HUMAN, 'A', Direction.LEFT, 1));
        assertTrue(e.getMessage(), e.getMessage().contains("only leave the board through your exit"));
    }

    /** resolve() rejects unknown vehicles, wrong axes and non-positive steps. */
    @Test
    public void resolveRejectsBadRequests() {
        assertThrows(IllegalMoveException.class,
                () -> GameRules.resolve(board, PlayerType.HUMAN, 'Z', Direction.LEFT, 1));
        IllegalMoveException axis = assertThrows(IllegalMoveException.class,
                () -> GameRules.resolve(board, PlayerType.HUMAN, 'C', Direction.LEFT, 1));
        assertTrue(axis.getMessage().contains("vertical"));
        assertThrows(IllegalMoveException.class,
                () -> GameRules.resolve(board, PlayerType.HUMAN, 'A', Direction.RIGHT, 0));
    }

    /** A board needs both Hero Cars to be playable. */
    @Test
    public void validatePlayableRequiresBothHeroes() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> GameRules.validatePlayable(TestBoards.of("AA..", "....")));
        assertTrue(e.getMessage().contains("Hero Car B"));
    }

    /** Hero Cars must be horizontal because the exits are on the left and right edges. */
    @Test
    public void validatePlayableRequiresHorizontalHeroes() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> GameRules.validatePlayable(TestBoards.of("AAB.", "..B.")));
        assertTrue(e.getMessage().contains("must be horizontal"));
    }

    /** A valid board passes the check. */
    @Test
    public void validatePlayableAcceptsValidBoard() {
        GameRules.validatePlayable(board);
    }

    /** A completely blocked player has no legal moves. */
    @Test
    public void fullyBlockedBoardHasNoMoves() {
        Board jammed = TestBoards.of(
                "AABB",
                "CCDD");
        assertTrue(GameRules.legalMoves(jammed, PlayerType.HUMAN).isEmpty());
    }
}
