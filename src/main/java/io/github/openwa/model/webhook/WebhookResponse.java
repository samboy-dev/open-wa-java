package io.github.openwa.model.webhook;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Represents a webhook registration returned by the OpenWA API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class WebhookResponse {

    private String id;
    private String sessionId;
    private String url;
    private List<String> events;
    private boolean active;
    private int retryCount;
    private Date lastTriggeredAt;
    private Date createdAt;
    private Date updatedAt;

    public WebhookResponse() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public List<String> getEvents() { return events; }
    public void setEvents(List<String> events) { this.events = events; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public int getRetryCount() { return retryCount; }
    public void setRetryCount(int retryCount) { this.retryCount = retryCount; }

    public Date getLastTriggeredAt() { return lastTriggeredAt; }
    public void setLastTriggeredAt(Date lastTriggeredAt) { this.lastTriggeredAt = lastTriggeredAt; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "WebhookResponse{id='" + id + "', url='" + url + "', active=" + active + "}";
    }
}
