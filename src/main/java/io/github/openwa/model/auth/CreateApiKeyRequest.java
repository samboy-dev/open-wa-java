package io.github.openwa.model.auth;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Request body for creating a new API key.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateApiKeyRequest {

    private String name;
    private String role;
    private List<String> allowedIps;
    private List<String> allowedSessions;
    private String expiresAt;

    public CreateApiKeyRequest() {}

    public CreateApiKeyRequest(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    /**
     * Role to assign: {@code "admin"}, {@code "operator"} (default), or {@code "viewer"}.
     */
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public List<String> getAllowedIps() { return allowedIps; }
    public void setAllowedIps(List<String> allowedIps) { this.allowedIps = allowedIps; }

    public List<String> getAllowedSessions() { return allowedSessions; }
    public void setAllowedSessions(List<String> allowedSessions) { this.allowedSessions = allowedSessions; }

    /** ISO-8601 expiration date, e.g. {@code "2027-12-31T23:59:59Z"}. */
    public String getExpiresAt() { return expiresAt; }
    public void setExpiresAt(String expiresAt) { this.expiresAt = expiresAt; }
}
