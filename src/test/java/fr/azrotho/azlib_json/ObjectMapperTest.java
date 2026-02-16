package fr.azrotho.azlib_json;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ObjectMapperTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void readTreeFromString() {
        JsonNode node = mapper.readTree("{\"key\": \"value\"}");
        assertEquals("value", node.get("key").asText());
    }

    @Test
    void readTreeFromFile(@TempDir Path tempDir) throws IOException {
        Path jsonFile = tempDir.resolve("test.json");
        Files.writeString(jsonFile, """
                {
                    "language": {
                        "id": "en",
                        "name": "English"
                    },
                    "greeting": "Hello!"
                }
                """, StandardCharsets.UTF_8);

        JsonNode node = mapper.readTree(jsonFile.toFile());
        assertEquals("en", node.at("/language/id").asText());
        assertEquals("English", node.at("/language/name").asText());
        assertEquals("Hello!", node.get("greeting").asText());
    }

    @Test
    void readTreeFromInputStream() throws IOException {
        String json = "{\"x\": 42, \"y\": true}";
        InputStream is = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        JsonNode node = mapper.readTree(is);
        assertEquals(42, node.get("x").asInt());
        assertTrue(node.get("y").asBoolean());
    }

    @Test
    void readTreeFromFileNotFound() {
        File nonExistent = new File("/tmp/does_not_exist_azlib_test.json");
        assertThrows(IOException.class, () -> mapper.readTree(nonExistent));
    }

    @Test
    void readTreeFromEmptyString() {
        assertThrows(JsonParseException.class, () -> mapper.readTree(""));
    }

    @Test
    void readTreeComplexLanguageFile(@TempDir Path tempDir) throws IOException {
        Path jsonFile = tempDir.resolve("fr.json");
        Files.writeString(jsonFile, """
                {
                    "language": {
                        "id": "fr",
                        "name": "Français"
                    },
                    "messages": {
                        "welcome": "Bienvenue #player_name# !",
                        "items": ["épée", "bouclier", "potion"]
                    },
                    "config": {
                        "debug": false,
                        "max_players": 100,
                        "version": null
                    }
                }
                """, StandardCharsets.UTF_8);

        JsonNode node = mapper.readTree(jsonFile.toFile());

        // JSON Pointer navigation
        assertEquals("fr", node.at("/language/id").asText());
        assertEquals("Bienvenue #player_name# !", node.at("/messages/welcome").asText());
        assertEquals("épée", node.at("/messages/items/0").asText());
        assertEquals("bouclier", node.at("/messages/items/1").asText());
        assertFalse(node.at("/config/debug").asBoolean());
        assertEquals(100, node.at("/config/max_players").asInt());
        assertTrue(node.at("/config/version").isNull());

        // Missing paths
        assertTrue(node.at("/nonexistent").isMissingNode());
        assertTrue(node.at("/messages/missing").isMissingNode());
    }

    @Test
    void readTreeFromUtf8InputStream() throws IOException {
        String json = "{\"text\": \"héllo wörld àéîôù\"}";
        InputStream is = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        JsonNode node = mapper.readTree(is);
        assertEquals("héllo wörld àéîôù", node.get("text").asText());
    }
}
