package fr.azrotho.azlib_json;

public class JsonParser {

    private final String input;
    private int pos;

    public JsonParser(String input) {
        if (input == null) {
            throw new JsonParseException("Input cannot be null", 0);
        }
        this.input = input;
        this.pos = 0;
    }

    public JsonNode parse() {
        skipWhitespace();
        if (pos >= input.length()) {
            throw new JsonParseException("Empty JSON input", pos);
        }
        JsonNode result = parseValue();
        skipWhitespace();
        if (pos < input.length()) {
            throw new JsonParseException("Unexpected trailing content: '" + input.charAt(pos) + "'", pos);
        }
        return result;
    }

    private JsonNode parseValue() {
        skipWhitespace();
        if (pos >= input.length()) {
            throw new JsonParseException("Unexpected end of input", pos);
        }

        char c = input.charAt(pos);
        return switch (c) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            case 't', 'f' -> parseBoolean();
            case 'n' -> parseNull();
            default -> {
                if (c == '-' || (c >= '0' && c <= '9')) {
                    yield parseNumber();
                }
                throw new JsonParseException("Unexpected character: '" + c + "'", pos);
            }
        };
    }

    private JsonNode parseObject() {
        expect('{');
        JsonNode node = JsonNode.objectNode();
        skipWhitespace();

        if (pos < input.length() && input.charAt(pos) == '}') {
            pos++;
            return node;
        }

        while (true) {
            skipWhitespace();
            if (pos >= input.length() || input.charAt(pos) != '"') {
                throw new JsonParseException("Expected '\"' for object key", pos);
            }
            String key = parseStringValue();
            skipWhitespace();
            expect(':');
            JsonNode value = parseValue();
            node.put(key, value);

            skipWhitespace();
            if (pos >= input.length()) {
                throw new JsonParseException("Unexpected end of input in object", pos);
            }
            if (input.charAt(pos) == '}') {
                pos++;
                return node;
            }
            expect(',');
        }
    }

    private JsonNode parseArray() {
        expect('[');
        JsonNode node = JsonNode.arrayNode();
        skipWhitespace();

        if (pos < input.length() && input.charAt(pos) == ']') {
            pos++;
            return node;
        }

        while (true) {
            JsonNode value = parseValue();
            node.add(value);

            skipWhitespace();
            if (pos >= input.length()) {
                throw new JsonParseException("Unexpected end of input in array", pos);
            }
            if (input.charAt(pos) == ']') {
                pos++;
                return node;
            }
            expect(',');
        }
    }

    private JsonNode parseString() {
        return JsonNode.stringNode(parseStringValue());
    }

    private String parseStringValue() {
        expect('"');
        StringBuilder sb = new StringBuilder();

        while (pos < input.length()) {
            char c = input.charAt(pos);

            if (c == '"') {
                pos++;
                return sb.toString();
            }

            if (c == '\\') {
                pos++;
                if (pos >= input.length()) {
                    throw new JsonParseException("Unexpected end of input in string escape", pos);
                }
                char escaped = input.charAt(pos);
                switch (escaped) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/' -> sb.append('/');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        if (pos + 4 >= input.length()) {
                            throw new JsonParseException("Unexpected end of input in unicode escape", pos);
                        }
                        String hex = input.substring(pos + 1, pos + 5);
                        try {
                            sb.append((char) Integer.parseInt(hex, 16));
                        } catch (NumberFormatException e) {
                            throw new JsonParseException("Invalid unicode escape: \\u" + hex, pos);
                        }
                        pos += 4;
                    }
                    default -> throw new JsonParseException("Invalid escape character: '\\" + escaped + "'", pos);
                }
                pos++;
            } else if (c < 0x20) {
                throw new JsonParseException("Unescaped control character in string (0x" +
                        String.format("%04x", (int) c) + ")", pos);
            } else {
                sb.append(c);
                pos++;
            }
        }

        throw new JsonParseException("Unterminated string", pos);
    }

    private JsonNode parseNumber() {
        int start = pos;

        if (pos < input.length() && input.charAt(pos) == '-') {
            pos++;
        }

        if (pos >= input.length()) {
            throw new JsonParseException("Unexpected end of input in number", pos);
        }

        if (input.charAt(pos) == '0') {
            pos++;
        } else if (input.charAt(pos) >= '1' && input.charAt(pos) <= '9') {
            pos++;
            while (pos < input.length() && input.charAt(pos) >= '0' && input.charAt(pos) <= '9') {
                pos++;
            }
        } else {
            throw new JsonParseException("Invalid number", pos);
        }

        boolean isFloatingPoint = false;

        // Partie décimale
        if (pos < input.length() && input.charAt(pos) == '.') {
            isFloatingPoint = true;
            pos++;
            if (pos >= input.length() || input.charAt(pos) < '0' || input.charAt(pos) > '9') {
                throw new JsonParseException("Expected digit after decimal point", pos);
            }
            while (pos < input.length() && input.charAt(pos) >= '0' && input.charAt(pos) <= '9') {
                pos++;
            }
        }

        // Exposant
        if (pos < input.length() && (input.charAt(pos) == 'e' || input.charAt(pos) == 'E')) {
            isFloatingPoint = true;
            pos++;
            if (pos < input.length() && (input.charAt(pos) == '+' || input.charAt(pos) == '-')) {
                pos++;
            }
            if (pos >= input.length() || input.charAt(pos) < '0' || input.charAt(pos) > '9') {
                throw new JsonParseException("Expected digit in exponent", pos);
            }
            while (pos < input.length() && input.charAt(pos) >= '0' && input.charAt(pos) <= '9') {
                pos++;
            }
        }

        String numberStr = input.substring(start, pos);

        if (isFloatingPoint) {
            return JsonNode.numberNode(Double.parseDouble(numberStr));
        } else {
            try {
                long value = Long.parseLong(numberStr);
                if (value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE) {
                    return JsonNode.numberNode((int) value);
                }
                return JsonNode.numberNode(value);
            } catch (NumberFormatException e) {
                return JsonNode.numberNode(Double.parseDouble(numberStr));
            }
        }
    }

    private JsonNode parseBoolean() {
        if (input.startsWith("true", pos)) {
            pos += 4;
            return JsonNode.booleanNode(true);
        }
        if (input.startsWith("false", pos)) {
            pos += 5;
            return JsonNode.booleanNode(false);
        }
        throw new JsonParseException("Invalid boolean value", pos);
    }

    private JsonNode parseNull() {
        if (input.startsWith("null", pos)) {
            pos += 4;
            return JsonNode.nullNode();
        }
        throw new JsonParseException("Invalid null value", pos);
    }

    private void expect(char expected) {
        if (pos >= input.length()) {
            throw new JsonParseException("Expected '" + expected + "' but reached end of input", pos);
        }
        if (input.charAt(pos) != expected) {
            throw new JsonParseException("Expected '" + expected + "' but found '" + input.charAt(pos) + "'", pos);
        }
        pos++;
    }

    private void skipWhitespace() {
        while (pos < input.length()) {
            char c = input.charAt(pos);
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                pos++;
            } else {
                break;
            }
        }
    }
}
