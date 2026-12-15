package hu.nye.rushhour.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import hu.nye.rushhour.model.Board;

/**
 * A {@link BoardRepository} that keeps boards in memory only.
 * Used in unit tests, and as a fallback if the SQL database cannot be opened.
 * Boards are immutable, so storing the references directly is safe.
 */
public class InMemoryBoardRepository implements BoardRepository {

    /** Saved boards by name, sorted by name. */
    private final Map<String, Board> boards = new TreeMap<>();

    /**
     * Creates an empty in-memory repository.
     */
    public InMemoryBoardRepository() {
    }

    /**
     * Stores the board, replacing an older one with the same name.
     *
     * @param name  the board name
     * @param board the board
     */
    @Override
    public void save(String name, Board board) {
        boards.put(name, board);
    }

    /**
     * Returns the board with the given name.
     *
     * @param name the board name
     * @return the board, or empty
     */
    @Override
    public Optional<Board> findByName(String name) {
        return Optional.ofNullable(boards.get(name));
    }

    /**
     * Returns all names in alphabetical order.
     *
     * @return the names
     */
    @Override
    public List<String> findAllNames() {
        return new ArrayList<>(boards.keySet());
    }

    /**
     * Removes the board with the given name.
     *
     * @param name the board name
     * @return true if it existed
     */
    @Override
    public boolean delete(String name) {
        return boards.remove(name) != null;
    }
}
