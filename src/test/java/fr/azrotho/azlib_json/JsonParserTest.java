package fr.azrotho.azlib_json;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.*;

class JsonParserTest {

    private JsonNode parse(String json) {
        return new JsonParser(json).parse();
    }

    // ========== Primitives ==========

    @Nested
    class Primitives {

        @Test
        void parseString() {
            JsonNode node = parse("\"hello world\"");
            assertTrue(node.isTextual());
            assertEquals("hello world", node.asText());
        }

        @Test
        void parseEmptyString() {
            JsonNode node = parse("\"\"");
            assertTrue(node.isTextual());
            assertEquals("", node.asText());
        }

        @Test
        void parseInteger() {
            JsonNode node = parse("42");
            assertTrue(node.isNumber());
            assertEquals(42, node.asInt());
        }

        @Test
        void parseNegativeInteger() {
            JsonNode node = parse("-7");
            assertTrue(node.isNumber());
            assertEquals(-7, node.asInt());
        }

        @Test
        void parseZero() {
            JsonNode node = parse("0");
            assertTrue(node.isNumber());
            assertEquals(0, node.asInt());
        }

        @Test
        void parseFloat() {
            JsonNode node = parse("3.14");
            assertTrue(node.isNumber());
            assertEquals(3.14, node.asDouble(), 0.001);
        }

        @Test
        void parseNegativeFloat() {
            JsonNode node = parse("-0.5");
            assertTrue(node.isNumber());
            assertEquals(-0.5, node.asDouble(), 0.001);
        }

        @Test
        void parseExponent() {
            JsonNode node = parse("1e10");
            assertTrue(node.isNumber());
            assertEquals(1e10, node.asDouble(), 0.001);
        }

        @Test
        void parseNegativeExponent() {
            JsonNode node = parse("2.5E-3");
            assertTrue(node.isNumber());
            assertEquals(0.0025, node.asDouble(), 0.000001);
        }

        @Test
        void parseExponentWithPlus() {
            JsonNode node = parse("1E+2");
            assertTrue(node.isNumber());
            assertEquals(100.0, node.asDouble(), 0.001);
        }

        @Test
        void parseLong() {
            JsonNode node = parse("9999999999");
            assertTrue(node.isNumber());
            assertEquals(9999999999L, node.asLong());
        }

        @Test
        void parseTrue() {
            JsonNode node = parse("true");
            assertTrue(node.isBoolean());
            assertTrue(node.asBoolean());
        }

        @Test
        void parseFalse() {
            JsonNode node = parse("false");
            assertTrue(node.isBoolean());
            assertFalse(node.asBoolean());
        }

        @Test
        void parseNull() {
            JsonNode node = parse("null");
            assertTrue(node.isNull());
        }
    }

    // ========== String Escapes ==========

    @Nested
    class StringEscapes {

        @Test
        void escapeQuote() {
            JsonNode node = parse("\"he said \\\"hi\\\"\"");
            assertEquals("he said \"hi\"", node.asText());
        }

        @Test
        void escapeBackslash() {
            JsonNode node = parse("\"path\\\\to\\\\file\"");
            assertEquals("path\\to\\file", node.asText());
        }

        @Test
        void escapeSlash() {
            JsonNode node = parse("\"a\\/b\"");
            assertEquals("a/b", node.asText());
        }

        @Test
        void escapeSpecialChars() {
            JsonNode node = parse("\"\\b\\f\\n\\r\\t\"");
            assertEquals("\b\f\n\r\t", node.asText());
        }

        @Test
        void escapeUnicode() {
            JsonNode node = parse("\"\\u0041\\u0042\\u0043\"");
            assertEquals("ABC", node.asText());
        }

        @Test
        void escapeUnicodeAccent() {
            JsonNode node = parse("\"caf\\u00E9\"");
            assertEquals("café", node.asText());
        }
    }

    // ========== Objects ==========

    @Nested
    class Objects {

        @Test
        void emptyObject() {
            JsonNode node = parse("{}");
            assertTrue(node.isObject());
            assertEquals(0, node.size());
        }

        @Test
        void simpleObject() {
            JsonNode node = parse("{\"name\":\"Alice\",\"age\":30}");
            assertTrue(node.isObject());
            assertEquals("Alice", node.get("name").asText());
            assertEquals(30, node.get("age").asInt());
            assertEquals(2, node.size());
        }

        @Test
        void nestedObject() {
            JsonNode node = parse("{\"user\":{\"name\":\"Bob\",\"active\":true}}");
            assertTrue(node.get("user").isObject());
            assertEquals("Bob", node.get("user").get("name").asText());
            assertTrue(node.get("user").get("active").asBoolean());
        }

        @Test
        void objectWithWhitespace() {
            JsonNode node = parse("  {  \"key\"  :  \"value\"  }  ");
            assertEquals("value", node.get("key").asText());
        }

        @Test
        void objectWithAllTypes() {
            String json = """
                    {
                        "string": "hello",
                        "number": 42,
                        "float": 3.14,
                        "bool": true,
                        "nil": null,
                        "array": [1, 2, 3],
                        "nested": {"a": "b"}
                    }
                    """;
            JsonNode node = parse(json);
            assertEquals("hello", node.get("string").asText());
            assertEquals(42, node.get("number").asInt());
            assertEquals(3.14, node.get("float").asDouble(), 0.001);
            assertTrue(node.get("bool").asBoolean());
            assertTrue(node.get("nil").isNull());
            assertTrue(node.get("array").isArray());
            assertTrue(node.get("nested").isObject());
        }
    }

