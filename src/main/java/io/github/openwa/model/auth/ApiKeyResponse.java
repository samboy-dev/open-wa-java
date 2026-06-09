package io.github.openwa.model.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Date;
import java.util.List;

/**
 * Represents an OpenWA API key as returned by the Auth API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiKeyResponse {

    private String id;
    private String name;
    private String keyPrefix;
    private String role;
    private List<String> allowedIps;
    private List<String> allowedSessions;
    private boolean isActive;
    private Date expiresAt;
    private Date lastUsedAt;
    private int usageCount;
    private Date createdAt;

    /** Only populated on creation – the full raw key shown once. */
    private String apiKey;

    public ApiKeyResponse() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getKeyPrefix() { return keyPrefix; }
    public void setKeyPrefix(String keyPrefix) { this.keyPrefix = keyPrefix; }

    /** Role: {@code "admin"}, {@code "operator"}, or {@code "viewer"}. */
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public List<String> getAllowedIps() { return allowedIps; }
    public void setAllowedIps(List<String> allowedIps) { this.allowedIps = allowedIps; }

    public List<String> getAllowedSessions() { return allowedSessions; }
    public void setAllowedSessions(List<String> allowedSessions) { this.allowedSessions = allowedSessions; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Date getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Date expiresAt) { this.expiresAt = expiresAt; }

    public Date getLastUsedAt() { return lastUsedAt; }
    public void setLastUsedAt(Date lastUsedAt) { this.lastUsedAt = lastUsedAt; }

    public int getUsageCount() { return usageCount; }
    public void setUsageCount(int usageCount) { this.usageCount = usageCount; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    /**
     * The full API key string — only present immediately after key creation.
     * Store this value securely; it will never be returned again.
     */
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    @Override
    public String toString() {
        return "ApiKeyResponse{id='" + id + "', name='" + name + "', role='" + role
                + "', keyPrefix='" + keyPrefix + "'}";
    }
}
