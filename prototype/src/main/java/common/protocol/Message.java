package common.protocol;

import common.entity.enums.MessageType;

import java.io.Serializable;

/** Everything that travels between client and server over OCSF. */
public class Message implements Serializable {
    private final MessageType type;
    private final Object payload;
    private final String requestId;

    public Message(MessageType type, Object payload, String requestId) {
        this.type = type;
        this.payload = payload;
        this.requestId = requestId;
    }

    public MessageType getType() { return type; }
    public Object getPayload() { return payload; }
    public String getRequestId() { return requestId; }
}
