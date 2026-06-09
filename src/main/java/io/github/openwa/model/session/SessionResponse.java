package io.github.openwa.model.session;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Date;

/**
 * Represents a WhatsApp session returned by the OpenWA API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SessionResponse {

    private String id;
    private String name;
    private String status;
    private String phone;
    private String pushName;
    private Date connectedAt;
    private Date lastActive;
    private Date createdAt;
    private Date updatedAt;

    public SessionResponse() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    /** Session status; one of: created, initializing, qr_ready, authenticating, ready, disconnected, failed */
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPushName() { return pushName; }
    public void setPushName(String pushName) { this.pushName = pushName; }

    public Date getConnectedAt() { return connectedAt; }
    public void setConnectedAt(Date connectedAt) { this.connectedAt = connectedAt; }

    public Date getLastActive() { return lastActive; }
    public void setLastActive(Date lastActive) { this.lastActive = lastActive; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    /** Returns true when the session is fully authenticated and ready to send messages. */
    public boolean isReady() {
        return "ready".equalsIgnoreCase(status);
    }

    /** Returns true when a QR code is available to scan. */
    public boolean isQrReady() {
        return "qr_ready".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return "SessionResponse{id='" + id + "', name='" + name + "', status='" + status + "'}";
    }
}
