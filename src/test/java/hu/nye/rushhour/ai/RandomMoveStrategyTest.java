package hu.nye.rushhour.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.junit.Test;

import hu.nye.rushhour.TestBoards;
import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Move;
import hu.nye.rushhour.model.PlayerType;
import hu.nye.rushhour.rules.GameRules;

/**
 * Tests for the Machine's {@link RandomMoveStrategy}.
 */
public class RandomMoveStrategyTest {

    private final Board board = TestBoards.of(
            "AA.C..",
            "...C..",
            "....BB");

    /** The state space contains one distinct board per legal move. */
    @Test
    public void reachableStatesMatchLegalMoves() {
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(1));
        Map<Board, Move> states = strategy.reachableStates(board, PlayerType.MACHINE);
        assertEquals(GameRules.legalMoves(board, PlayerType.MACHINE).size(), states.size());
        for (Map.Entry<Board, Move> e : states.entrySet()) {
            assertEquals(GameRules.apply(board, PlayerType.MACHINE, e.getValue()), e.getKey());
        }
    }

    /** The chosen move is always legal. */
    @Test
    public void chosenMoveIsLegal() {
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(42));
        for (int i = 0; i < 200; i++) {
            Move m = strategy.chooseMove(board, PlayerType.MACHINE);
            assertTrue(GameRules.isLegal(board, PlayerType.MACHINE, m));
        }
    }

    /** With the same seed the choice is reproducible. */
    @Test
    public void sameSeedSameChoice() {
        Move first = new RandomMoveStrategy(new Random(7)).chooseMove(board, PlayerType.MACHINE);
        Move second = new RandomMoveStrategy(new Random(7)).chooseMove(board, PlayerType.MACHINE);
        assertEquals(first, second);
    }

    /** Every state is chosen with (roughly) equal probability. */
    @Test
    public void choiceIsUniform() {
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(2024));
        int stateCount = strategy.reachableStates(board, PlayerType.MACHINE).size();
        int samples = 70_000;
        Map<Move, Integer> counts = new HashMap<>();
        for (int i = 0; i < samples; i++) {
            counts.merge(strategy.chooseMove(board, PlayerType.MACHINE), 1, Integer::sum);
        }
        assertEquals(stateCount, counts.size());
        double expected = (double) samples / stateCount;
        for (int count : counts.values()) {
            assertEquals(expected, count, expected * 0.05);
        }
    }

    /** A completely blocked player gets no move. */
    @Test
    public void blockedPlayerGetsNull() {
        Board jammed = TestBoards.of("AABB", "CCDD");
        assertNull(new RandomMoveStrategy().chooseMove(jammed, PlayerType.MACHINE));
    }
}
