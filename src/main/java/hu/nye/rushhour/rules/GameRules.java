package hu.nye.rushhour.rules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Direction;
import hu.nye.rushhour.model.Move;
import hu.nye.rushhour.model.Orientation;
import hu.nye.rushhour.model.PlayerType;
import hu.nye.rushhour.model.Position;
import hu.nye.rushhour.model.Vehicle;

/**
 * The "business logic" of Two-player Rush Hour: which moves are legal and what a
 * move does to the board.
 *
 * Rules implemented here:
 *
 *   - On their turn a player may move any vehicle: their own Hero Car,
 *     the opponent's Hero Car or a neutral obstacle.
 *   - A vehicle slides only along its own axis, by any number (at least one) of empty
 *     cells, and only if every cell on the way is empty. It cannot jump, overlap,
 *     rotate or leave the grid.
 *   - The single exception: a player may drive their own Hero Car out of the
 *     grid through their own exit (Human: right edge, Machine: left edge),
 *     if the path to the edge is clear. This is the winning (terminal) move.
 *
 * The class is stateless; all methods are pure functions of their arguments.
 */
public final class GameRules {

    /**
     * Utility class, not meant to be instantiated.
     */
    private GameRules() {
    }

    /**
     * Checks that a board can be used to start a game: both Hero Cars exist and are
     * horizontal (their exits are on the left and right edges).
     *
     * @param board the board to check
     * @throws IllegalArgumentException with an explanation if the board is not playable
     */
    public static void validatePlayable(Board board) {
        for (PlayerType player : PlayerType.values()) {
            char hero = player.getHeroId();
            Vehicle car = board.getVehicle(hero).orElseThrow(() -> new IllegalArgumentException(
                    "The board has no Hero Car " + hero + " for the " + player.getDisplayName() + " player"));
            if (car.getOrientation() != Orientation.HORIZONTAL) {
                throw new IllegalArgumentException("Hero Car " + hero
                        + " must be horizontal, because its exit is on the "
                        + player.getExitDirection().name().toLowerCase() + " edge");
            }
        }
    }

    /**
     * Lists every legal move the given player can make on the board.
     * Moves are generated vehicle by vehicle (in id order), direction by direction,
     * from the shortest to the longest slide, so the result is deterministic.
     *
     * @param board  the current board
     * @param player the player whose turn it is
     * @return an unmodifiable list of legal moves (empty if the player is completely blocked)
     */
    public static List<Move> legalMoves(Board board, PlayerType player) {
        List<Move> moves = new ArrayList<>();
        for (Vehicle vehicle : board.getVehicles()) {
            for (Direction direction : Direction.values()) {
                if (vehicle.canMove(direction)) {
                    addSlides(board, player, vehicle, direction, moves);
                }
            }
        }
        return Collections.unmodifiableList(moves);
    }

    /**
     * Adds all slides of one vehicle in one direction to the list, plus the exit move
     * if the vehicle is the player's Hero Car heading to the player's exit with a clear path.
     *
     * @param board     the current board
     * @param player    the player to move
     * @param vehicle   the vehicle to slide
     * @param direction the direction of the slide
     * @param moves     the list to add the moves to
     */
    private static void addSlides(Board board, PlayerType player, Vehicle vehicle, Direction direction,
                                  List<Move> moves) {
        Position front = vehicle.frontCell(direction);
        int steps = 1;
        Position next = front.step(direction, steps);
        while (board.isEmpty(next)) {
            moves.add(Move.slide(vehicle.getId(), direction, steps));
            steps++;
            next = front.step(direction, steps);
        }
        boolean reachedEdge = !board.isInside(next);
        if (reachedEdge && isOwnExit(player, vehicle, direction)) {
            moves.add(new Move(vehicle.getId(), direction, steps, true));
        }
    }

    /**
     * Tells whether driving this vehicle in this direction leads through the player's own exit.
     *
     * @param player    the moving player
     * @param vehicle   the vehicle
     * @param direction the direction
     * @return true if the vehicle is the player's Hero Car and the direction is the player's exit
     */
    private static boolean isOwnExit(PlayerType player, Vehicle vehicle, Direction direction) {
        return vehicle.getId() == player.getHeroId() && direction == player.getExitDirection();
    }

    /**
     * Tells whether a move is legal for the player on the board.
     *
     * @param board  the current board
     * @param player the moving player
     * @param move   the move to check
     * @return true if the move is in {@link #legalMoves(Board, PlayerType)}
     */
    public static boolean isLegal(Board board, PlayerType player, Move move) {
        return legalMoves(board, player).contains(move);
    }

