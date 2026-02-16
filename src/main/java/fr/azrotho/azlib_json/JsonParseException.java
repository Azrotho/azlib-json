package fr.azrotho.azlib_json;

public class JsonParseException extends RuntimeException {

    private final int position;

    public JsonParseException(String message, int position) {
        super(message + " (at position " + position + ")");
        this.position = position;
    }

    public JsonParseException(String message, int position, Throwable cause) {
        super(message + " (at position " + position + ")", cause);
        this.position = position;
    }

    public int getPosition() {
        return position;
    }
}
