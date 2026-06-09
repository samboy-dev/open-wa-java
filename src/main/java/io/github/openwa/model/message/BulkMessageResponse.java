package io.github.openwa.model.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response returned after submitting a bulk (batch) message request.
 *
 * <p>Bulk messages are processed asynchronously. Poll the
 * {@link #getStatusUrl()} endpoint to track progress.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BulkMessageResponse {

    private String batchId;
    private String status;
    private int totalMessages;
    private String estimatedCompletionTime;
    private String statusUrl;

    public BulkMessageResponse() {}

    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getTotalMessages() { return totalMessages; }
    public void setTotalMessages(int totalMessages) { this.totalMessages = totalMessages; }

    public String getEstimatedCompletionTime() { return estimatedCompletionTime; }
    public void setEstimatedCompletionTime(String estimatedCompletionTime) {
        this.estimatedCompletionTime = estimatedCompletionTime;
    }

    /** Relative path to poll for batch progress, e.g. {@code "/api/sessions/{id}/messages/batch/{batchId}"}. */
    public String getStatusUrl() { return statusUrl; }
    public void setStatusUrl(String statusUrl) { this.statusUrl = statusUrl; }

    @Override
    public String toString() {
        return "BulkMessageResponse{batchId='" + batchId + "', status='" + status
                + "', totalMessages=" + totalMessages + "}";
    }
}
