package fr.azrotho.azlib_json;

import java.util.*;

public class JsonNode {

    private static final JsonNode MISSING_NODE = new JsonNode(JsonNodeType.MISSING);

    private final JsonNodeType type;
    private Map<String, JsonNode> objectValues;
    private List<JsonNode> arrayValues;
    private String textValue;
    private Number numberValue;
    private Boolean booleanValue;

    private JsonNode(JsonNodeType type) {
        this.type = type;
    }

    // Factory methods

    public static JsonNode objectNode() {
        JsonNode node = new JsonNode(JsonNodeType.OBJECT);
        node.objectValues = new LinkedHashMap<>();
        return node;
    }

    public static JsonNode arrayNode() {
        JsonNode node = new JsonNode(JsonNodeType.ARRAY);
        node.arrayValues = new ArrayList<>();
        return node;
    }

    public static JsonNode stringNode(String value) {
        JsonNode node = new JsonNode(JsonNodeType.STRING);
        node.textValue = value;
        return node;
    }

    public static JsonNode numberNode(Number value) {
        JsonNode node = new JsonNode(JsonNodeType.NUMBER);
        node.numberValue = value;
        return node;
    }

    public static JsonNode booleanNode(boolean value) {
        JsonNode node = new JsonNode(JsonNodeType.BOOLEAN);
        node.booleanValue = value;
        return node;
    }

    public static JsonNode nullNode() {
        return new JsonNode(JsonNodeType.NULL);
    }

    public static JsonNode missingNode() {
        return MISSING_NODE;
    }

    // Opérations sur les objets

    public void put(String key, JsonNode value) {
        if (type != JsonNodeType.OBJECT) {
            throw new IllegalStateException("Cannot put into a non-object node");
        }
        objectValues.put(key, value);
    }

    public JsonNode get(String key) {
        if (type != JsonNodeType.OBJECT || objectValues == null) {
            return null;
        }
        return objectValues.get(key);
    }

    public boolean has(String key) {
        return type == JsonNodeType.OBJECT && objectValues != null && objectValues.containsKey(key);
    }

    public Iterator<String> fieldNames() {
        if (type != JsonNodeType.OBJECT || objectValues == null) {
            return Collections.emptyIterator();
        }
        return objectValues.keySet().iterator();
    }

    public Set<Map.Entry<String, JsonNode>> fields() {
        if (type != JsonNodeType.OBJECT || objectValues == null) {
            return Collections.emptySet();
        }
        return objectValues.entrySet();
    }

    // Opérations sur les tableaux

    public void add(JsonNode value) {
        if (type != JsonNodeType.ARRAY) {
            throw new IllegalStateException("Cannot add to a non-array node");
        }
        arrayValues.add(value);
    }

    public JsonNode get(int index) {
        if (type != JsonNodeType.ARRAY || arrayValues == null || index < 0 || index >= arrayValues.size()) {
            return null;
        }
        return arrayValues.get(index);
    }

    public int size() {
        if (type == JsonNodeType.OBJECT && objectValues != null) {
            return objectValues.size();
        }
        if (type == JsonNodeType.ARRAY && arrayValues != null) {
            return arrayValues.size();
        }
        return 0;
    }

    // Vérification du type

    public JsonNodeType getNodeType() {
        return type;
    }

    public boolean isObject() {
        return type == JsonNodeType.OBJECT;
    }

    public boolean isArray() {
        return type == JsonNodeType.ARRAY;
    }

    public boolean isTextual() {
        return type == JsonNodeType.STRING;
    }

    public boolean isNumber() {
        return type == JsonNodeType.NUMBER;
    }

    public boolean isBoolean() {
        return type == JsonNodeType.BOOLEAN;
    }

    public boolean isNull() {
        return type == JsonNodeType.NULL;
    }

    public boolean isMissingNode() {
        return type == JsonNodeType.MISSING;
    }

    // Accès aux valeurs

    public String asText() {
        return switch (type) {
            case STRING -> textValue;
            case NUMBER -> numberValue.toString();
            case BOOLEAN -> booleanValue.toString();
            case NULL -> "null";
            case MISSING -> "";
            default -> "";
        };
    }

    public String asText(String defaultValue) {
        if (type == JsonNodeType.MISSING) {
            return defaultValue;
        }
        return asText();
    }

    public int asInt() {
        return asInt(0);
    }

