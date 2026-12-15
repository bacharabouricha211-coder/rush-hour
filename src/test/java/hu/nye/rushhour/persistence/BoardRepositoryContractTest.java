package hu.nye.rushhour.persistence;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Before;
import org.junit.Test;

import hu.nye.rushhour.io.DefaultBoards;
import hu.nye.rushhour.model.Board;

/**
 * Tests that every {@link BoardRepository} implementation must pass.
 * Subclasses only provide the repository to test.
 */
public abstract class BoardRepositoryContractTest {

    /** The repository under test. */
    protected BoardRepository repository;

    /**
     * Creates the repository to test (an empty one for every test).
     *
     * @return a new, empty repository
     */
    protected abstract BoardRepository createRepository();

    /** Creates a fresh repository before each test. */
    @Before
    public void setUp() {
        repository = createRepository();
    }

    /** A saved board can be loaded back unchanged. */
    @Test
    public void saveAndLoadRoundTrip() {
        Board board = DefaultBoards.standard();
        repository.save("default", board);
        assertEquals(board, repository.findByName("default").orElseThrow());
    }

    /** An empty board (no vehicles) can be saved too. */
    @Test
    public void emptyBoardRoundTrip() {
        Board board = Board.empty(3, 4);
        repository.save("empty", board);
        assertEquals(board, repository.findByName("empty").orElseThrow());
    }

    /** Saving under an existing name replaces the old board. */
    @Test
    public void saveOverwrites() {
        repository.save("x", DefaultBoards.standard());
        Board other = DefaultBoards.standard().withoutVehicle('L');
        repository.save("x", other);
        assertEquals(other, repository.findByName("x").orElseThrow());
        assertEquals(List.of("x"), repository.findAllNames());
    }

    /** Unknown names are not found. */
    @Test
    public void unknownNameIsEmpty() {
        assertTrue(repository.findByName("nothing").isEmpty());
    }

    /** Names are listed alphabetically. */
    @Test
    public void namesAreSorted() {
        repository.save("zeta", Board.empty(2, 2));
        repository.save("alpha", Board.empty(2, 2));
        assertEquals(List.of("alpha", "zeta"), repository.findAllNames());
    }

    /** Deleting removes the board; deleting twice reports false. */
    @Test
    public void delete() {
        repository.save("gone", DefaultBoards.standard());
        assertTrue(repository.delete("gone"));
        assertFalse(repository.delete("gone"));
        assertTrue(repository.findByName("gone").isEmpty());
        assertTrue(repository.findAllNames().isEmpty());
    }
}
