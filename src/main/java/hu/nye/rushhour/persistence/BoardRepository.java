package hu.nye.rushhour.persistence;

import java.util.List;
import java.util.Optional;

import hu.nye.rushhour.model.Board;

/**
 * Stores and retrieves boards by name.
 */
public interface BoardRepository {

    /**
     * Saves a board under a name, replacing any board saved earlier with the same name.
     *
     * @param name  the board name
     * @param board the board to save
     * @throws DataAccessException if the storage fails
     */
    void save(String name, Board board);

    /**
     * Loads a board by name.
     *
     * @param name the board name
     * @return the board, or empty if no board has that name
     * @throws DataAccessException if the storage fails
     */
    Optional<Board> findByName(String name);

    /**
     * Lists the names of all saved boards in alphabetical order.
     *
     * @return the names
     * @throws DataAccessException if the storage fails
     */
    List<String> findAllNames();

    /**
     * Deletes a board.
     *
     * @param name the board name
     * @return true if a board was deleted, false if there was none with that name
     * @throws DataAccessException if the storage fails
     */
    boolean delete(String name);
}
