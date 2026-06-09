package io.github.openwa.client;

import com.fasterxml.jackson.databind.JavaType;
import io.github.openwa.http.OpenWAHttpClient;
import io.github.openwa.model.auth.ApiKeyResponse;
import io.github.openwa.model.auth.CreateApiKeyRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Client for the OpenWA Auth / API-Key management API
 * ({@code /api/auth/api-keys}).
 *
 * <p>All operations require an <b>admin</b>-level API key.
 */
public class AuthClient {

    private final OpenWAHttpClient http;

    public AuthClient(OpenWAHttpClient http) {
        this.http = http;
    }

    // =========================================================================
    // CRUD
    // =========================================================================

    /**
     * Creates a new API key with an optional role.
     *
     * <p>The full raw key is returned <b>only once</b> in
     * {@link ApiKeyResponse#getApiKey()} — store it immediately.
     *
     * @param name descriptive name (3–100 chars)
     * @return the created key with the raw value in {@code apiKey}
     */
    public ApiKeyResponse createApiKey(String name) {
        return http.post("/auth/api-keys", new CreateApiKeyRequest(name), ApiKeyResponse.class);
    }

    /**
     * Creates a new API key with advanced options (role, IP whitelist, etc.).
     *
     * @param request fully populated request body
     * @return the created key with the raw value in {@code apiKey}
     */
    public ApiKeyResponse createApiKey(CreateApiKeyRequest request) {
        return http.post("/auth/api-keys", request, ApiKeyResponse.class);
    }

    /**
     * Lists all API keys (credentials redacted – only prefixes are shown).
     *
     * @return list of all API key records
     */
    public List<ApiKeyResponse> listApiKeys() {
        JavaType listType = http.getMapper()
                .getTypeFactory()
                .constructCollectionType(List.class, ApiKeyResponse.class);
        return http.get("/auth/api-keys", listType);
    }

    /**
     * Returns details of a single API key by its UUID.
     *
     * @param apiKeyId the API key UUID
     * @return the matching API key record
     */
    public ApiKeyResponse getApiKey(String apiKeyId) {
        return http.get("/auth/api-keys/" + apiKeyId, ApiKeyResponse.class);
    }

    /**
     * Updates name / role / IP whitelist of an existing API key.
     *
     * @param apiKeyId the API key UUID
     * @param updates  map of fields to update (name, role, allowedIps, allowedSessions, expiresAt)
     * @return the updated API key record
     */
    public ApiKeyResponse updateApiKey(String apiKeyId, Map<String, Object> updates) {
        return http.put("/auth/api-keys/" + apiKeyId, updates, ApiKeyResponse.class);
    }

    /**
     * Permanently deletes an API key.
     *
     * @param apiKeyId the API key UUID
     */
    public void deleteApiKey(String apiKeyId) {
        http.delete("/auth/api-keys/" + apiKeyId);
    }

    /**
     * Revokes (deactivates) an API key without deleting it.
     *
     * @param apiKeyId the API key UUID
     * @return the updated API key record with {@code active=false}
     */
    public ApiKeyResponse revokeApiKey(String apiKeyId) {
        return http.post("/auth/api-keys/" + apiKeyId + "/revoke", ApiKeyResponse.class);
    }

    // =========================================================================
    // Validation shortcut
    // =========================================================================

    /**
     * Validates an API key and returns its active status and role.
     *
     * @param apiKey the raw API key value to validate
     * @return map with {@code valid} (boolean) and {@code role} (string) keys
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> validateApiKey(String apiKey) {
        // The validate endpoint reads the key from the X-API-Key header,
        // which is already injected by OpenWAHttpClient.
        // This method is a convenience wrapper for the validate endpoint.
        return http.get("/auth/validate", Map.class);
    }
}
