package io.github.openwa.model.message;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request body for sending a plain text message.
 *
 * <p>The {@code chatId} must follow one of these formats:
 * <ul>
 *   <li>{@code "628123456789@c.us"} – individual chat (country-code + number)</li>
 *   <li>{@code "groupId@g.us"} – group chat</li>
 * </ul>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SendTextRequest {

    /** WhatsApp chat ID of the recipient. */
    private String chatId;

    /** Text content of the message (max 4096 characters). */
    private String text;

    public SendTextRequest() {}

    public SendTextRequest(String chatId, String text) {
        this.chatId = chatId;
        this.text   = text;
    }

    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}
