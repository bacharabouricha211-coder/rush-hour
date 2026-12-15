package hu.nye.rushhour.io;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Orientation;
import hu.nye.rushhour.model.Position;
import hu.nye.rushhour.model.Vehicle;
import hu.nye.rushhour.rules.GameRules;

/**
 * Tests for the level file loaders (.txt, .xml, .json), the JSON parser,
 * the loader factory and the default board.
 */
public class BoardLoadersTest {

    /** Temporary directory for level files. */
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private static final String TEXT = String.join("\n",
            "# comment line",
            "AA.C..",
            "...C..",
            "",
            "....BB");

    private static final String XML = "<?xml version=\"1.0\"?>"
            + "<board rows=\"3\" columns=\"6\">"
            + "<vehicle id=\"A\" cell=\"a1\" length=\"2\" orientation=\"horizontal\"/>"
            + "<vehicle id=\"C\" cell=\"d1\" length=\"2\" orientation=\"v\"/>"
            + "<vehicle id=\"B\" cell=\"e3\" length=\"2\" orientation=\"h\"/>"
            + "</board>";

    private static final String JSON = "{ \"rows\": 3, \"columns\": 6, \"vehicles\": ["
            + "{\"id\":\"A\",\"cell\":\"a1\",\"length\":2,\"orientation\":\"horizontal\"},"
            + "{\"id\":\"C\",\"cell\":\"d1\",\"length\":2,\"orientation\":\"vertical\"},"
            + "{\"id\":\"B\",\"cell\":\"e3\",\"length\":2,\"orientation\":\"horizontal\"} ] }";

    /**
     * The board all three samples describe.
     *
     * @return the expected board
     */
    private static Board expected() {
        return new Board(3, 6, List.of(
                new Vehicle('A', Position.parse("a1"), 2, Orientation.HORIZONTAL),
                new Vehicle('C', Position.parse("d1"), 2, Orientation.VERTICAL),
                new Vehicle('B', Position.parse("e3"), 2, Orientation.HORIZONTAL)));
    }

    /** The text format is parsed, comments and blank lines skipped. */
    @Test
    public void textLoader() throws IOException {
        assertEquals(expected(), new TextBoardLoader().load(new StringReader(TEXT)));
    }

    /** Spaces between cells are allowed in the text format. */
    @Test
    public void textLoaderIgnoresSpaces() throws IOException {
        String spaced = "A A . C . .\n. . . C . .\n. . . . B B";
        assertEquals(expected(), new TextBoardLoader().load(new StringReader(spaced)));
    }

    /** Rows of different length are rejected. */
    @Test
    public void textLoaderRejectsRaggedRows() {
        assertThrows(BoardFormatException.class,
                () -> new TextBoardLoader().load(new StringReader("AA..\nBB.")));
    }

    /** A vehicle that is not a straight line is rejected. */
    @Test
    public void textLoaderRejectsBentVehicle() {
        assertThrows(BoardFormatException.class,
                () -> new TextBoardLoader().load(new StringReader("CC..\n.C..")));
    }

    /** A vehicle with a gap is rejected. */
    @Test
    public void textLoaderRejectsGap() {
        assertThrows(BoardFormatException.class,
                () -> new TextBoardLoader().load(new StringReader("C.C.\n....")));
    }

    /** One-cell vehicles are rejected. */
    @Test
    public void textLoaderRejectsSingleCell() {
        assertThrows(BoardFormatException.class,
                () -> new TextBoardLoader().load(new StringReader("A...\n....")));
    }

    /** Unknown characters and empty files are rejected. */
    @Test
    public void textLoaderRejectsBadCharactersAndEmptyInput() {
        assertThrows(BoardFormatException.class,
                () -> new TextBoardLoader().load(new StringReader("AA*.\n....")));
        assertThrows(BoardFormatException.class,
                () -> new TextBoardLoader().load(new StringReader("# only a comment\n")));
    }

    /** The XML format is parsed. */
    @Test
    public void xmlLoader() throws IOException {
        assertEquals(expected(), new XmlBoardLoader().load(new StringReader(XML)));
    }

    /** Malformed XML is rejected. */
    @Test
    public void xmlLoaderRejectsMalformedXml() {
        assertThrows(BoardFormatException.class,
                () -> new XmlBoardLoader().load(new StringReader("<board rows=\"3\"")));
    }

    /** Missing attributes, wrong root and bad numbers are rejected. */
    @Test
    public void xmlLoaderRejectsInvalidContent() {
        assertThrows(BoardFormatException.class,
                () -> new XmlBoardLoader().load(new StringReader("<level rows=\"3\" columns=\"3\"/>")));
        assertThrows(BoardFormatException.class,
                () -> new XmlBoardLoader().load(new StringReader("<board rows=\"3\"/>")));
        assertThrows(BoardFormatException.class,
                () -> new XmlBoardLoader().load(new StringReader("<board rows=\"x\" columns=\"3\"/>")));
        assertThrows(BoardFormatException.class, () -> new XmlBoardLoader().load(new StringReader(
                "<board rows=\"3\" columns=\"3\"><vehicle id=\"AB\" cell=\"a1\" length=\"2\" orientation=\"h\"/>"
                        + "</board>")));
    }

