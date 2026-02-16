package fr.azrotho.azlib_json;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.util.Iterator;

import static org.junit.jupiter.api.Assertions.*;

class JsonNodeTest {

    // ========== Factory & Type Checks ==========

    @Nested
    class FactoryAndTypes {

        @Test
        void objectNode() {
            JsonNode node = JsonNode.objectNode();
            assertTrue(node.isObject());
            assertFalse(node.isArray());
            assertFalse(node.isTextual());
            assertEquals(JsonNodeType.OBJECT, node.getNodeType());
            assertEquals(0, node.size());
        }

        @Test
        void arrayNode() {
            JsonNode node = JsonNode.arrayNode();
            assertTrue(node.isArray());
            assertFalse(node.isObject());
            assertEquals(JsonNodeType.ARRAY, node.getNodeType());
            assertEquals(0, node.size());
        }

        @Test
        void stringNode() {
            JsonNode node = JsonNode.stringNode("hello");
            assertTrue(node.isTextual());
            assertEquals("hello", node.asText());
            assertEquals(JsonNodeType.STRING, node.getNodeType());
        }

        @Test
        void numberNode() {
            JsonNode node = JsonNode.numberNode(42);
            assertTrue(node.isNumber());
            assertEquals(42, node.asInt());
            assertEquals(42.0, node.asDouble());
            assertEquals("42", node.asText());
            assertEquals(JsonNodeType.NUMBER, node.getNodeType());
        }

        @Test
        void booleanNode() {
            JsonNode trueNode = JsonNode.booleanNode(true);
            JsonNode falseNode = JsonNode.booleanNode(false);
            assertTrue(trueNode.isBoolean());
            assertTrue(trueNode.asBoolean());
            assertFalse(falseNode.asBoolean());
            assertEquals("true", trueNode.asText());
            assertEquals(JsonNodeType.BOOLEAN, trueNode.getNodeType());
        }

        @Test
        void nullNode() {
            JsonNode node = JsonNode.nullNode();
            assertTrue(node.isNull());
            assertEquals("null", node.asText());
            assertEquals(JsonNodeType.NULL, node.getNodeType());
        }

        @Test
        void missingNode() {
            JsonNode node = JsonNode.missingNode();
            assertTrue(node.isMissingNode());
            assertEquals("", node.asText());
            assertEquals("fallback", node.asText("fallback"));
            assertEquals(JsonNodeType.MISSING, node.getNodeType());
        }
    }

    // ========== Object Operations ==========

    @Nested
    class ObjectOperations {

        @Test
        void putAndGet() {
            JsonNode obj = JsonNode.objectNode();
            obj.put("name", JsonNode.stringNode("Alice"));
            obj.put("age", JsonNode.numberNode(30));

            assertEquals("Alice", obj.get("name").asText());
            assertEquals(30, obj.get("age").asInt());
            assertEquals(2, obj.size());
        }

        @Test
        void getNonExistentKey() {
            JsonNode obj = JsonNode.objectNode();
            assertNull(obj.get("missing"));
        }

        @Test
        void getOnNonObject() {
            JsonNode str = JsonNode.stringNode("hello");
            assertNull(str.get("key"));
        }

        @Test
        void has() {
            JsonNode obj = JsonNode.objectNode();
            obj.put("key", JsonNode.stringNode("value"));
            assertTrue(obj.has("key"));
            assertFalse(obj.has("other"));
        }

        @Test
        void hasOnNonObject() {
            assertFalse(JsonNode.stringNode("x").has("key"));
        }

        @Test
        void fieldNames() {
            JsonNode obj = JsonNode.objectNode();
            obj.put("a", JsonNode.nullNode());
            obj.put("b", JsonNode.nullNode());

            Iterator<String> it = obj.fieldNames();
            assertTrue(it.hasNext());
            assertEquals("a", it.next());
            assertEquals("b", it.next());
            assertFalse(it.hasNext());
        }

