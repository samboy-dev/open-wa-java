package io.github.samboy.model.message;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request body used for sending all media message types:
 * image, video, audio/voice, document, and sticker.
 *
 * <p>Either {@code url} OR {@code base64} must be provided, not both.
 * When {@code base64} is used, {@code mimetype} is required.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SendMediaRequest {

    private String chatId;
    private String url;
    private String base64;
    private String mimetype;
    private String filename;
    private String caption;

    public SendMediaRequest() {}

    // -------------------------------------------------------------------------
    // Static factory methods for convenience
    // -------------------------------------------------------------------------

    /** Creates a request that sends media from an HTTP/HTTPS URL. */
    public static SendMediaRequest fromUrl(String chatId, String mediaUrl) {
        SendMediaRequest req = new SendMediaRequest();
        req.chatId = chatId;
        req.url    = mediaUrl;
        return req;
    }

    /** Creates a request that sends Base64-encoded media. */
    public static SendMediaRequest fromBase64(String chatId, String base64Data, String mimetype) {
        SendMediaRequest req = new SendMediaRequest();
        req.chatId   = chatId;
        req.base64   = base64Data;
        req.mimetype = mimetype;
        return req;
    }

    // -------------------------------------------------------------------------
    // Getters / setters
    // -------------------------------------------------------------------------

    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getBase64() { return base64; }
    public void setBase64(String base64) { this.base64 = base64; }

    public String getMimetype() { return mimetype; }
    public void setMimetype(String mimetype) { this.mimetype = mimetype; }

    /** Optional filename shown to the recipient (documents). */
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    /** Optional caption shown below the media. */
    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }
}
