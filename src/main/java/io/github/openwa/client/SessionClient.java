package io.github.openwa.client;

import com.fasterxml.jackson.databind.JavaType;
import io.github.openwa.http.OpenWAHttpClient;
import io.github.openwa.model.session.CreateSessionRequest;
import io.github.openwa.model.session.QRCodeResponse;
import io.github.openwa.model.session.SessionResponse;

import java.util.List;
import java.util.Map;

/**
 * Handles all operations related to WhatsApp sessions, such as starting/stopping
 * the connection, managing the session lifecycle, and retrieving QR codes.
 *
 * <p><strong>Typical Workflow:</strong></p>
 * <ol>
 *   <li>Create a session configuration with {@link #create(String)}.</li>
 *   <li>Call {@link #start(String)} to launch the internal headless browser.</li>
 *   <li>Wait and poll {@link #getStatus(String)} until it returns {@code "qr_ready"}.</li>
 *   <li>Get the base64 QR code with {@link #getQRCode(String)} and display it so the user can scan it.</li>
 *   <li>Poll {@link #getStatus(String)} again until it reaches {@code "ready"}.</li>
 *   <li>Begin sending/receiving messages using the {@link MessageClient}.</li>
 * </ol>
 */
public class SessionClient {

    private final OpenWAHttpClient http;

    public SessionClient(OpenWAHttpClient http) {
        this.http = http;
    }

    // =========================================================================
    // CRUD Operations
    // =========================================================================

    /**
     * Registers a new WhatsApp session under a unique name.
     * Note that the session name must be unique across your OpenWA gateway instance.
     *
     * @param name A unique identifier for the session (should contain only alphanumeric characters
     *             and hyphens, between 3 and 50 characters).
     * @return The created session details.
     */
    public SessionResponse create(String name) {
        return http.post("/sessions", new CreateSessionRequest(name), SessionResponse.class);
    }

    /**
     * Registers a new WhatsApp session with advanced configurations, such as custom proxy settings,
     * browser arguments, or user-agent overrides.
     *
     * @param request The session creation parameters including proxy configurations.
     * @return The created session details.
     */
    public SessionResponse create(CreateSessionRequest request) {
        return http.post("/sessions", request, SessionResponse.class);
    }

    /**
     * Retrieves a list of all active and inactive sessions registered on this OpenWA gateway.
     *
     * @return A list of all available sessions.
     */
    public List<SessionResponse> listAll() {
        JavaType listType = http.getMapper()
                .getTypeFactory()
                .constructCollectionType(List.class, SessionResponse.class);
        return http.get("/sessions", listType);
    }

    /**
     * Finds and retrieves details for a single session using its unique UUID.
     *
     * @param sessionId The UUID of the session you want to find.
     * @return The matching session details.
     */
    public SessionResponse findById(String sessionId) {
        return http.get("/sessions/" + sessionId, SessionResponse.class);
    }

    /**
     * Permanently deletes a session from the gateway, including its cached authentication data
     * (meaning the user will have to scan the QR code again on the next login attempt).
     *
     * @param sessionId The UUID of the session to delete.
     */
    public void delete(String sessionId) {
        http.delete("/sessions/" + sessionId);
    }

    // =========================================================================
    // Lifecycle Management
    // =========================================================================

    /**
     * Spins up the headless browser instance for this session and starts the authentication handshake.
     * This will transition the session status to either {@code "initializing"} or {@code "qr_ready"}.
     *
     * @param sessionId The UUID of the session to start.
     * @return The updated session details.
     */
    public SessionResponse start(String sessionId) {
        return http.post("/sessions/" + sessionId + "/start", SessionResponse.class);
    }

    /**
     * Safely closes the session's browser instance and disconnects it from the WhatsApp servers.
     *
     * @param sessionId The UUID of the session to stop.
     * @return The updated session details (which will now show a status of {@code "disconnected"}).
     */
    public SessionResponse stop(String sessionId) {
        return http.post("/sessions/" + sessionId + "/stop", SessionResponse.class);
    }

    // =========================================================================
    // QR Code Retrieval
    // =========================================================================

    /**
     * Fetches the current QR code associated with the session.
     *
     * <p>The returned {@link QRCodeResponse#getQrCode()} contains a Base64-encoded PNG data-URL
     * (e.g. {@code "data:image/png;base64,..."}) which can be directly embedded in HTML image tags.</p>
     *
     * <p><strong>Note:</strong> This method will throw an exception if the session status is not
     * currently {@code "qr_ready"}.</p>
     *
     * @param sessionId The UUID of the session.
     * @return The QR code string and metadata.
     */
    public QRCodeResponse getQRCode(String sessionId) {
        return http.get("/sessions/" + sessionId + "/qr", QRCodeResponse.class);
    }

    // =========================================================================
    // Convenience Accessors
    // =========================================================================

    /**
     * A helper method to quickly check the status string of a session.
     *
     * <p>Common statuses include: {@code created}, {@code initializing}, {@code qr_ready},
     * {@code authenticating}, {@code ready}, {@code disconnected}, and {@code failed}.</p>
     *
     * @param sessionId The UUID of the session.
     * @return The status string (e.g. "ready" when authenticated and connected).
     */
    public String getStatus(String sessionId) {
        return findById(sessionId).getStatus();
    }

    // =========================================================================
    // Group Management
    // =========================================================================

    /**
     * Lists all WhatsApp group chats that the authenticated user is currently a member of.
     *
     * @param sessionId The UUID of the session.
     * @return A list of groups, where each group is represented as a Map containing its ID and name.
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, String>> getGroups(String sessionId) {
        JavaType listType = http.getMapper()
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class);
        return http.get("/sessions/" + sessionId + "/groups", listType);
    }
}
