package hu.nye.rushhour.persistence;

/**
 * Runs the repository contract against {@link InMemoryBoardRepository}.
 */
public class InMemoryBoardRepositoryTest extends BoardRepositoryContractTest {

    /**
     * Creates an empty in-memory repository.
     *
     * @return the repository
     */
    @Override
    protected BoardRepository createRepository() {
        return new InMemoryBoardRepository();
    }
}
