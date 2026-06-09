package io.github.openwa;

import io.github.openwa.exception.OpenWAException;
import io.github.openwa.model.message.MessageResponse;
import io.github.openwa.model.session.CreateSessionRequest;
import io.github.openwa.model.session.QRCodeResponse;
import io.github.openwa.model.session.SessionResponse;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

/**
 * Unit tests for the OpenWA Java SDK using an in-process {@link MockWebServer}.
 */
public class OpenWAClientTest {

    private MockWebServer server;
    private OpenWAClient client;

    @Before
    public void setUp() throws IOException {
        server = new MockWebServer();
        server.start();

        client = OpenWAClient.builder()
                .baseUrl(server.url("/").toString().replaceAll("/$", ""))
                .apiKey("test-api-key")
                .build();
    }

    @After
    public void tearDown() throws IOException {
        server.shutdown();
    }

    // =========================================================================
    // Session tests
    // =========================================================================

    @Test
    public void testCreateSession_success() throws Exception {
        String responseBody = "{"
                + "\"id\":\"sess-123\","
                + "\"name\":\"my-bot\","
                + "\"status\":\"created\","
                + "\"createdAt\":\"2025-01-01T00:00:00.000Z\","
                + "\"updatedAt\":\"2025-01-01T00:00:00.000Z\""
                + "}";

        server.enqueue(new MockResponse()
                .setResponseCode(201)
                .setHeader("Content-Type", "application/json")
                .setBody(responseBody));

        SessionResponse session = client.sessions().create("my-bot");

        assertEquals("sess-123", session.getId());
        assertEquals("my-bot",   session.getName());
        assertEquals("created",  session.getStatus());

        RecordedRequest recorded = server.takeRequest();
        assertEquals("POST", recorded.getMethod());
        assertTrue(recorded.getPath().endsWith("/api/sessions"));
        assertEquals("test-api-key", recorded.getHeader("X-API-Key"));
    }

    @Test
    public void testGetQRCode_success() throws Exception {
        String responseBody = "{"
                + "\"qrCode\":\"data:image/png;base64,abc123==\","
                + "\"status\":\"qr_ready\""
                + "}";

        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(responseBody));

        QRCodeResponse qr = client.sessions().getQRCode("sess-123");

        assertEquals("qr_ready", qr.getStatus());
        assertTrue(qr.getQrCode().startsWith("data:image/png;base64,"));
        assertEquals("abc123==", qr.getBase64Data());
    }

    @Test
    public void testStartSession_success() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"id\":\"sess-123\",\"name\":\"my-bot\",\"status\":\"initializing\","
                        + "\"createdAt\":\"2025-01-01T00:00:00.000Z\","
                        + "\"updatedAt\":\"2025-01-01T00:00:00.000Z\"}"));

        SessionResponse result = client.sessions().start("sess-123");

        assertEquals("initializing", result.getStatus());

        RecordedRequest req = server.takeRequest();
        assertTrue(req.getPath().endsWith("/api/sessions/sess-123/start"));
    }

    @Test
    public void testIsReady_true() {
        SessionResponse s = new SessionResponse();
        s.setStatus("ready");
        assertTrue(s.isReady());
    }

    @Test
    public void testIsQrReady_true() {
        SessionResponse s = new SessionResponse();
        s.setStatus("qr_ready");
        assertTrue(s.isQrReady());
    }

    // =========================================================================
    // Message tests
    // =========================================================================

    @Test
    public void testSendText_success() throws Exception {
        String responseBody = "{"
                + "\"messageId\":\"true_628123456789@c.us_ABCDEF\","
                + "\"timestamp\":1700000000"
                + "}";

        server.enqueue(new MockResponse()
                .setResponseCode(201)
                .setHeader("Content-Type", "application/json")
                .setBody(responseBody));

        MessageResponse msg = client.messages()
                .sendText("sess-123", "628123456789", "Hello!");

        assertEquals("true_628123456789@c.us_ABCDEF", msg.getMessageId());
        assertEquals(1700000000L, msg.getTimestamp());

        RecordedRequest req = server.takeRequest();
        assertEquals("POST", req.getMethod());
        assertTrue(req.getPath().endsWith("/api/sessions/sess-123/messages/send-text"));
        // Verify chatId was normalised
        String body = req.getBody().readUtf8();
        assertTrue(body.contains("628123456789@c.us"));
    }

    @Test
    public void testSendText_chatIdAlreadyHasAt_notDoubled() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(201)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"messageId\":\"id\",\"timestamp\":1}"));

        client.messages().sendText("sess-123", "628123456789@c.us", "Hi");

        RecordedRequest req = server.takeRequest();
        String body = req.getBody().readUtf8();
        // Should contain exactly one @c.us, not two
        assertEquals(1, countOccurrences(body, "@c.us"));
    }

    // =========================================================================
    // Error handling tests
    // =========================================================================

    @Test
    public void testHttpError_throwsOpenWAException() {
        server.enqueue(new MockResponse()
                .setResponseCode(404)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"message\":\"Session not found\"}"));

        try {
            client.sessions().findById("nonexistent");
            fail("Expected OpenWAException");
        } catch (OpenWAException e) {
            assertEquals(404, e.getHttpStatus());
            assertTrue(e.getResponseBody().contains("Session not found"));
        }
    }

    @Test
    public void testUnauthorized_throwsOpenWAException() {
        server.enqueue(new MockResponse()
                .setResponseCode(401)
                .setBody("{\"message\":\"Invalid API key\"}"));

        try {
            client.sessions().listAll();
            fail("Expected OpenWAException");
        } catch (OpenWAException e) {
            assertEquals(401, e.getHttpStatus());
        }
    }

    // =========================================================================
    // Builder tests
    // =========================================================================

    @Test(expected = IllegalStateException.class)
    public void testBuilder_noApiKey_throwsException() {
        OpenWAClient.builder()
                .baseUrl("http://localhost:2785")
                .build(); // must throw: no api key
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuilder_emptyBaseUrl_throwsException() {
        OpenWAClient.builder()
                .baseUrl("")
                .apiKey("key")
                .build();
    }

    @Test
    public void testBuilder_trailingSlashStripped() {
        // Should not throw
        OpenWAClient c = OpenWAClient.builder()
                .baseUrl("http://localhost:2785/")
                .apiKey("test-key")
                .build();
        assertNotNull(c);
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private static int countOccurrences(String str, String target) {
        int count = 0;
        int idx   = 0;
        while ((idx = str.indexOf(target, idx)) != -1) {
            count++;
            idx += target.length();
        }
        return count;
    }
}
