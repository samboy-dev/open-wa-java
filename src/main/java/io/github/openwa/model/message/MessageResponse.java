package io.github.openwa.model.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response returned after successfully sending any message type.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class MessageResponse {

    /** WhatsApp message ID, e.g. {@code "true_628123456789@c.us_3EB0123456789"}. */
    private String messageId;

    /** Unix epoch timestamp (seconds) when the message was sent. */
    private long timestamp;

    public MessageResponse() {}

    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return "MessageResponse{messageId='" + messageId + "', timestamp=" + timestamp + "}";
    }
}
