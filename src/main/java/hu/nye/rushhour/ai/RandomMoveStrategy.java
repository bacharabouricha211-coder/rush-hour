package hu.nye.rushhour.ai;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Move;
import hu.nye.rushhour.model.PlayerType;
import hu.nye.rushhour.rules.GameRules;

/**
 * The machine opponent of this semester.
 *
 * It generates the state space of all valid boards reachable in one turn
 * (one board per legal move, duplicates removed) and picks one of those states
 * at random with uniform probability. The move leading to that state is returned.
 */
public class RandomMoveStrategy implements MoveStrategy {

    /** Source of randomness for the uniform choice. */
    private final Random random;

    /**
     * Creates the strategy with a fresh random generator.
     */
    public RandomMoveStrategy() {
        this(new Random());
    }

    /**
     * Creates the strategy with a given random generator. Tests pass a seeded
     * {@link Random} to make the choice reproducible.
     *
     * @param random the random generator to use
     */
    public RandomMoveStrategy(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Builds the one-turn state space: every distinct board reachable by one legal move,
     * mapped to the move that produces it.
     *
     * @param board  the current board
     * @param player the moving player
     * @return an insertion-ordered map from reachable state to the move producing it
     */
    public Map<Board, Move> reachableStates(Board board, PlayerType player) {
        Map<Board, Move> states = new LinkedHashMap<>();
        for (Move move : GameRules.legalMoves(board, player)) {
            states.putIfAbsent(GameRules.apply(board, player, move), move);
        }
        return states;
    }

    /**
     * Picks one reachable state uniformly at random and returns its move.
     *
     * @param board  the current board
     * @param player the moving player
     * @return the chosen move, or {@code null} if no state is reachable
     */
    @Override
    public Move chooseMove(Board board, PlayerType player) {
        List<Move> moves = new ArrayList<>(reachableStates(board, player).values());
        if (moves.isEmpty()) {
            return null;
        }
        return moves.get(random.nextInt(moves.size()));
    }
}
