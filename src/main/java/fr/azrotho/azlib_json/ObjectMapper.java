package fr.azrotho.azlib_json;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class ObjectMapper {

    public JsonNode readTree(File file) throws IOException {
        String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);
        return readTree(content);
    }

    public JsonNode readTree(String content) {
        return new JsonParser(content).parse();
    }

    public JsonNode readTree(InputStream inputStream) throws IOException {
        String content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        return readTree(content);
    }
}