    /**
     * Applies a legal move and returns the resulting board. An exit move removes the
     * Hero Car from the board (it has left the grid).
     *
     * @param board  the current board
     * @param player the moving player
     * @param move   the move to apply
     * @return the new board
     * @throws IllegalMoveException if the move is not legal
     */
    public static Board apply(Board board, PlayerType player, Move move) {
        if (!isLegal(board, player, move)) {
            throw new IllegalMoveException("Move " + move + " is not legal for the " + player.getDisplayName());
        }
        if (move.isExit()) {
            return board.withoutVehicle(move.getVehicleId());
        }
        return board.withVehicleMoved(move.getVehicleId(), move.getDirection(), move.getSteps());
    }

    /**
     * Turns what the user typed into a legal move, or explains precisely why it is not legal.
     *
     * If the user asks their Hero Car to go at least as far as the board edge in the
     * direction of their exit (and the path is clear), the request is interpreted as the
     * winning exit move.
     *
     * @param board     the current board
     * @param player    the moving player
     * @param vehicleId the requested vehicle
     * @param direction the requested direction
     * @param steps     the requested number of cells
     * @return the legal move
     * @throws IllegalMoveException with a user-friendly reason if the request is not legal
     */
    public static Move resolve(Board board, PlayerType player, char vehicleId, Direction direction, int steps) {
        char id = Character.toUpperCase(vehicleId);
        Vehicle vehicle = board.getVehicle(id)
                .orElseThrow(() -> new IllegalMoveException("There is no vehicle " + id + " on the board"));
        if (!vehicle.canMove(direction)) {
            throw new IllegalMoveException("Vehicle " + id + " is " + vehicle.getOrientation().name().toLowerCase()
                    + ", so it cannot move " + direction.name().toLowerCase());
        }
        if (steps <= 0) {
            throw new IllegalMoveException("The number of steps must be at least 1");
        }
        List<Move> legal = legalMoves(board, player);
        Move slide = Move.slide(id, direction, steps);
        if (legal.contains(slide)) {
            return slide;
        }
        Optional<Move> exit = legal.stream()
                .filter(m -> m.isExit() && m.getVehicleId() == id && m.getDirection() == direction)
                .findFirst();
        if (exit.isPresent() && steps >= exit.get().getSteps()) {
            return exit.get();
        }
        throw new IllegalMoveException(explainBlocked(board, player, vehicle, direction, steps));
    }

    /**
     * Builds the explanation for a slide that is too long or blocked.
     *
     * @param board     the current board
     * @param player    the moving player
     * @param vehicle   the vehicle
     * @param direction the direction
     * @param steps     the requested number of cells
     * @return a user-friendly message
     */
    private static String explainBlocked(Board board, PlayerType player, Vehicle vehicle, Direction direction,
                                         int steps) {
        Position front = vehicle.frontCell(direction);
        for (int i = 1; i <= steps; i++) {
            Position cell = front.step(direction, i);
            if (!board.isInside(cell)) {
                if (vehicle.getId() == player.getHeroId()) {
                    return "Hero Car " + vehicle.getId() + " can only leave the board through your exit on the "
                            + player.getExitDirection().name().toLowerCase() + " edge";
                }
                if (vehicle.getId() == player.opponent().getHeroId()) {
                    return "You cannot drive your opponent's Hero Car " + vehicle.getId() + " off the board";
                }
                return "Vehicle " + vehicle.getId() + " would leave the board" + maxStepsHint(i - 1, direction);
            }
            Optional<Vehicle> blocker = board.vehicleAt(cell);
            if (blocker.isPresent()) {
                return "Vehicle " + vehicle.getId() + " is blocked by vehicle " + blocker.get().getId()
                        + " at " + cell + maxStepsHint(i - 1, direction);
            }
        }
        return "Move " + vehicle.getId() + " " + direction.name().toLowerCase() + " " + steps + " is not legal";
    }

    /**
     * Builds the hint telling how far a vehicle could actually move.
     *
     * @param maxSteps  the number of free cells before the obstacle or edge
     * @param direction the direction of the slide
     * @return a hint such as {@code " (it can move at most 2 step(s) right)"}
     */
    private static String maxStepsHint(int maxSteps, Direction direction) {
        String dir = direction.name().toLowerCase();
        return maxSteps == 0
                ? " (it cannot move " + dir + " at all)"
                : " (it can move at most " + maxSteps + " step(s) " + dir + ")";
    }
}
