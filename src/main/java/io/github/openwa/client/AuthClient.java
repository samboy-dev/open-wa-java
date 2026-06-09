package io.github.openwa.client;

import com.fasterxml.jackson.databind.JavaType;
import io.github.openwa.http.OpenWAHttpClient;
import io.github.openwa.model.auth.ApiKeyResponse;
import io.github.openwa.model.auth.CreateApiKeyRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles operations related to credentials, scopes, and API key management.
 *
 * <p><strong>Security Warning:</strong> These endpoints allow provisioning and revoking
 * keys that access your gateway. Therefore, all methods in this class require an
 * <strong>admin</strong>-level API key to authenticate.</p>
 */
public class AuthClient {

    private final OpenWAHttpClient http;

    public AuthClient(OpenWAHttpClient http) {
        this.http = http;
    }

    // =========================================================================
    // CRUD Operations
    // =========================================================================

    /**
     * Generates a new API key with a user-friendly name.
     *
     * <p><strong>Important Note:</strong> The fully unmasked raw API key is returned
     * <strong>only once</strong> in the return value's {@link ApiKeyResponse#getApiKey()} field.
     * Save it immediately; once this call returns, there is no way to retrieve it again
     * (subsequent lookups will redact the key for safety).</p>
     *
     * @param name A descriptive name to identify the purpose of this key (e.g. "Dev-Billing-Service").
     * @return The created API key metadata, containing the unmasked token.
     */
    public ApiKeyResponse createApiKey(String name) {
        return http.post("/auth/api-keys", new CreateApiKeyRequest(name), ApiKeyResponse.class);
    }

    /**
     * Generates a new API key using advanced configurations, allowing you to restrict
     * the token's role, bind it to specific IP addresses, or associate it with specific sessions.
     *
     * <p>Similar to the simple creation method, the unmasked token is returned
     * <strong>only once</strong>. Ensure your application saves it upon creation.</p>
     *
     * @param request The advanced parameters configuration.
     * @return The created API key metadata, containing the unmasked token.
     */
    public ApiKeyResponse createApiKey(CreateApiKeyRequest request) {
        return http.post("/auth/api-keys", request, ApiKeyResponse.class);
    }

    /**
     * Lists all API keys registered on this OpenWA instance.
     * For security reasons, the tokens themselves are masked or redacted in the response list.
     *
     * @return A list of all API key records.
     */
    public List<ApiKeyResponse> listApiKeys() {
        JavaType listType = http.getMapper()
                .getTypeFactory()
                .constructCollectionType(List.class, ApiKeyResponse.class);
        return http.get("/auth/api-keys", listType);
    }

    /**
     * Retrieves the metadata of a single API key record using its unique UUID.
     * The token value will be masked.
     *
     * @param apiKeyId The unique UUID of the API key record.
     * @return The corresponding API key details.
     */
    public ApiKeyResponse getApiKey(String apiKeyId) {
        return http.get("/auth/api-keys/" + apiKeyId, ApiKeyResponse.class);
    }

    /**
     * Updates an existing API key's configuration, such as changing its descriptive name,
     * modifying its IP whitelist, or adjusting the sessions it is allowed to control.
     *
     * @param apiKeyId The unique UUID of the API key record.
     * @param updates  A map of fields to update (e.g., name, role, allowedIps, allowedSessions).
     * @return The updated API key metadata.
     */
    public ApiKeyResponse updateApiKey(String apiKeyId, Map<String, Object> updates) {
        return http.put("/auth/api-keys/" + apiKeyId, updates, ApiKeyResponse.class);
    }

    /**
     * Permanently deletes an API key record. Any clients or integrations using the associated
     * token will be immediately blocked from accessing the gateway.
     *
     * @param apiKeyId The unique UUID of the API key to delete.
     */
    public void deleteApiKey(String apiKeyId) {
        http.delete("/auth/api-keys/" + apiKeyId);
    }

    /**
     * Deactivates (revokes) an API key without permanently deleting its metadata.
     * You can use this to temporarily disable access for a credential.
     *
     * @param apiKeyId The unique UUID of the API key to revoke.
     * @return The updated API key record showing {@code active = false}.
     */
    public ApiKeyResponse revokeApiKey(String apiKeyId) {
        return http.post("/auth/api-keys/" + apiKeyId + "/revoke", ApiKeyResponse.class);
    }

    // =========================================================================
    // Security Verification
    // =========================================================================

    /**
     * Verifies the authenticity and permissions of the API key configured on the current client.
     *
     * @param apiKey The raw API key token to inspect.
     * @return A map containing validation results, including {@code valid} (boolean) and {@code role} (string).
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> validateApiKey(String apiKey) {
        // Note: The validate endpoint uses the client's current X-API-Key header to perform validation checks.
        return http.get("/auth/validate", Map.class);
    }
}