        @Test
        void fieldNamesOnNonObject() {
            Iterator<String> it = JsonNode.arrayNode().fieldNames();
            assertFalse(it.hasNext());
        }

        @Test
        void fields() {
            JsonNode obj = JsonNode.objectNode();
            obj.put("x", JsonNode.numberNode(1));
            assertEquals(1, obj.fields().size());
        }

        @Test
        void fieldsOnNonObject() {
            assertTrue(JsonNode.stringNode("x").fields().isEmpty());
        }

        @Test
        void putOnNonObjectThrows() {
            assertThrows(IllegalStateException.class, () -> JsonNode.stringNode("x").put("k", JsonNode.nullNode()));
        }
    }

    // ========== Array Operations ==========

    @Nested
    class ArrayOperations {

        @Test
        void addAndGet() {
            JsonNode arr = JsonNode.arrayNode();
            arr.add(JsonNode.stringNode("first"));
            arr.add(JsonNode.numberNode(2));

            assertEquals("first", arr.get(0).asText());
            assertEquals(2, arr.get(1).asInt());
            assertEquals(2, arr.size());
        }

        @Test
        void getOutOfBounds() {
            JsonNode arr = JsonNode.arrayNode();
            arr.add(JsonNode.nullNode());
            assertNull(arr.get(5));
            assertNull(arr.get(-1));
        }

        @Test
        void getIndexOnNonArray() {
            assertNull(JsonNode.objectNode().get(0));
        }

        @Test
        void addOnNonArrayThrows() {
            assertThrows(IllegalStateException.class, () -> JsonNode.objectNode().add(JsonNode.nullNode()));
        }
    }

    // ========== Value Conversions ==========

    @Nested
    class ValueConversions {

        @Test
        void asIntFromString() {
            assertEquals(42, JsonNode.stringNode("42").asInt());
        }

        @Test
        void asIntFromInvalidString() {
            assertEquals(0, JsonNode.stringNode("abc").asInt());
            assertEquals(99, JsonNode.stringNode("abc").asInt(99));
        }

        @Test
        void asIntFromBoolean() {
            assertEquals(1, JsonNode.booleanNode(true).asInt());
            assertEquals(0, JsonNode.booleanNode(false).asInt());
        }

        @Test
        void asIntFromNull() {
            assertEquals(0, JsonNode.nullNode().asInt());
            assertEquals(-1, JsonNode.nullNode().asInt(-1));
        }

        @Test
        void asLong() {
            assertEquals(1234567890123L, JsonNode.numberNode(1234567890123L).asLong());
            assertEquals(42L, JsonNode.stringNode("42").asLong());
            assertEquals(0L, JsonNode.stringNode("bad").asLong());
            assertEquals(5L, JsonNode.stringNode("bad").asLong(5L));
            assertEquals(1L, JsonNode.booleanNode(true).asLong());
            assertEquals(0L, JsonNode.nullNode().asLong());
        }

        @Test
        void asDouble() {
            assertEquals(3.14, JsonNode.numberNode(3.14).asDouble(), 0.001);
            assertEquals(2.5, JsonNode.stringNode("2.5").asDouble(), 0.001);
            assertEquals(0.0, JsonNode.stringNode("bad").asDouble());
            assertEquals(9.9, JsonNode.stringNode("bad").asDouble(9.9));
            assertEquals(1.0, JsonNode.booleanNode(true).asDouble());
            assertEquals(0.0, JsonNode.nullNode().asDouble());
        }

        @Test
        void asBoolean() {
            assertTrue(JsonNode.booleanNode(true).asBoolean());
            assertFalse(JsonNode.booleanNode(false).asBoolean());
            assertTrue(JsonNode.stringNode("true").asBoolean());
            assertFalse(JsonNode.stringNode("false").asBoolean());
            assertTrue(JsonNode.numberNode(1).asBoolean());
            assertFalse(JsonNode.numberNode(0).asBoolean());
            assertFalse(JsonNode.nullNode().asBoolean());
        }

