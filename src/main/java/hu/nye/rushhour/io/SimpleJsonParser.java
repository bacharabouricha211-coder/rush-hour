package hu.nye.rushhour.io;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A small, dependency-free JSON parser, sufficient for level files.
 *
 * It is a classic recursive-descent parser: each {@code parseXxx} method reads one
 * JSON construct starting at the current position. JSON values are mapped to Java as
 * follows: object to {@link Map}, array to {@link List}, string to {@link String},
 * number to {@link Long} or {@link Double}, {@code true/false} to {@link Boolean},
 * {@code null} to {@code null}.
 */
public final class SimpleJsonParser {

    /** The JSON text being parsed. */
    private final String text;
    /** Index of the next character to read. */
    private int pos;

    /**
     * Creates a parser for one JSON text.
     *
     * @param text the JSON text
     */
    private SimpleJsonParser(String text) {
        this.text = text;
    }

    /**
     * Parses a complete JSON document.
     *
     * @param json the JSON text
     * @return the parsed value
     * @throws BoardFormatException if the text is not valid JSON
     */
    public static Object parse(String json) throws BoardFormatException {
        SimpleJsonParser parser = new SimpleJsonParser(json);
        try {
            Object value = parser.parseValue();
            parser.skipWhitespace();
            if (parser.pos != json.length()) {
                throw parser.error("Unexpected content after the end of the JSON value");
            }
            return value;
        } catch (IllegalStateException e) {
            throw new BoardFormatException("Invalid JSON: " + e.getMessage(), e);
        }
    }

    /**
     * Parses any JSON value at the current position.
     *
     * @return the value
     */
    private Object parseValue() {
        skipWhitespace();
        if (pos >= text.length()) {
            throw error("Unexpected end of input");
        }
        char c = text.charAt(pos);
        switch (c) {
            case '{':
                return parseObject();
            case '[':
                return parseArray();
            case '"':
                return parseString();
            case 't':
                expectWord("true");
                return Boolean.TRUE;
            case 'f':
                expectWord("false");
                return Boolean.FALSE;
            case 'n':
                expectWord("null");
                return null;
            default:
                if (c == '-' || Character.isDigit(c)) {
                    return parseNumber();
                }
                throw error("Unexpected character '" + c + "'");
        }
    }

    /**
     * Parses a JSON object.
     *
     * @return the members in document order
     */
    private Map<String, Object> parseObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        expect('{');
        skipWhitespace();
        if (peek() == '}') {
            pos++;
            return map;
        }
        while (true) {
            skipWhitespace();
            String key = parseString();
            skipWhitespace();
            expect(':');
            map.put(key, parseValue());
            skipWhitespace();
            if (peek() == ',') {
                pos++;
            } else {
                expect('}');
                return map;
            }
        }
    }

    /**
     * Parses a JSON array.
     *
     * @return the elements
     */
    private List<Object> parseArray() {
        List<Object> list = new ArrayList<>();
        expect('[');
        skipWhitespace();
        if (peek() == ']') {
            pos++;
            return list;
        }
        while (true) {
            list.add(parseValue());
            skipWhitespace();
            if (peek() == ',') {
                pos++;
            } else {
                expect(']');
                return list;
            }
        }
    }

    /**
     * Parses a JSON string, handling the standard escape sequences.
     *
     * @return the string content
     */
    private String parseString() {
        expect('"');
        StringBuilder sb = new StringBuilder();
        while (pos < text.length()) {
            char c = text.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c != '\\') {
                sb.append(c);
                continue;
            }
            if (pos >= text.length()) {
                break;
            }
            char esc = text.charAt(pos++);
            switch (esc) {
                case 'n': sb.append('\n'); break;
                case 't': sb.append('\t'); break;
                case 'r': sb.append('\r'); break;
                case 'b': sb.append('\b'); break;
                case 'f': sb.append('\f'); break;
                case 'u':
                    if (pos + 4 > text.length()) {
                        throw error("Incomplete \\u escape");
                    }
                    sb.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
                    pos += 4;
                    break;
                default: sb.append(esc);
            }
        }
        throw error("Unterminated string");
    }

    /**
     * Parses a JSON number.
     *
     * @return a {@link Long} for whole numbers, otherwise a {@link Double}
     */
    private Number parseNumber() {
        int start = pos;
        while (pos < text.length() && "+-0123456789.eE".indexOf(text.charAt(pos)) >= 0) {
            pos++;
        }
        String number = text.substring(start, pos);
        try {
            if (number.contains(".") || number.contains("e") || number.contains("E")) {
                return Double.parseDouble(number);
            }
            return Long.parseLong(number);
        } catch (NumberFormatException e) {
            throw error("Invalid number '" + number + "'");
        }
    }

    /**
     * Consumes an exact keyword such as {@code true}.
     *
     * @param word the expected keyword
     */
    private void expectWord(String word) {
        if (!text.startsWith(word, pos)) {
            throw error("Expected '" + word + "'");
        }
        pos += word.length();
    }

    /**
     * Consumes one expected character.
     *
     * @param c the expected character
     */
    private void expect(char c) {
        if (peek() != c) {
            throw error("Expected '" + c + "'");
        }
        pos++;
    }

    /**
     * Returns the current character without consuming it.
     *
     * @return the character, or {@code 0} at the end of input
     */
    private char peek() {
        return pos < text.length() ? text.charAt(pos) : 0;
    }

    /**
     * Skips spaces, tabs and line breaks.
     */
    private void skipWhitespace() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
    }

    /**
     * Creates an error that includes the current position.
     *
     * @param message what went wrong
     * @return the exception to throw
     */
    private IllegalStateException error(String message) {
        return new IllegalStateException(message + " at position " + pos);
    }
}
