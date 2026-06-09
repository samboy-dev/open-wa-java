package io.github.openwa.client;

import com.fasterxml.jackson.databind.JavaType;
import io.github.openwa.http.OpenWAHttpClient;
import io.github.openwa.model.session.CreateSessionRequest;
import io.github.openwa.model.session.QRCodeResponse;
import io.github.openwa.model.session.SessionResponse;

import java.util.List;
import java.util.Map;

/**
 * Client for the OpenWA Sessions API ({@code /api/sessions}).
 *
 * <p>Typical usage flow:
 * <ol>
 *   <li>Call {@link #create(String)} to register a session in OpenWA.</li>
 *   <li>Call {@link #start(String)} to launch the headless browser.</li>
 *   <li>Poll {@link #getQRCode(String)} until {@link QRCodeResponse#getStatus()} is
 *       {@code "qr_ready"}, then display the QR code to the user.</li>
 *   <li>The user scans the QR code with their WhatsApp mobile app.</li>
 *   <li>Poll {@link #getStatus(String)} until status is {@code "ready"}.</li>
 *   <li>Send messages via {@link MessageClient}.</li>
 * </ol>
 */
public class SessionClient {

    private final OpenWAHttpClient http;

    public SessionClient(OpenWAHttpClient http) {
        this.http = http;
    }

    // =========================================================================
    // CRUD
    // =========================================================================

    /**
     * Creates a new session with the given name.
     *
     * @param name unique session name (alphanumeric and hyphens, 3–50 chars)
     * @return the newly created session
     */
    public SessionResponse create(String name) {
        return http.post("/sessions", new CreateSessionRequest(name), SessionResponse.class);
    }

    /**
     * Creates a new session with advanced options.
     *
     * @param request fully populated request body
     * @return the newly created session
     */
    public SessionResponse create(CreateSessionRequest request) {
        return http.post("/sessions", request, SessionResponse.class);
    }

    /**
     * Returns all sessions registered in OpenWA.
     *
     * @return list of all sessions
     */
    public List<SessionResponse> listAll() {
        JavaType listType = http.getMapper()
                .getTypeFactory()
                .constructCollectionType(List.class, SessionResponse.class);
        return http.get("/sessions", listType);
    }

    /**
     * Returns a single session by its UUID.
     *
     * @param sessionId the session UUID
     * @return the matching session
     */
    public SessionResponse findById(String sessionId) {
        return http.get("/sessions/" + sessionId, SessionResponse.class);
    }

    /**
     * Deletes a session and its stored WhatsApp authentication data.
     *
     * @param sessionId the session UUID
     */
    public void delete(String sessionId) {
        http.delete("/sessions/" + sessionId);
    }

    // =========================================================================
    // Lifecycle
    // =========================================================================

    /**
     * Starts the headless browser for the session and begins the authentication
     * handshake with WhatsApp.
     *
     * @param sessionId the session UUID
     * @return updated session (status will be {@code "initializing"} or {@code "qr_ready"})
     */
    public SessionResponse start(String sessionId) {
        return http.post("/sessions/" + sessionId + "/start", SessionResponse.class);
    }

    /**
     * Stops the session and disconnects from WhatsApp.
     *
     * @param sessionId the session UUID
     * @return updated session (status will be {@code "disconnected"})
     */
    public SessionResponse stop(String sessionId) {
        return http.post("/sessions/" + sessionId + "/stop", SessionResponse.class);
    }

    // =========================================================================
    // QR Code
    // =========================================================================

    /**
     * Returns the current QR code for the session.
     *
     * <p>The {@link QRCodeResponse#getQrCode()} field is a Base64 data-URL
     * ({@code "data:image/png;base64,..."}).
     *
     * <p>This endpoint returns an error if the session is not in the
     * {@code "qr_ready"} state.
     *
     * @param sessionId the session UUID
     */
    public QRCodeResponse getQRCode(String sessionId) {
        return http.get("/sessions/" + sessionId + "/qr", QRCodeResponse.class);
    }

    // =========================================================================
    // Status shortcut
    // =========================================================================

    /**
     * Convenience method that returns the current status string of the session.
     *
     * <p>Possible values: {@code created}, {@code initializing}, {@code qr_ready},
     * {@code authenticating}, {@code ready}, {@code disconnected}, {@code failed}.
     */
    public String getStatus(String sessionId) {
        return findById(sessionId).getStatus();
    }

    // =========================================================================
    // Groups
    // =========================================================================

    /**
     * Returns the groups the session phone number is a member of.
     *
     * @param sessionId the session UUID
     * @return list of maps with {@code id} and {@code name} keys
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, String>> getGroups(String sessionId) {
        JavaType listType = http.getMapper()
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class);
        return http.get("/sessions/" + sessionId + "/groups", listType);
    }
}
