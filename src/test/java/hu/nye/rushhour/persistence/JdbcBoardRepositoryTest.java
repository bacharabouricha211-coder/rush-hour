package hu.nye.rushhour.persistence;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.util.UUID;

import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import hu.nye.rushhour.io.DefaultBoards;

/**
 * Runs the repository contract against the real SQL implementation,
 * {@link JdbcBoardRepository}, using an in-memory H2 database.
 */
public class JdbcBoardRepositoryTest extends BoardRepositoryContractTest {

    /** Temporary directory for the on-disk database test. */
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /** Skips these tests if the H2 driver is not on the classpath (Maven always provides it). */
    @BeforeClass
    public static void requireH2() {
        boolean available;
        try {
            Class.forName("org.h2.Driver");
            available = true;
        } catch (ClassNotFoundException e) {
            available = false;
        }
        Assume.assumeTrue("H2 JDBC driver not on the classpath", available);
    }

    /**
     * Creates a repository on a fresh, uniquely named in-memory database.
     *
     * @return the repository
     */
    @Override
    protected BoardRepository createRepository() {
        return new JdbcBoardRepository("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
    }

    /** Boards survive a restart when an on-disk database is used. */
    @Test
    public void dataPersistsOnDisk() {
        String url = "jdbc:h2:" + folder.getRoot().getAbsolutePath().replace('\\', '/') + "/test-db";
        new JdbcBoardRepository(url).save("kept", DefaultBoards.standard());
        BoardRepository reopened = new JdbcBoardRepository(url);
        assertEquals(DefaultBoards.standard(), reopened.findByName("kept").orElseThrow());
    }

    /** An unusable database URL is reported as a DataAccessException. */
    @Test
    public void badUrlIsReported() {
        assertThrows(DataAccessException.class, () -> new JdbcBoardRepository("jdbc:nosuchdb:x"));
    }
}
