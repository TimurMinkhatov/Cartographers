package common;

import java.util.Map;

public class Message {
    private MessageType type;
    private Map<String, Object> data;

    public Message(MessageType type, Map<String, Object> data) {
        this.type = type;
        this.data = data;
    }

    public MessageType getType() { return type; }
    public Map<String, Object> getData() { return data; }

    public enum MessageType {
        CONNECT,
        START_GAME,
        NEW_SHAPE,
        PLACE_SHAPE,
        UPDATE_FIELD,
        GAME_OVER
    }
}