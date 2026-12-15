package hu.nye.rushhour.io;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Orientation;
import hu.nye.rushhour.model.Position;
import hu.nye.rushhour.model.Vehicle;

/**
 * Loads a board from an XML file ({@code .xml}) using the JDK's built-in DOM parser.
 *
 * DOCTYPE declarations are rejected to protect against XML external entity attacks.
 */
public class XmlBoardLoader implements BoardLoader {

    /**
     * Creates an XML level loader.
     */
    public XmlBoardLoader() {
    }

    /**
     * Parses the XML document and builds the board.
     *
     * @param reader the XML source
     * @return the board
     * @throws BoardFormatException if the XML is malformed or describes an invalid board
     * @throws IOException          if reading fails
     */
    @Override
    public Board load(Reader reader) throws IOException {
        Document document = parse(reader);
        Element root = document.getDocumentElement();
        if (!"board".equals(root.getTagName())) {
            throw new BoardFormatException("The root element must be <board>, found <" + root.getTagName() + ">");
        }
        try {
            int rows = intAttribute(root, "rows");
            int cols = intAttribute(root, "columns");
            List<Vehicle> vehicles = new ArrayList<>();
            NodeList nodes = root.getElementsByTagName("vehicle");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element e = (Element) nodes.item(i);
                vehicles.add(new Vehicle(
                        singleChar(e, "id"),
                        Position.parse(requiredAttribute(e, "cell")),
                        intAttribute(e, "length"),
                        Orientation.parse(requiredAttribute(e, "orientation"))));
            }
            return new Board(rows, cols, vehicles);
        } catch (IllegalArgumentException e) {
            throw new BoardFormatException(e.getMessage(), e);
        }
    }

    /**
     * Parses the XML text securely.
     *
     * @param reader the XML source
     * @return the DOM document
     * @throws IOException if the XML cannot be read or parsed
     */
    private Document parse(Reader reader) throws IOException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new org.xml.sax.helpers.DefaultHandler());
            return builder.parse(new InputSource(reader));
        } catch (ParserConfigurationException | SAXException e) {
            throw new BoardFormatException("Invalid XML: " + e.getMessage(), e);
        }
    }

    /**
     * Reads a mandatory attribute.
     *
     * @param e    the element
     * @param name the attribute name
     * @return the attribute value
     * @throws IllegalArgumentException if the attribute is missing
     */
    private String requiredAttribute(Element e, String name) {
        String value = e.getAttribute(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("<" + e.getTagName() + "> is missing the '" + name + "' attribute");
        }
        return value.trim();
    }

    /**
     * Reads a mandatory integer attribute.
     *
     * @param e    the element
     * @param name the attribute name
     * @return the integer value
     * @throws IllegalArgumentException if the attribute is missing or not a number
     */
    private int intAttribute(Element e, String name) {
        String value = requiredAttribute(e, name);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Attribute '" + name + "' must be a whole number, got '" + value + "'");
        }
    }

    /**
     * Reads a mandatory single-character attribute.
     *
     * @param e    the element
     * @param name the attribute name
     * @return the character
     * @throws IllegalArgumentException if the attribute is not exactly one character
     */
    private char singleChar(Element e, String name) {
        String value = requiredAttribute(e, name);
        if (value.length() != 1) {
            throw new IllegalArgumentException("Attribute '" + name + "' must be one character, got '" + value + "'");
        }
        return value.charAt(0);
    }
}
