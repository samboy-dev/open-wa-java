package io.github.samboy.client;

import com.fasterxml.jackson.databind.JavaType;
import io.github.samboy.http.OpenWAHttpClient;
import io.github.samboy.model.message.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles sending messages, media, and interacting with existing chats
 * for a specific active session.
 *
 * <p><strong>Important Note:</strong> Before sending messages, verify that the target session
 * is connected and authenticated (its status must be {@code "ready"}).</p>
 */
public class MessageClient {

    private final OpenWAHttpClient http;

    public MessageClient(OpenWAHttpClient http) {
        this.http = http;
    }

    // =========================================================================
    // Text Messages
    // =========================================================================

    /**
     * Sends a plain text message to a specific contact or group.
     *
     * @param sessionId The active session's UUID handle.
     * @param chatId    The recipient's WhatsApp ID (e.g. {@code "1234567890@c.us"} or a bare phone number).
     *                  If a bare number is provided, the SDK automatically appends {@code "@c.us"}.
     * @param text      The text content of the message (maximum 4096 characters).
     * @return A {@link MessageResponse} confirming the message was sent, including the message ID.
     */
    public MessageResponse sendText(String sessionId, String chatId, String text) {
        return sendText(sessionId, new SendTextRequest(normaliseChatId(chatId), text));
    }

    /**
     * Sends a plain text message using a fully custom request model.
     * Use this when you need finer control over the request payload.
     *
     * @param sessionId The active session's UUID handle.
     * @param request   The pre-configured message request parameters.
     * @return A {@link MessageResponse} containing delivery confirmation metadata.
     */
    public MessageResponse sendText(String sessionId, SendTextRequest request) {
        return http.post(messagePath(sessionId) + "/send-text", request, MessageResponse.class);
    }

    // =========================================================================
    // Image Messages
    // =========================================================================

    /**
     * Sends an image to a contact by pointing to a publicly accessible URL.
     *
     * @param sessionId The active session's UUID handle.
     * @param chatId    The recipient's WhatsApp ID.
     * @param imageUrl  The public HTTP or HTTPS URL of the image.
     * @return A {@link MessageResponse} with delivery details.
     */
    public MessageResponse sendImage(String sessionId, String chatId, String imageUrl) {
        return sendImage(sessionId, chatId, imageUrl, null);
    }

    /**
     * Sends an image from a URL, attaching an optional caption to the message.
     *
     * @param sessionId The active session's UUID handle.
     * @param chatId    The recipient's WhatsApp ID.
     * @param imageUrl  The public HTTP or HTTPS URL of the image.
     * @param caption   The text caption to display underneath the image (optional).
     * @return A {@link MessageResponse} with delivery details.
     */
    public MessageResponse sendImage(String sessionId, String chatId, String imageUrl, String caption) {
        SendMediaRequest req = SendMediaRequest.fromUrl(normaliseChatId(chatId), imageUrl);
        req.setCaption(caption);
        return http.post(messagePath(sessionId) + "/send-image", req, MessageResponse.class);
    }

    /**
     * Sends an image directly using base64 encoded data, bypassing the need for a public URL.
     * Useful for sending dynamically generated charts, local files, or security-sensitive attachments.
     *
     * @param sessionId  The active session's UUID handle.
     * @param chatId     The recipient's WhatsApp ID.
     * @param base64Data The raw Base64 data string (excluding prefixes like "data:image/png;base64,").
     * @param mimetype   The file's MIME type (e.g. {@code "image/png"}, {@code "image/jpeg"}).
     * @param caption    The text caption to display underneath the image (optional).
     * @return A {@link MessageResponse} with delivery details.
     */
    public MessageResponse sendImageBase64(String sessionId, String chatId,
                                           String base64Data, String mimetype, String caption) {
        SendMediaRequest req = SendMediaRequest.fromBase64(normaliseChatId(chatId), base64Data, mimetype);
        req.setCaption(caption);
        return http.post(messagePath(sessionId) + "/send-image", req, MessageResponse.class);
    }

    // =========================================================================
    // Video Messages
    // =========================================================================

