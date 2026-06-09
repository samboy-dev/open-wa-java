package io.github.openwa.http;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.openwa.exception.OpenWAException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Internal HTTP transport layer for the OpenWA Java SDK.
 *
 * <p>Handles URL construction, {@code X-API-Key} header injection,
 * response-code validation, and JSON (de)serialisation via Jackson.
 * All SDK sub-clients ({@code SessionClient}, {@code MessageClient}, …)
 * delegate their HTTP calls to this class.
 *
 * <p>The actual HTTP work is delegated to the injected {@link HttpTransport},
 * which can be OkHttp, Spring {@code RestTemplate}, or any custom adapter.
 *
 * <p><b>Not intended for direct use by application code.</b>
 */
public class OpenWAHttpClient {

    private static final Logger log = LoggerFactory.getLogger(OpenWAHttpClient.class);

    private final HttpTransport transport;
    private final ObjectMapper  mapper;
    private final String        baseUrl;
    private final String        apiKey;

    public OpenWAHttpClient(HttpTransport transport, ObjectMapper mapper,
                            String baseUrl, String apiKey) {
        this.transport = transport;
        this.mapper    = mapper;
        this.baseUrl   = baseUrl;
        this.apiKey    = apiKey;
    }

    // =========================================================================
    // GET
    // =========================================================================

    /**
     * Performs a GET request and deserialises the response body into
     * {@code responseType}.
     */
    public <T> T get(String path, Class<T> responseType) {
        return get(path, mapper.constructType(responseType));
    }

    /**
     * Performs a GET and deserialises the response using a pre-built
     * {@link JavaType} (useful for generic collections).
     */
    public <T> T get(String path, JavaType javaType) {
        String url = buildUrl(path);
        log.debug("OpenWA GET {}", url);
        try {
            String body = transport.get(url, commonHeaders());
            return handleResponse(body, javaType);
        } catch (OpenWAException e) {
            throw e;
        } catch (IOException e) {
            throw new OpenWAException("HTTP communication error: " + e.getMessage(), e);
        }
    }

    // =========================================================================
    // POST
    // =========================================================================

    /**
     * Performs a POST with a JSON body and deserialises the response.
     */
    public <T> T post(String path, Object body, Class<T> responseType) {
        return post(path, body, mapper.constructType(responseType));
    }

    /**
     * Performs a POST with a JSON body and deserialises via a {@link JavaType}.
     */
    public <T> T post(String path, Object body, JavaType javaType) {
        String url = buildUrl(path);
        log.debug("OpenWA POST {}", url);
        try {
            String jsonBody = mapper.writeValueAsString(body);
            log.debug("OpenWA request body: {}", jsonBody);
            String responseBody = transport.post(url, commonHeaders(), jsonBody);
            return handleResponse(responseBody, javaType);
        } catch (OpenWAException e) {
            throw e;
        } catch (IOException e) {
            throw new OpenWAException("HTTP communication error: " + e.getMessage(), e);
        }
    }

    /**
     * Performs a POST with an empty body (e.g. start / stop session).
     */
    public <T> T post(String path, Class<T> responseType) {
        return post(path, emptyBody(), mapper.constructType(responseType));
    }

    // =========================================================================
    // PUT
    // =========================================================================

    public <T> T put(String path, Object body, Class<T> responseType) {
        String url = buildUrl(path);
        log.debug("OpenWA PUT {}", url);
        try {
            String jsonBody = mapper.writeValueAsString(body);
            log.debug("OpenWA request body: {}", jsonBody);
            String responseBody = transport.put(url, commonHeaders(), jsonBody);
            return handleResponse(responseBody, mapper.constructType(responseType));
        } catch (OpenWAException e) {
            throw e;
        } catch (IOException e) {
            throw new OpenWAException("HTTP communication error: " + e.getMessage(), e);
        }
    }

    // =========================================================================
    // DELETE
    // =========================================================================

    /**
     * Performs a DELETE request; discards the response body (204 No Content).
     */
    public void delete(String path) {
        String url = buildUrl(path);
        log.debug("OpenWA DELETE {}", url);
        try {
            transport.delete(url, commonHeaders());
            int status = transport.lastStatusCode();
            if (status >= 400) {
                throw new OpenWAException(status, "");
            }
        } catch (OpenWAException e) {
            throw e;
        } catch (IOException e) {
            throw new OpenWAException("HTTP communication error: " + e.getMessage(), e);
        }
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    /** Returns the pre-configured {@link ObjectMapper} for advanced type construction. */
    public ObjectMapper getMapper() {
        return mapper;
    }

    private String buildUrl(String path) {
        return baseUrl + "/api" + path;
    }

    private Map<String, String> commonHeaders() {
        Map<String, String> headers = new LinkedHashMap<String, String>();
        headers.put("X-API-Key", apiKey);
        headers.put("Accept",    "application/json");
        return headers;
    }

    private static Map<String, Object> emptyBody() {
        return new LinkedHashMap<String, Object>();
    }

    private <T> T handleResponse(String body, JavaType javaType) throws IOException {
        int status = transport.lastStatusCode();
        log.debug("OpenWA response [{}]: {}", status, body);

        if (status >= 400) {
            throw new OpenWAException(status, body);
        }

        if (body == null || body.isEmpty() || javaType.getRawClass() == Void.class) {
            return null;
        }

        return mapper.readValue(body, javaType);
    }
}