    public int asInt(int defaultValue) {
        return switch (type) {
            case NUMBER -> numberValue.intValue();
            case STRING -> {
                try {
                    yield Integer.parseInt(textValue);
                } catch (NumberFormatException e) {
                    yield defaultValue;
                }
            }
            case BOOLEAN -> booleanValue ? 1 : 0;
            default -> defaultValue;
        };
    }

    public long asLong() {
        return asLong(0L);
    }

    public long asLong(long defaultValue) {
        return switch (type) {
            case NUMBER -> numberValue.longValue();
            case STRING -> {
                try {
                    yield Long.parseLong(textValue);
                } catch (NumberFormatException e) {
                    yield defaultValue;
                }
            }
            case BOOLEAN -> booleanValue ? 1L : 0L;
            default -> defaultValue;
        };
    }

    public double asDouble() {
        return asDouble(0.0);
    }

    public double asDouble(double defaultValue) {
        return switch (type) {
            case NUMBER -> numberValue.doubleValue();
            case STRING -> {
                try {
                    yield Double.parseDouble(textValue);
                } catch (NumberFormatException e) {
                    yield defaultValue;
                }
            }
            case BOOLEAN -> booleanValue ? 1.0 : 0.0;
            default -> defaultValue;
        };
    }

    public boolean asBoolean() {
        return asBoolean(false);
    }

    public boolean asBoolean(boolean defaultValue) {
        return switch (type) {
            case BOOLEAN -> booleanValue;
            case STRING -> Boolean.parseBoolean(textValue);
            case NUMBER -> numberValue.intValue() != 0;
            default -> defaultValue;
        };
    }

    // Navigation par JSON Pointer (ex: "/language/id")

    public JsonNode at(String pointer) {
        if (pointer == null || pointer.isEmpty()) {
            return this;
        }
        if (!pointer.startsWith("/")) {
            throw new IllegalArgumentException("Le JSON Pointer doit commencer par '/' : " + pointer);
        }

        String[] tokens = parsePointerTokens(pointer.substring(1));

        JsonNode current = this;
        for (String token : tokens) {
            if (current.isMissingNode()) {
                return MISSING_NODE;
            }
            if (current.isObject()) {
                JsonNode child = current.get(token);
                if (child == null) {
                    return MISSING_NODE;
                }
                current = child;
            } else if (current.isArray()) {
                try {
                    int index = Integer.parseInt(token);
                    JsonNode child = current.get(index);
                    if (child == null) {
                        return MISSING_NODE;
                    }
                    current = child;
                } catch (NumberFormatException e) {
                    return MISSING_NODE;
                }
            } else {
                return MISSING_NODE;
            }
        }
        return current;
    }

    // Décode les tokens du pointer (RFC 6901 : ~1 -> /, ~0 -> ~)
    private String[] parsePointerTokens(String path) {
        if (path.isEmpty()) {
            return new String[] { "" };
        }
        String[] rawTokens = path.split("/", -1);
        String[] tokens = new String[rawTokens.length];
        for (int i = 0; i < rawTokens.length; i++) {
            tokens[i] = rawTokens[i].replace("~1", "/").replace("~0", "~");
        }
        return tokens;
    }

    // Sérialisation JSON

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        writeTo(sb);
        return sb.toString();
    }

    private void writeTo(StringBuilder sb) {
        switch (type) {
            case OBJECT -> {
                sb.append('{');
                boolean first = true;
                for (Map.Entry<String, JsonNode> entry : objectValues.entrySet()) {
                    if (!first)
                        sb.append(',');
                    first = false;
                    sb.append('"');
                    escapeString(entry.getKey(), sb);
                    sb.append('"').append(':');
                    entry.getValue().writeTo(sb);
                }
                sb.append('}');
            }
            case ARRAY -> {
                sb.append('[');
                for (int i = 0; i < arrayValues.size(); i++) {
                    if (i > 0)
                        sb.append(',');
                    arrayValues.get(i).writeTo(sb);
                }
                sb.append(']');
            }
            case STRING -> {
                sb.append('"');
                escapeString(textValue, sb);
                sb.append('"');
            }
            case NUMBER -> sb.append(numberValue);
            case BOOLEAN -> sb.append(booleanValue);
            case NULL -> sb.append("null");
            case MISSING -> sb.append("<missing>");
        }
    }

    private void escapeString(String s, StringBuilder sb) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
    }
}