    /** DOCTYPE declarations are refused (protection against XXE attacks). */
    @Test
    public void xmlLoaderRejectsDoctype() {
        String xxe = "<?xml version=\"1.0\"?><!DOCTYPE board [<!ENTITY x SYSTEM \"file:///etc/passwd\">]>"
                + "<board rows=\"3\" columns=\"3\"/>";
        assertThrows(BoardFormatException.class, () -> new XmlBoardLoader().load(new StringReader(xxe)));
    }

    /** The JSON format is parsed. */
    @Test
    public void jsonLoader() throws IOException {
        assertEquals(expected(), new JsonBoardLoader().load(new StringReader(JSON)));
    }

    /** JSON with missing or wrongly typed fields is rejected. */
    @Test
    public void jsonLoaderRejectsInvalidContent() {
        assertThrows(BoardFormatException.class,
                () -> new JsonBoardLoader().load(new StringReader("[1,2]")));
        assertThrows(BoardFormatException.class,
                () -> new JsonBoardLoader().load(new StringReader("{\"rows\":3}")));
        assertThrows(BoardFormatException.class,
                () -> new JsonBoardLoader().load(new StringReader("{\"rows\":3,\"columns\":3,\"vehicles\":{}}")));
        assertThrows(BoardFormatException.class, () -> new JsonBoardLoader().load(new StringReader(
                "{\"rows\":3,\"columns\":3,\"vehicles\":[{\"id\":\"A\",\"cell\":\"c1\",\"length\":2,"
                        + "\"orientation\":\"h\"}]}")));
        assertThrows(BoardFormatException.class, () -> new JsonBoardLoader().load(new StringReader(
                "{\"rows\":3,\"columns\":3,\"vehicles\":[{\"id\":\"AB\",\"cell\":\"a1\",\"length\":2,"
                        + "\"orientation\":\"h\"}]}")));
    }

    /** The JSON parser handles every JSON value type. */
    @Test
    public void jsonParserValueTypes() throws BoardFormatException {
        Object value = SimpleJsonParser.parse(
                "{\"s\":\"a\\\"b\\n\\u0041\",\"i\":-12,\"d\":1.5e1,\"t\":true,\"f\":false,\"n\":null,"
                        + "\"a\":[],\"o\":{}}");
        Map<?, ?> map = (Map<?, ?>) value;
        assertEquals("a\"b\nA", map.get("s"));
        assertEquals(-12L, map.get("i"));
        assertEquals(15.0, map.get("d"));
        assertEquals(Boolean.TRUE, map.get("t"));
        assertEquals(Boolean.FALSE, map.get("f"));
        assertNull(map.get("n"));
        assertTrue(map.containsKey("n"));
        assertEquals(List.of(), map.get("a"));
        assertEquals(Map.of(), map.get("o"));
    }

    /** Syntax errors are reported. */
    @Test
    public void jsonParserRejectsSyntaxErrors() {
        assertThrows(BoardFormatException.class, () -> SimpleJsonParser.parse("{\"a\":1"));
        assertThrows(BoardFormatException.class, () -> SimpleJsonParser.parse("{\"a\" 1}"));
        assertThrows(BoardFormatException.class, () -> SimpleJsonParser.parse("[1,2] x"));
        assertThrows(BoardFormatException.class, () -> SimpleJsonParser.parse("\"open"));
        assertThrows(BoardFormatException.class, () -> SimpleJsonParser.parse("tru"));
        assertThrows(BoardFormatException.class, () -> SimpleJsonParser.parse("@"));
        assertThrows(BoardFormatException.class, () -> SimpleJsonParser.parse(""));
        assertThrows(BoardFormatException.class, () -> SimpleJsonParser.parse("1.2.3"));
    }

    /** The factory chooses the loader by extension. */
    @Test
    public void factoryChoosesByExtension() {
        assertTrue(BoardLoaderFactory.forFileName("level.TXT") instanceof TextBoardLoader);
        assertTrue(BoardLoaderFactory.forFileName("dir/level.xml") instanceof XmlBoardLoader);
        assertTrue(BoardLoaderFactory.forFileName("level.json") instanceof JsonBoardLoader);
        assertThrows(IllegalArgumentException.class, () -> BoardLoaderFactory.forFileName("level.csv"));
    }

    /** All three file formats load the same board from disk. */
    @Test
    public void factoryLoadsFilesFromDisk() throws IOException {
        for (String[] f : new String[][] {{"l.txt", TEXT}, {"l.xml", XML}, {"l.json", JSON}}) {
            Path file = folder.getRoot().toPath().resolve(f[0]);
            Files.writeString(file, f[1], StandardCharsets.UTF_8);
            assertEquals(f[0], expected(), BoardLoaderFactory.load(file));
        }
    }

    /** A missing file is an I/O error. */
    @Test
    public void factoryReportsMissingFile() {
        assertThrows(IOException.class,
                () -> BoardLoaderFactory.load(folder.getRoot().toPath().resolve("missing.txt")));
    }

    /** The default board is a valid, playable 6 x 12 board. */
    @Test
    public void defaultBoardIsPlayable() {
        Board board = DefaultBoards.standard();
        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        GameRules.validatePlayable(board);
    }

    /** The shipped example level files all load and are playable. */
    @Test
    public void exampleLevelFilesAreValid() throws IOException {
        Board fromText = BoardLoaderFactory.load(Path.of("levels", "default.txt"));
        assertEquals(DefaultBoards.standard(), fromText);
        GameRules.validatePlayable(BoardLoaderFactory.load(Path.of("levels", "small.xml")));
        GameRules.validatePlayable(BoardLoaderFactory.load(Path.of("levels", "medium.json")));
    }
}