    /**
     * Sends a video from a publicly accessible URL, with an optional caption.
     * Note that video codecs must be compatible with mobile device playback (H.264/AAC MP4 is recommended).
     *
     * @param sessionId The active session's UUID handle.
     * @param chatId    The recipient's WhatsApp ID.
     * @param videoUrl  The public HTTP or HTTPS URL of the video file.
     * @param caption   The text caption to display underneath the video (optional).
     * @return A {@link MessageResponse} with delivery details.
     */
    public MessageResponse sendVideo(String sessionId, String chatId, String videoUrl, String caption) {
        SendMediaRequest req = SendMediaRequest.fromUrl(normaliseChatId(chatId), videoUrl);
        req.setCaption(caption);
        return http.post(messagePath(sessionId) + "/send-video", req, MessageResponse.class);
    }

    // =========================================================================
    // Audio / Voice Messages
    // =========================================================================

    /**
     * Sends an audio track or voice note from a public URL.
     * WhatsApp will automatically try to transcode the source file into a compatible format.
     *
     * @param sessionId The active session's UUID handle.
     * @param chatId    The recipient's WhatsApp ID.
     * @param audioUrl  The public HTTP or HTTPS URL of the audio file.
     * @return A {@link MessageResponse} with delivery details.
     */
    public MessageResponse sendAudio(String sessionId, String chatId, String audioUrl) {
        SendMediaRequest req = SendMediaRequest.fromUrl(normaliseChatId(chatId), audioUrl);
        return http.post(messagePath(sessionId) + "/send-audio", req, MessageResponse.class);
    }

    // =========================================================================
    // Document / File Attachments
    // =========================================================================

    /**
     * Sends a generic document or file attachment (like PDFs, ZIPs, spreadsheets) from a URL.
     *
     * @param sessionId   The active session's UUID handle.
     * @param chatId      The recipient's WhatsApp ID.
     * @param documentUrl The public HTTP or HTTPS URL of the document.
     * @param filename    The custom name that will be shown to the recipient (e.g. "Invoice_June.pdf").
     * @param caption     A text description or caption for the document (optional).
     * @return A {@link MessageResponse} with delivery details.
     */
    public MessageResponse sendDocument(String sessionId, String chatId,
                                        String documentUrl, String filename, String caption) {
        SendMediaRequest req = SendMediaRequest.fromUrl(normaliseChatId(chatId), documentUrl);
        req.setFilename(filename);
        req.setCaption(caption);
        return http.post(messagePath(sessionId) + "/send-document", req, MessageResponse.class);
    }

    // =========================================================================
    // Location Pins
    // =========================================================================

    /**
     * Sends a stylized interactive map location pin to a contact.
     *
     * @param sessionId   The active session's UUID handle.
     * @param chatId      The recipient's WhatsApp ID.
     * @param latitude    The latitude of the target location.
     * @param longitude   The longitude of the target location.
     * @param description A short label/name of the place (e.g., "Main Office").
     * @param address     The detailed address (e.g., "123 Main St, New York, NY").
     * @return A {@link MessageResponse} with delivery details.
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
    // Contact Cards
    // =========================================================================

    /**
     * Sends a formatted contact card (vCard) directly inside the chat.
     *
     * @param sessionId     The active session's UUID handle.
     * @param chatId        The recipient's WhatsApp ID.
     * @param contactName   The display name of the contact.
     * @param contactNumber The phone number associated with the contact (digits only).
     * @return A {@link MessageResponse} with delivery details.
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
    // Sticker Messages
    // =========================================================================

    /**
     * Sends a sticker from a public image URL.
     * For best results, use transparent square WebP or PNG images.
     *
     * @param sessionId  The active session's UUID handle.
     * @param chatId     The recipient's WhatsApp ID.
     * @param stickerUrl The public HTTP or HTTPS URL of the image to convert into a sticker.
     * @return A {@link MessageResponse} with delivery details.
     */
    public MessageResponse sendSticker(String sessionId, String chatId, String stickerUrl) {
        SendMediaRequest req = SendMediaRequest.fromUrl(normaliseChatId(chatId), stickerUrl);
        return http.post(messagePath(sessionId) + "/send-sticker", req, MessageResponse.class);
    }

    // =========================================================================
    // Interactivity: Replies, Forwards, Reactions, and Deletions
    // =========================================================================

