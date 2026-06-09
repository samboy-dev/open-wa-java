package io.github.openwa.client;

import com.fasterxml.jackson.databind.JavaType;
import io.github.openwa.http.OpenWAHttpClient;
import io.github.openwa.model.message.*;

import java.util.*;

/**
 * Client for the OpenWA Messages API
 * ({@code /api/sessions/{sessionId}/messages}).
 *
 * <p>The session must be in {@code "ready"} state before sending any message.
 */
public class MessageClient {

    private final OpenWAHttpClient http;

    public MessageClient(OpenWAHttpClient http) {
        this.http = http;
    }

    // =========================================================================
    // Text
    // =========================================================================

    /**
     * Sends a plain text message.
     *
     * @param sessionId     the session UUID
     * @param chatId        recipient chat ID, e.g. {@code "628123456789@c.us"}
     * @param text          message text (max 4096 chars)
     * @return message response containing the WhatsApp message ID and timestamp
     */
    public MessageResponse sendText(String sessionId, String chatId, String text) {
        return sendText(sessionId, new SendTextRequest(normaliseChatId(chatId), text));
    }

    /**
     * Sends a plain text message using a pre-built request object.
     *
     * @param sessionId the session UUID
     * @param request   fully populated send-text request
     * @return message response containing the WhatsApp message ID and timestamp
     */
    public MessageResponse sendText(String sessionId, SendTextRequest request) {
        return http.post(messagePath(sessionId) + "/send-text", request, MessageResponse.class);
    }

    // =========================================================================
    // Image
    // =========================================================================

    /**
     * Sends an image from a publicly accessible URL.
     *
     * @param sessionId the session UUID
     * @param chatId    recipient chat ID
     * @param imageUrl  publicly accessible image URL
     * @return message response
     */
    public MessageResponse sendImage(String sessionId, String chatId, String imageUrl) {
        return sendImage(sessionId, chatId, imageUrl, null);
    }

    /**
     * Sends an image from a URL with an optional caption.
     */
    public MessageResponse sendImage(String sessionId, String chatId, String imageUrl, String caption) {
        SendMediaRequest req = SendMediaRequest.fromUrl(normaliseChatId(chatId), imageUrl);
        req.setCaption(caption);
        return http.post(messagePath(sessionId) + "/send-image", req, MessageResponse.class);
    }

    /**
     * Sends a Base64-encoded image.
     *
     * @param base64Data raw Base64 string (without the data-URL prefix)
     * @param mimetype   e.g. {@code "image/jpeg"} or {@code "image/png"}
     */
    public MessageResponse sendImageBase64(String sessionId, String chatId,
                                           String base64Data, String mimetype, String caption) {
        SendMediaRequest req = SendMediaRequest.fromBase64(normaliseChatId(chatId), base64Data, mimetype);
        req.setCaption(caption);
        return http.post(messagePath(sessionId) + "/send-image", req, MessageResponse.class);
    }

    // =========================================================================
    // Video
    // =========================================================================

    /**
     * Sends a video from a publicly accessible URL.
     */
    public MessageResponse sendVideo(String sessionId, String chatId, String videoUrl, String caption) {
        SendMediaRequest req = SendMediaRequest.fromUrl(normaliseChatId(chatId), videoUrl);
        req.setCaption(caption);
        return http.post(messagePath(sessionId) + "/send-video", req, MessageResponse.class);
    }

    // =========================================================================
    // Audio / Voice
    // =========================================================================

    /**
     * Sends an audio/voice message from a publicly accessible URL.
     *
     * @param sessionId the session UUID
     * @param chatId    recipient chat ID
     * @param audioUrl  publicly accessible audio URL
     * @return message response
     */
    public MessageResponse sendAudio(String sessionId, String chatId, String audioUrl) {
        SendMediaRequest req = SendMediaRequest.fromUrl(normaliseChatId(chatId), audioUrl);
        return http.post(messagePath(sessionId) + "/send-audio", req, MessageResponse.class);
    }

    // =========================================================================
    // Document / File
    // =========================================================================

    /**
     * Sends a document from a publicly accessible URL.
     *
     * @param filename display name shown to the recipient
     */
    public MessageResponse sendDocument(String sessionId, String chatId,
                                        String documentUrl, String filename, String caption) {
        SendMediaRequest req = SendMediaRequest.fromUrl(normaliseChatId(chatId), documentUrl);
        req.setFilename(filename);
        req.setCaption(caption);
        return http.post(messagePath(sessionId) + "/send-document", req, MessageResponse.class);
    }

    // =========================================================================
    // Location
    // =========================================================================

    /**
     * Sends a location pin.
     */
    public MessageResponse sendLocation(String sessionId, String chatId,
                                        double latitude, double longitude,
                                        String description, String address) {
        SendLocationRequest req = new SendLocationRequest(normaliseChatId(chatId), latitude, longitude);
        req.setDescription(description);
        req.setAddress(address);
        return http.post(messagePath(sessionId) + "/send-location", req, MessageResponse.class);
    }

    // =========================================================================
    // Contact card
    // =========================================================================

