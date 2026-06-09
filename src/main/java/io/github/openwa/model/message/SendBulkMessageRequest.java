package io.github.openwa.model.message;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Map;

/**
 * Request body for sending bulk (batch) messages.
 *
 * <p>Maximum 100 messages per request. Messages are processed asynchronously.
 * Use {@link BulkMessageResponse#getStatusUrl()} to poll batch progress.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SendBulkMessageRequest {

    private String batchId;
    private List<BulkMessageItem> messages;
    private BulkOptions options;

    public SendBulkMessageRequest() {}

    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }

    public List<BulkMessageItem> getMessages() { return messages; }
    public void setMessages(List<BulkMessageItem> messages) { this.messages = messages; }

    public BulkOptions getOptions() { return options; }
    public void setOptions(BulkOptions options) { this.options = options; }

    // =========================================================================
    // Inner classes
    // =========================================================================

    /** A single item in the bulk request. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class BulkMessageItem {

        /** Recipient chat ID. */
        private String chatId;

        /** Message type: {@code "text"}, {@code "image"}, {@code "video"}, {@code "audio"}, {@code "document"}. */
        private String type;

        private BulkContent content;

        /** Optional template variable substitutions. */
        private Map<String, String> variables;

        public BulkMessageItem() {}

        public String getChatId() { return chatId; }
        public void setChatId(String chatId) { this.chatId = chatId; }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public BulkContent getContent() { return content; }
        public void setContent(BulkContent content) { this.content = content; }

        public Map<String, String> getVariables() { return variables; }
        public void setVariables(Map<String, String> variables) { this.variables = variables; }
    }

    /** Content payload for a single bulk item. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class BulkContent {

        private String text;
        private String caption;

        // For media (image / video / audio)
        private MediaRef image;
        private MediaRef video;
        private MediaRef audio;
        private DocumentRef document;

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }

        public String getCaption() { return caption; }
        public void setCaption(String caption) { this.caption = caption; }

        public MediaRef getImage() { return image; }
        public void setImage(MediaRef image) { this.image = image; }

        public MediaRef getVideo() { return video; }
        public void setVideo(MediaRef video) { this.video = video; }

        public MediaRef getAudio() { return audio; }
        public void setAudio(MediaRef audio) { this.audio = audio; }

        public DocumentRef getDocument() { return document; }
        public void setDocument(DocumentRef document) { this.document = document; }
    }

    /** URL / Base64 reference to a media asset (image, video, audio). */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class MediaRef {
        private String url;
        private String base64;
        private String mimetype;

        public MediaRef() {}
        public MediaRef(String url) { this.url = url; }

        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }

        public String getBase64() { return base64; }
        public void setBase64(String base64) { this.base64 = base64; }

        public String getMimetype() { return mimetype; }
        public void setMimetype(String mimetype) { this.mimetype = mimetype; }
    }

    /** URL / Base64 reference to a document asset (with optional filename). */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DocumentRef extends MediaRef {
        private String filename;

        public DocumentRef() {}
        public DocumentRef(String url, String filename) {
            super(url);
            this.filename = filename;
        }

        public String getFilename() { return filename; }
        public void setFilename(String filename) { this.filename = filename; }
    }

    /** Batch processing options. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class BulkOptions {

        /** Delay between messages in milliseconds (min 1000, default 3000). */
        private Integer delayBetweenMessages;

        /** Add a random 0–2 s jitter to the delay (default true). */
        private Boolean randomizeDelay;

        /** Abort the whole batch on the first error (default false). */
        private Boolean stopOnError;

        public Integer getDelayBetweenMessages() { return delayBetweenMessages; }
        public void setDelayBetweenMessages(Integer delay) { this.delayBetweenMessages = delay; }

        public Boolean getRandomizeDelay() { return randomizeDelay; }
        public void setRandomizeDelay(Boolean randomizeDelay) { this.randomizeDelay = randomizeDelay; }

        public Boolean getStopOnError() { return stopOnError; }
        public void setStopOnError(Boolean stopOnError) { this.stopOnError = stopOnError; }
    }
}