    /**
     * Replies directly to an existing message in the chat thread, quoting the original message.
     *
     * @param sessionId       The active session's UUID handle.
     * @param chatId          The recipient's WhatsApp ID.
     * @param quotedMessageId The unique WhatsApp ID of the message you wish to quote/reply to.
     * @param text            The reply content.
     * @return A {@link MessageResponse} with delivery details.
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
     * Forwards an existing message to another chat room.
     *
     * @param sessionId  The active session's UUID handle.
     * @param fromChatId The source chat ID where the message currently resides.
     * @param toChatId   The target chat ID where you want to forward the message.
     * @param messageId  The unique ID of the message to forward.
     * @return A {@link MessageResponse} with delivery details.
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
     * Adds or removes an emoji reaction to a specific message.
     *
     * @param sessionId The active session's UUID handle.
     * @param chatId    The chat ID where the target message is located.
     * @param messageId The unique ID of the target message.
     * @param emoji     The emoji character to react with (e.g. "👍", "❤️").
     *                  Pass an empty string {@code ""} or {@code null} to remove a previous reaction.
     */
    public void react(String sessionId, String chatId, String messageId, String emoji) {
        Map<String, String> body = new HashMap<String, String>();
        body.put("chatId",    normaliseChatId(chatId));
        body.put("messageId", messageId);
        body.put("emoji",     emoji);
        http.post(messagePath(sessionId) + "/react", body, Map.class);
    }

    /**
     * Deletes a previously sent message.
     *
     * @param sessionId   The active session's UUID handle.
     * @param chatId      The chat ID containing the message.
     * @param messageId   The unique ID of the message to delete.
     * @param forEveryone If {@code true}, tries to delete/recall the message for all participants
     *                    in the chat (subject to WhatsApp's timeframe limits). If {@code false},
     *                    deletes the message locally for the session user only.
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
    // Bulk Messaging
    // =========================================================================

    /**
     * Submits a list of messages to be sent out in a bulk batch.
     *
     * <p>OpenWA processes bulk messages asynchronously using internal rate-limiting delays
     * to avoid triggering WhatsApp's spam-detection algorithms.</p>
     *
     * @param sessionId The active session's UUID handle.
     * @param request   The bulk request payload containing multiple recipient messages (up to 100).
     * @return A {@link BulkMessageResponse} containing a {@code batchId} to track status.
     */
    public BulkMessageResponse sendBulk(String sessionId, SendBulkMessageRequest request) {
        return http.post(messagePath(sessionId) + "/send-bulk", request, BulkMessageResponse.class);
    }

    /**
     * Retrieves the current status, progress, and error counts of an active or completed bulk batch.
     *
     * @param sessionId The active session's UUID handle.
     * @param batchId   The UUID of the bulk batch to poll.
     * @return A map containing batch progress metrics (e.g. processed, failed, total).
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getBatchStatus(String sessionId, String batchId) {
        return http.get(messagePath(sessionId) + "/batch/" + batchId, Map.class);
    }

    /**
     * Instructs the gateway to cancel a running bulk batch.
     * Any messages in the queue that have not yet been transmitted will be discarded.
     *
     * @param sessionId The active session's UUID handle.
     * @param batchId   The UUID of the bulk batch to cancel.
     * @return A map confirming cancellation status.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> cancelBatch(String sessionId, String batchId) {
        return http.post(messagePath(sessionId) + "/batch/" + batchId + "/cancel", Map.class);
    }

    // =========================================================================
    // Message History Retrieval
    // =========================================================================

    /**
     * Fetches message history logs from the OpenWA gateway.
     *
     * @param sessionId The active session's UUID handle.
     * @param chatId    Optional. Filter history by a specific chat/contact ID (pass {@code null} to fetch from all chats).
     * @param limit     Optional. Maximum number of messages to return (defaults to 50 if {@code null}).
     * @param offset    Optional. Pagination offset (defaults to 0 if {@code null}).
     * @return A list of message details represented as unstructured JSON-like maps.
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
     * Utility method to format phone numbers to WhatsApp's expected syntax.
     * If the ID doesn't contain an {@code "@"} character, it will append {@code "@c.us"}.
     *
     * @param chatId The raw phone number or contact ID.
     * @return The formatted chat ID.
     */
    public static String normaliseChatId(String chatId) {
        if (chatId == null) return null;
        return chatId.contains("@") ? chatId : chatId + "@c.us";
    }
}