        @Test
        void sizeOnNonContainer() {
            assertEquals(0, JsonNode.stringNode("x").size());
            assertEquals(0, JsonNode.numberNode(1).size());
            assertEquals(0, JsonNode.nullNode().size());
        }
    }

    // ========== JSON Pointer ==========

    @Nested
    class JsonPointer {

        private JsonNode buildTree() {
            // { "language": { "id": "fr", "name": "French" }, "items": [10, 20] }
            JsonNode root = JsonNode.objectNode();
            JsonNode lang = JsonNode.objectNode();
            lang.put("id", JsonNode.stringNode("fr"));
            lang.put("name", JsonNode.stringNode("French"));
            root.put("language", lang);

            JsonNode items = JsonNode.arrayNode();
            items.add(JsonNode.numberNode(10));
            items.add(JsonNode.numberNode(20));
            root.put("items", items);

            return root;
        }

        @Test
        void emptyPointer() {
            JsonNode root = buildTree();
            assertSame(root, root.at(""));
        }

        @Test
        void nullPointer() {
            JsonNode root = buildTree();
            assertSame(root, root.at(null));
        }

        @Test
        void simpleObjectAccess() {
            JsonNode root = buildTree();
            assertEquals("fr", root.at("/language/id").asText());
            assertEquals("French", root.at("/language/name").asText());
        }

        @Test
        void arrayIndexAccess() {
            JsonNode root = buildTree();
            assertEquals(10, root.at("/items/0").asInt());
            assertEquals(20, root.at("/items/1").asInt());
        }

        @Test
        void missingPath() {
            JsonNode root = buildTree();
            assertTrue(root.at("/nonexistent").isMissingNode());
            assertTrue(root.at("/language/nonexistent").isMissingNode());
            assertTrue(root.at("/items/5").isMissingNode());
        }

        @Test
        void invalidArrayIndex() {
            JsonNode root = buildTree();
            assertTrue(root.at("/items/abc").isMissingNode());
        }

        @Test
        void traverseThroughScalar() {
            JsonNode root = buildTree();
            assertTrue(root.at("/language/id/something").isMissingNode());
        }

        @Test
        void traverseThroughMissing() {
            JsonNode root = buildTree();
            assertTrue(root.at("/x/y/z").isMissingNode());
        }

        @Test
        void invalidPointerThrows() {
            JsonNode root = buildTree();
            assertThrows(IllegalArgumentException.class, () -> root.at("no-leading-slash"));
        }

        @Test
        void escapedTokens() {
            // RFC 6901: ~0 -> ~, ~1 -> /
            JsonNode root = JsonNode.objectNode();
            root.put("a/b", JsonNode.stringNode("slash"));
            root.put("c~d", JsonNode.stringNode("tilde"));

            assertEquals("slash", root.at("/a~1b").asText());
            assertEquals("tilde", root.at("/c~0d").asText());
        }
    }

    // ========== toString ==========

    @Nested
    class ToStringTests {

        @Test
        void simpleObject() {
            JsonNode obj = JsonNode.objectNode();
            obj.put("key", JsonNode.stringNode("value"));
            assertEquals("{\"key\":\"value\"}", obj.toString());
        }

        @Test
        void simpleArray() {
            JsonNode arr = JsonNode.arrayNode();
            arr.add(JsonNode.numberNode(1));
            arr.add(JsonNode.booleanNode(true));
            arr.add(JsonNode.nullNode());
            assertEquals("[1,true,null]", arr.toString());
        }

        @Test
        void stringEscaping() {
            JsonNode node = JsonNode.stringNode("hello\nworld\t\"quote\"");
            assertEquals("\"hello\\nworld\\t\\\"quote\\\"\"", node.toString());
        }

        @Test
        void missingNodeToString() {
            assertEquals("<missing>", JsonNode.missingNode().toString());
        }
    }
}
