package io.github.samboy.client;

import com.fasterxml.jackson.databind.JavaType;
import io.github.samboy.http.OpenWAHttpClient;
import io.github.samboy.model.webhook.CreateWebhookRequest;
import io.github.samboy.model.webhook.WebhookResponse;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Handles registration and management of webhook callbacks.
 *
 * <p>Webhooks allow OpenWA to push events (such as incoming messages, status updates,
 * or participant changes) in real time to your system via HTTP POST payloads. This eliminates
 * the need for resource-intensive polling.</p>
 */
public class WebhookClient {

    private final OpenWAHttpClient http;

    public WebhookClient(OpenWAHttpClient http) {
        this.http = http;
    }

    // =========================================================================
    // CRUD Operations
    // =========================================================================

    /**
     * Registers a new webhook callback URL to receive notifications for specific events.
     *
     * @param sessionId The UUID of the session to bind the webhook to.
     * @param url       The HTTPS endpoint on your server that will receive the JSON payloads.
     * @param events    One or more events to subscribe to (e.g. {@code "message.received"}, {@code "session.status"}).
     * @return The registered webhook details.
     */
    public WebhookResponse create(String sessionId, String url, String... events) {
        CreateWebhookRequest req = new CreateWebhookRequest(url, Arrays.asList(events));
        return create(sessionId, req);
    }

    /**
     * Registers a webhook using a pre-configured request payload.
     * Use this when setting advanced properties like HMAC signature secrets or custom headers.
     *
     * @param sessionId The UUID of the session to bind the webhook to.
     * @param request   The configured webhook parameters.
     * @return The registered webhook details.
     */
    public WebhookResponse create(String sessionId, CreateWebhookRequest request) {
        return http.post(webhookPath(sessionId), request, WebhookResponse.class);
    }

    /**
     * Retrieves all webhooks configured for a specific session.
     *
     * @param sessionId The UUID of the session.
     * @return A list of active webhooks.
     */
    public List<WebhookResponse> listBySession(String sessionId) {
        JavaType listType = http.getMapper()
                .getTypeFactory()
                .constructCollectionType(List.class, WebhookResponse.class);
        return http.get(webhookPath(sessionId), listType);
    }

    /**
     * Finds and retrieves metadata for a single webhook by its UUID.
     *
     * @param sessionId The UUID of the session.
     * @param webhookId The UUID of the webhook.
     * @return The matching webhook details.
     */
    public WebhookResponse findById(String sessionId, String webhookId) {
        return http.get(webhookPath(sessionId) + "/" + webhookId, WebhookResponse.class);
    }

    /**
     * Modifies an existing webhook, such as updating its callback URL, modifying the subscribed
     * events list, changing authentication headers, or toggling the active status.
     *
     * @param sessionId The UUID of the session.
     * @param webhookId The UUID of the webhook.
     * @param updates   A map of keys and their new values (e.g., URL, events, active flag).
     * @return The updated webhook details.
     */
    public WebhookResponse update(String sessionId, String webhookId, Map<String, Object> updates) {
        return http.put(webhookPath(sessionId) + "/" + webhookId, updates, WebhookResponse.class);
    }

    /**
     * Permanently deletes a webhook registration. The gateway will immediately stop pushing events
     * to the target callback URL.
     *
     * @param sessionId The UUID of the session.
     * @param webhookId The UUID of the webhook to delete.
     */
    public void delete(String sessionId, String webhookId) {
        http.delete(webhookPath(sessionId) + "/" + webhookId);
    }

    // =========================================================================
    // Diagnostic Tools
    // =========================================================================

    /**
     * Triggers a test notification (ping payload) to the webhook's registered URL.
     * Use this method to verify that your endpoint is reachable and returns a 200 OK status.
     *
     * @param sessionId The UUID of the session.
     * @param webhookId The UUID of the webhook.
     * @return A result map detailing the connection outcome (contains {@code success},
     *         and optional {@code statusCode} / {@code error} messages).
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> test(String sessionId, String webhookId) {
        return http.post(webhookPath(sessionId) + "/" + webhookId + "/test", Map.class);
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private static String webhookPath(String sessionId) {
        return "/sessions/" + sessionId + "/webhooks";
    }
}
