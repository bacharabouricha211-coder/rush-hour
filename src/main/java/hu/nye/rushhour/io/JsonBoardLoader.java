package hu.nye.rushhour.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Orientation;
import hu.nye.rushhour.model.Position;
import hu.nye.rushhour.model.Vehicle;

/**
 * Loads a board from a JSON file ({@code .json}).
 */
public class JsonBoardLoader implements BoardLoader {

    /**
     * Creates a JSON level loader.
     */
    public JsonBoardLoader() {
    }

    /**
     * Parses the JSON and builds the board.
     *
     * @param reader the JSON source
     * @return the board
     * @throws BoardFormatException if the JSON is malformed or describes an invalid board
     * @throws IOException          if reading fails
     */
    @Override
    public Board load(Reader reader) throws IOException {
        String json = new BufferedReader(reader).lines().collect(Collectors.joining("\n"));
        Object root = SimpleJsonParser.parse(json);
        try {
            Map<?, ?> object = asObject(root, "The JSON root");
            int rows = intField(object, "rows");
            int cols = intField(object, "columns");
            Object list = object.get("vehicles");
            if (!(list instanceof List)) {
                throw new IllegalArgumentException("Field 'vehicles' must be an array");
            }
            List<Vehicle> vehicles = new ArrayList<>();
            for (Object item : (List<?>) list) {
                Map<?, ?> v = asObject(item, "Each vehicle");
                String id = stringField(v, "id");
                if (id.length() != 1) {
                    throw new IllegalArgumentException("Vehicle id must be one character, got '" + id + "'");
                }
                vehicles.add(new Vehicle(id.charAt(0), Position.parse(stringField(v, "cell")),
                        intField(v, "length"), Orientation.parse(stringField(v, "orientation"))));
            }
            return new Board(rows, cols, vehicles);
        } catch (IllegalArgumentException e) {
            throw new BoardFormatException(e.getMessage(), e);
        }
    }

    /**
     * Checks that a JSON value is an object.
     *
     * @param value the value
     * @param what  description used in the error message
     * @return the value as a map
     */
    private Map<?, ?> asObject(Object value, String what) {
        if (!(value instanceof Map)) {
            throw new IllegalArgumentException(what + " must be a JSON object");
        }
        return (Map<?, ?>) value;
    }

    /**
     * Reads a mandatory whole-number field.
     *
     * @param object the JSON object
     * @param name   the field name
     * @return the value
     */
    private int intField(Map<?, ?> object, String name) {
        Object value = object.get(name);
        if (!(value instanceof Long)) {
            throw new IllegalArgumentException("Field '" + name + "' must be a whole number");
        }
        return Math.toIntExact((Long) value);
    }

    /**
     * Reads a mandatory string field.
     *
     * @param object the JSON object
     * @param name   the field name
     * @return the value
     */
    private String stringField(Map<?, ?> object, String name) {
        Object value = object.get(name);
        if (!(value instanceof String)) {
            throw new IllegalArgumentException("Field '" + name + "' must be a string");
        }
        return (String) value;
    }
}
