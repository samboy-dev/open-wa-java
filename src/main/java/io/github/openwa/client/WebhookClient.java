package io.github.openwa.client;

import com.fasterxml.jackson.databind.JavaType;
import io.github.openwa.http.OpenWAHttpClient;
import io.github.openwa.model.webhook.CreateWebhookRequest;
import io.github.openwa.model.webhook.WebhookResponse;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Client for the OpenWA Webhooks API
 * ({@code /api/sessions/{sessionId}/webhooks}).
 *
 * <p>Webhooks allow OpenWA to push WhatsApp events (incoming messages,
 * session status changes, etc.) to your application's HTTP endpoint in
 * real time, so you do not need to poll the API.
 */
public class WebhookClient {

    private final OpenWAHttpClient http;

    public WebhookClient(OpenWAHttpClient http) {
        this.http = http;
    }

    // =========================================================================
    // CRUD
    // =========================================================================

    /**
     * Creates a webhook for the given session.
     *
     * @param sessionId the session UUID
     * @param url       the HTTPS endpoint that will receive webhook payloads
     * @param events    event types to subscribe to
     * @return the created webhook
     */
    public WebhookResponse create(String sessionId, String url, String... events) {
        CreateWebhookRequest req = new CreateWebhookRequest(url, Arrays.asList(events));
        return create(sessionId, req);
    }

    /**
     * Creates a webhook using a fully populated request object.
     *
     * @param sessionId the session UUID
     * @param request   fully populated webhook request
     * @return the created webhook
     */
    public WebhookResponse create(String sessionId, CreateWebhookRequest request) {
        return http.post(webhookPath(sessionId), request, WebhookResponse.class);
    }

    /**
     * Lists all webhooks registered for a session.
     *
     * @param sessionId the session UUID
     * @return list of webhooks for the session
     */
    public List<WebhookResponse> listBySession(String sessionId) {
        JavaType listType = http.getMapper()
                .getTypeFactory()
                .constructCollectionType(List.class, WebhookResponse.class);
        return http.get(webhookPath(sessionId), listType);
    }

    /**
     * Returns a single webhook by its UUID.
     *
     * @param sessionId the session UUID
     * @param webhookId the webhook UUID
     * @return the matching webhook
     */
    public WebhookResponse findById(String sessionId, String webhookId) {
        return http.get(webhookPath(sessionId) + "/" + webhookId, WebhookResponse.class);
    }

    /**
     * Updates a webhook (URL, events, secret, headers, retryCount, active flag).
     *
     * @param sessionId the session UUID
     * @param webhookId the webhook UUID
     * @param updates   map of fields to update
     * @return the updated webhook
     */
    public WebhookResponse update(String sessionId, String webhookId, Map<String, Object> updates) {
        return http.put(webhookPath(sessionId) + "/" + webhookId, updates, WebhookResponse.class);
    }

    /**
     * Permanently deletes a webhook.
     *
     * @param sessionId the session UUID
     * @param webhookId the webhook UUID
     */
    public void delete(String sessionId, String webhookId) {
        http.delete(webhookPath(sessionId) + "/" + webhookId);
    }

    // =========================================================================
    // Test
    // =========================================================================

    /**
     * Sends a test payload to the webhook URL and returns the result.
     *
     * @param sessionId the session UUID
     * @param webhookId the webhook UUID
     * @return map with {@code success} (boolean), optional {@code statusCode} (int),
     *         and optional {@code error} (string) keys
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
