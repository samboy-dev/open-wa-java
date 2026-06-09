package io.github.openwa.model.webhook;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Map;

/**
 * Request body for creating a webhook.
 *
 * <p>Available event types:
 * <ul>
 *   <li>{@code message.received}</li>
 *   <li>{@code message.sent}</li>
 *   <li>{@code message.ack}</li>
 *   <li>{@code message.revoked}</li>
 *   <li>{@code session.status}</li>
 *   <li>{@code session.qr}</li>
 *   <li>{@code session.authenticated}</li>
 *   <li>{@code session.disconnected}</li>
 *   <li>{@code group.join}</li>
 *   <li>{@code group.leave}</li>
 *   <li>{@code group.update}</li>
 * </ul>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateWebhookRequest {

    private String url;
    private List<String> events;
    private String secret;
    private Map<String, String> headers;
    private Integer retryCount;

    public CreateWebhookRequest() {}

    public CreateWebhookRequest(String url, List<String> events) {
        this.url    = url;
        this.events = events;
    }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public List<String> getEvents() { return events; }
    public void setEvents(List<String> events) { this.events = events; }

    /** HMAC secret for signature verification. */
    public String getSecret() { return secret; }
    public void setSecret(String secret) { this.secret = secret; }

    /** Custom HTTP headers added to every webhook delivery. */
    public Map<String, String> getHeaders() { return headers; }
    public void setHeaders(Map<String, String> headers) { this.headers = headers; }

    /** Delivery retry attempts on failure (0–5). */
    public Integer getRetryCount() { return retryCount; }
    public void setRetryCount(Integer retryCount) { this.retryCount = retryCount; }
}
