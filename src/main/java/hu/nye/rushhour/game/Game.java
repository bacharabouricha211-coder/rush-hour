package hu.nye.rushhour.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;

import hu.nye.rushhour.ai.MoveStrategy;
import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Direction;
import hu.nye.rushhour.model.Move;
import hu.nye.rushhour.model.PlayerType;
import hu.nye.rushhour.rules.GameRules;
import hu.nye.rushhour.rules.IllegalMoveException;

/**
 * One match of Two-player Rush Hour between the Human and the Machine.
 *
 * The game keeps the current board, whose turn it is, the move history and the
 * winner. The Human always moves first. A player who has no legal move at all
 * must pass; if both players are blocked the game ends in a draw. Every event is
 * written to the game log.
 */
public class Game {

    /** Logger of this class (game log). */
    private static final Logger LOGGER = Logger.getLogger(Game.class.getName());

    /** How the Machine chooses its moves. */
    private final MoveStrategy machineStrategy;
    /** Readable record of every move and pass, in order. */
    private final List<String> history = new ArrayList<>();
    /** The current board state. */
    private Board board;
    /** The player whose turn it is; the Human starts. */
    private PlayerType currentPlayer = PlayerType.HUMAN;
    /** The winner, or null while the game is running. */
    private PlayerType winner;
    /** True if the game ended because both players were blocked. */
    private boolean draw;

    /**
     * Starts a new game.
     *
     * @param startBoard      the initial board (must contain Hero Cars A and B, both horizontal)
     * @param machineStrategy the strategy the Machine uses to choose its moves
     * @throws IllegalArgumentException if the board is not playable
     */
    public Game(Board startBoard, MoveStrategy machineStrategy) {
        GameRules.validatePlayable(startBoard);
        this.board = startBoard;
        this.machineStrategy = Objects.requireNonNull(machineStrategy, "machineStrategy");
        LOGGER.info(() -> "New game started on " + startBoard.getRows() + "x" + startBoard.getCols()
                + " board with " + startBoard.getVehicles().size() + " vehicles: " + startBoard);
    }

    /**
     * Returns the current board.
     *
     * @return the board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Returns the player whose turn it is.
     *
     * @return the current player
     */
    public PlayerType getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Returns the winner, if the game has been won.
     *
     * @return the winner, or empty while the game is running or after a draw
     */
    public Optional<PlayerType> getWinner() {
        return Optional.ofNullable(winner);
    }

    /**
     * Tells whether the game ended in a draw (both players completely blocked).
     *
     * @return true for a draw
     */
    public boolean isDraw() {
        return draw;
    }

    /**
     * Tells whether the game has ended (win or draw).
     *
     * @return true if no more moves can be made
     */
    public boolean isOver() {
        return winner != null || draw;
    }

    /**
     * Returns the moves made so far, in order, e.g. {@code "1. Human: A right 2"}.
     *
     * @return an unmodifiable list of history lines
     */
    public List<String> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * Lists the legal moves of the player whose turn it is.
     *
     * @return the legal moves (empty if the game is over)
     */
    public List<Move> legalMovesForCurrentPlayer() {
        return isOver() ? Collections.emptyList() : GameRules.legalMoves(board, currentPlayer);
    }

    /**
     * Makes the Human's move.
     *
     * @param vehicleId the vehicle to move
     * @param direction the direction
     * @param steps     the number of cells (a long enough move of Hero Car A to the right exits the board)
     * @return the move that was made
     * @throws IllegalStateException if the game is over or it is not the Human's turn
     * @throws IllegalMoveException  if the move breaks the rules
     */
    public Move playHuman(char vehicleId, Direction direction, int steps) {
        requireTurn(PlayerType.HUMAN);
        Move move = GameRules.resolve(board, PlayerType.HUMAN, vehicleId, direction, steps);
        applyMove(PlayerType.HUMAN, move);
        return move;
    }

    /**
     * Lets the Machine choose and make its move using its strategy.
     *
     * @return the move that was made, or empty if the Machine had to pass
     * @throws IllegalStateException if the game is over or it is not the Machine's turn
     */
    public Optional<Move> playMachine() {
        requireTurn(PlayerType.MACHINE);
        Move move = machineStrategy.chooseMove(board, PlayerType.MACHINE);
        if (move == null) {
            pass();
            return Optional.empty();
        }
        applyMove(PlayerType.MACHINE, move);
        return Optional.of(move);
    }

    /**
     * Makes the current player pass if they have no legal move. If the other player is
     * blocked as well, the game ends in a draw.
     *
     * @return true if the current player had to pass
     */
    public boolean passIfBlocked() {
        if (isOver() || !GameRules.legalMoves(board, currentPlayer).isEmpty()) {
            return false;
        }
        pass();
        return true;
    }

    /**
     * Records a pass for the current player and hands the turn over (or declares a draw).
     */
    private void pass() {
        history.add((history.size() + 1) + ". " + currentPlayer.getDisplayName() + ": pass (no legal move)");
        LOGGER.info(() -> currentPlayer.getDisplayName() + " has no legal move and passes");
        if (GameRules.legalMoves(board, currentPlayer.opponent()).isEmpty()) {
            draw = true;
            LOGGER.info("Both players are blocked: the game ends in a draw");
            return;
        }
        currentPlayer = currentPlayer.opponent();
    }

    /**
     * Applies a legal move, records it, checks for a winner and passes the turn.
     *
     * @param player the moving player
     * @param move   the legal move
     */
    private void applyMove(PlayerType player, Move move) {
        board = GameRules.apply(board, player, move);
        history.add((history.size() + 1) + ". " + player.getDisplayName() + ": " + move);
        LOGGER.info(() -> player.getDisplayName() + " moved " + move);
        if (move.isExit()) {
            winner = player;
            LOGGER.info(() -> "Game over: " + player.getDisplayName() + " wins after " + history.size() + " move(s)");
            return;
        }
        currentPlayer = player.opponent();
    }

    /**
     * Ensures the game is running and it is the given player's turn.
     *
     * @param player the player who wants to move
     * @throws IllegalStateException otherwise
     */
    private void requireTurn(PlayerType player) {
        if (isOver()) {
            throw new IllegalStateException("The game is over");
        }
        if (currentPlayer != player) {
            throw new IllegalStateException("It is the " + currentPlayer.getDisplayName() + "'s turn");
        }
    }
}