    /**
     * Sends a contact card.
     *
     * @param contactName   display name of the contact
     * @param contactNumber phone number of the contact (digits only)
     */
    public MessageResponse sendContact(String sessionId, String chatId,
                                       String contactName, String contactNumber) {
        Map<String, String> body = new HashMap<String, String>();
        body.put("chatId",        normaliseChatId(chatId));
        body.put("contactName",   contactName);
        body.put("contactNumber", contactNumber);
        return http.post(messagePath(sessionId) + "/send-contact", body, MessageResponse.class);
    }

    // =========================================================================
    // Sticker
    // =========================================================================

    /**
     * Sends a sticker from a URL.
     *
     * @param sessionId  the session UUID
     * @param chatId     recipient chat ID
     * @param stickerUrl publicly accessible sticker image URL
     * @return message response
     */
    public MessageResponse sendSticker(String sessionId, String chatId, String stickerUrl) {
        SendMediaRequest req = SendMediaRequest.fromUrl(normaliseChatId(chatId), stickerUrl);
        return http.post(messagePath(sessionId) + "/send-sticker", req, MessageResponse.class);
    }

    // =========================================================================
    // Reply / Forward / React / Delete
    // =========================================================================

    /**
     * Replies to an existing message, quoting it.
     *
     * @param quotedMessageId the WhatsApp message ID to quote
     * @param text            reply text
     */
    public MessageResponse reply(String sessionId, String chatId,
                                 String quotedMessageId, String text) {
        Map<String, String> body = new HashMap<String, String>();
        body.put("chatId",          normaliseChatId(chatId));
        body.put("quotedMessageId", quotedMessageId);
        body.put("text",            text);
        return http.post(messagePath(sessionId) + "/reply", body, MessageResponse.class);
    }

    /**
     * Forwards a message from one chat to another.
     */
    public MessageResponse forward(String sessionId, String fromChatId,
                                   String toChatId, String messageId) {
        Map<String, String> body = new HashMap<String, String>();
        body.put("fromChatId", normaliseChatId(fromChatId));
        body.put("toChatId",   normaliseChatId(toChatId));
        body.put("messageId",  messageId);
        return http.post(messagePath(sessionId) + "/forward", body, MessageResponse.class);
    }

    /**
     * Adds or removes an emoji reaction to a message.
     * Pass an empty string for {@code emoji} to remove an existing reaction.
     */
    public void react(String sessionId, String chatId, String messageId, String emoji) {
        Map<String, String> body = new HashMap<String, String>();
        body.put("chatId",    normaliseChatId(chatId));
        body.put("messageId", messageId);
        body.put("emoji",     emoji);
        http.post(messagePath(sessionId) + "/react", body, Map.class);
    }

    /**
     * Deletes a message.
     *
     * @param forEveryone if {@code true} the message is deleted for both parties;
     *                    otherwise only for the session owner
     */
    public void deleteMessage(String sessionId, String chatId,
                              String messageId, boolean forEveryone) {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("chatId",      normaliseChatId(chatId));
        body.put("messageId",   messageId);
        body.put("forEveryone", forEveryone);
        http.post(messagePath(sessionId) + "/delete", body, Map.class);
    }

    // =========================================================================
    // Bulk messaging
    // =========================================================================

    /**
     * Submits a bulk (batch) message request.
     *
     * <p>Messages are processed asynchronously with a configurable delay
     * between each send to avoid spam detection.
     *
     * @param sessionId the session UUID
     * @param request   up to 100 messages per call
     * @return batch response with a {@code batchId} for polling status
     */
    public BulkMessageResponse sendBulk(String sessionId, SendBulkMessageRequest request) {
        return http.post(messagePath(sessionId) + "/send-bulk", request, BulkMessageResponse.class);
    }

    /**
     * Polls the status of an in-progress or completed batch.
     *
     * @return raw status map from the API
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getBatchStatus(String sessionId, String batchId) {
        return http.get(messagePath(sessionId) + "/batch/" + batchId, Map.class);
    }

    /**
     * Cancels an in-progress batch.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> cancelBatch(String sessionId, String batchId) {
        return http.post(messagePath(sessionId) + "/batch/" + batchId + "/cancel", Map.class);
    }

    // =========================================================================
    // Message history
    // =========================================================================

    /**
     * Retrieves stored message history for a session.
     *
     * @param sessionId the session UUID
     * @param chatId    optional – filter by chat ID; pass {@code null} for all chats
     * @param limit     optional – max messages to return (default 50)
     * @param offset    optional – pagination offset
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getMessages(String sessionId,
                                                 String chatId,
                                                 Integer limit,
                                                 Integer offset) {
        StringBuilder path = new StringBuilder(messagePath(sessionId));
        List<String> params = new ArrayList<String>();
        if (chatId  != null) params.add("chatId="  + chatId);
        if (limit   != null) params.add("limit="   + limit);
        if (offset  != null) params.add("offset="  + offset);
        if (!params.isEmpty()) {
            path.append("?");
            for (int i = 0; i < params.size(); i++) {
                if (i > 0) path.append("&");
                path.append(params.get(i));
            }
        }
        JavaType listType = http.getMapper()
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class);
        return http.get(path.toString(), listType);
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private static String messagePath(String sessionId) {
        return "/sessions/" + sessionId + "/messages";
    }

    /**
     * Appends {@code "@c.us"} to bare phone numbers.
     * Strings already containing {@code "@"} are returned unchanged.
     */
    public static String normaliseChatId(String chatId) {
        if (chatId == null) return null;
        return chatId.contains("@") ? chatId : chatId + "@c.us";
    }
}