    // ========== Arrays ==========

    @Nested
    class Arrays {

        @Test
        void emptyArray() {
            JsonNode node = parse("[]");
            assertTrue(node.isArray());
            assertEquals(0, node.size());
        }

        @Test
        void simpleArray() {
            JsonNode node = parse("[1, 2, 3]");
            assertTrue(node.isArray());
            assertEquals(3, node.size());
            assertEquals(1, node.get(0).asInt());
            assertEquals(2, node.get(1).asInt());
            assertEquals(3, node.get(2).asInt());
        }

        @Test
        void mixedArray() {
            JsonNode node = parse("[\"a\", 1, true, null]");
            assertEquals(4, node.size());
            assertEquals("a", node.get(0).asText());
            assertEquals(1, node.get(1).asInt());
            assertTrue(node.get(2).asBoolean());
            assertTrue(node.get(3).isNull());
        }

        @Test
        void nestedArray() {
            JsonNode node = parse("[[1, 2], [3, 4]]");
            assertEquals(2, node.size());
            assertEquals(1, node.get(0).get(0).asInt());
            assertEquals(4, node.get(1).get(1).asInt());
        }
    }

    // ========== Complex Structures ==========

    @Nested
    class ComplexStructures {

        @Test
        void languageFile() {
            String json = """
                    {
                        "language": {
                            "id": "fr",
                            "name": "Français"
                        },
                        "messages": {
                            "welcome": "Bienvenue #player_name#!",
                            "goodbye": "Au revoir!"
                        }
                    }
                    """;
            JsonNode node = parse(json);
            assertEquals("fr", node.at("/language/id").asText());
            assertEquals("Français", node.at("/language/name").asText());
            assertEquals("Bienvenue #player_name#!", node.at("/messages/welcome").asText());
        }
    }

    // ========== Error Cases ==========

    @Nested
    class ErrorCases {

        @Test
        void nullInput() {
            assertThrows(JsonParseException.class, () -> new JsonParser(null));
        }

        @Test
        void emptyInput() {
            assertThrows(JsonParseException.class, () -> parse(""));
        }

        @Test
        void whitespaceOnly() {
            assertThrows(JsonParseException.class, () -> parse("   "));
        }

        @Test
        void trailingContent() {
            assertThrows(JsonParseException.class, () -> parse("{} extra"));
        }

        @Test
        void unterminatedString() {
            assertThrows(JsonParseException.class, () -> parse("\"unclosed"));
        }

        @Test
        void invalidEscape() {
            assertThrows(JsonParseException.class, () -> parse("\"bad\\x\""));
        }

        @Test
        void invalidUnicode() {
            assertThrows(JsonParseException.class, () -> parse("\"\\uZZZZ\""));
        }

        @Test
        void truncatedUnicode() {
            assertThrows(JsonParseException.class, () -> parse("\"\\u00\""));
        }

        @Test
        void unterminatedObject() {
            assertThrows(JsonParseException.class, () -> parse("{\"key\": 1"));
        }

        @Test
        void unterminatedArray() {
            assertThrows(JsonParseException.class, () -> parse("[1, 2"));
        }

        @Test
        void missingColon() {
            assertThrows(JsonParseException.class, () -> parse("{\"key\" 1}"));
        }

        @Test
        void missingObjectKey() {
            assertThrows(JsonParseException.class, () -> parse("{123: 1}"));
        }

        @Test
        void invalidValue() {
            assertThrows(JsonParseException.class, () -> parse("undefined"));
        }

        @Test
        void invalidNumber() {
            assertThrows(JsonParseException.class, () -> parse("1."));
        }

        @Test
        void invalidExponent() {
            assertThrows(JsonParseException.class, () -> parse("1e"));
        }

        @Test
        void trailingCommaObject() {
            // Trailing commas are not valid JSON
            assertThrows(JsonParseException.class, () -> parse("{\"a\":1,}"));
        }

        @Test
        void trailingCommaArray() {
            assertThrows(JsonParseException.class, () -> parse("[1,]"));
        }

        @Test
        void controlCharInString() {
            assertThrows(JsonParseException.class, () -> parse("\"hello\u0001world\""));
        }

        @Test
        void incompleteTrue() {
            assertThrows(JsonParseException.class, () -> parse("tru"));
        }

        @Test
        void incompleteFalse() {
            assertThrows(JsonParseException.class, () -> parse("fals"));
        }

        @Test
        void incompleteNull() {
            assertThrows(JsonParseException.class, () -> parse("nul"));
        }

        @Test
        void onlyMinus() {
            assertThrows(JsonParseException.class, () -> parse("-"));
        }

        @Test
        void minusWithoutDigit() {
            assertThrows(JsonParseException.class, () -> parse("-abc"));
        }

        @Test
        void escapeAtEndOfInput() {
            assertThrows(JsonParseException.class, () -> parse("\"hello\\"));
        }
    }

    // ========== JsonParseException ==========

    @Nested
    class ExceptionTests {

        @Test
        void exceptionHasPosition() {
            JsonParseException e = new JsonParseException("test", 42);
            assertEquals(42, e.getPosition());
            assertTrue(e.getMessage().contains("42"));
        }

        @Test
        void exceptionWithCause() {
            RuntimeException cause = new RuntimeException("cause");
            JsonParseException e = new JsonParseException("test", 5, cause);
            assertEquals(5, e.getPosition());
            assertSame(cause, e.getCause());
        }
    }
}
