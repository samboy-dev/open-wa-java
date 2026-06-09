package io.github.openwa.http;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.openwa.exception.OpenWAException;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

/**
 * Internal HTTP transport layer.
 *
 * <p>Handles request building, {@code X-API-Key} header injection,
 * response code validation, and JSON (de)serialisation.
 * All SDK clients delegate their HTTP calls to this class.
 *
 * <p><b>Not intended for direct use by application code.</b>
 */
public class OpenWAHttpClient {

    private static final Logger log = LoggerFactory.getLogger(OpenWAHttpClient.class);

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient okHttp;
    private final ObjectMapper mapper;
    private final String baseUrl;
    private final String apiKey;

    public OpenWAHttpClient(OkHttpClient okHttp, ObjectMapper mapper,
                            String baseUrl, String apiKey) {
        this.okHttp  = okHttp;
        this.mapper  = mapper;
        this.baseUrl = baseUrl;
        this.apiKey  = apiKey;
    }

    // =========================================================================
    // GET
    // =========================================================================

    /**
     * Performs a GET request and deserialises the response body into
     * {@code responseType}.
     */
    public <T> T get(String path, Class<T> responseType) {
        Request request = buildRequest(path).get().build();
        return execute(request, mapper.constructType(responseType));
    }

    /**
     * Performs a GET and deserialises the response using a pre-built
     * {@link JavaType} (useful for generic collections).
     */
    public <T> T get(String path, JavaType javaType) {
        Request request = buildRequest(path).get().build();
        return execute(request, javaType);
    }

    // =========================================================================
    // POST
    // =========================================================================

    /**
     * Performs a POST with a JSON body and deserialises the response.
     */
    public <T> T post(String path, Object body, Class<T> responseType) {
        Request request = buildRequest(path)
                .post(toJsonBody(body))
                .build();
        return execute(request, mapper.constructType(responseType));
    }

    /**
     * Performs a POST with a JSON body and deserialises via a {@link JavaType}.
     */
    public <T> T post(String path, Object body, JavaType javaType) {
        Request request = buildRequest(path)
                .post(toJsonBody(body))
                .build();
        return execute(request, javaType);
    }

    /**
     * Performs a POST with an empty body (e.g. start / stop session).
     */
    public <T> T post(String path, Class<T> responseType) {
        Request request = buildRequest(path)
                .post(RequestBody.create(JSON, "{}"))
                .build();
        return execute(request, mapper.constructType(responseType));
    }

    // =========================================================================
    // PUT
    // =========================================================================

    public <T> T put(String path, Object body, Class<T> responseType) {
        Request request = buildRequest(path)
                .put(toJsonBody(body))
                .build();
        return execute(request, mapper.constructType(responseType));
    }

    // =========================================================================
    // DELETE
    // =========================================================================

    /**
     * Performs a DELETE request; discards the response body (204 No Content).
     */
    public void delete(String path) {
        Request request = buildRequest(path).delete().build();
        executeVoid(request);
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    /** Returns the pre-configured {@link ObjectMapper} for advanced type construction. */
    public ObjectMapper getMapper() {
        return mapper;
    }

    private Request.Builder buildRequest(String path) {
        String url = baseUrl + "/api" + path;
        log.debug("OpenWA request: {}", url);
        return new Request.Builder()
                .url(url)
                .addHeader("X-API-Key", apiKey)
                .addHeader("Accept", "application/json");
    }

    private RequestBody toJsonBody(Object obj) {
        try {
            String json = mapper.writeValueAsString(obj);
            log.debug("OpenWA request body: {}", json);
            return RequestBody.create(JSON, json);
        } catch (IOException e) {
            throw new OpenWAException("Failed to serialise request body: " + e.getMessage(), e);
        }
    }

    private <T> T execute(Request request, JavaType javaType) {
        try (Response response = okHttp.newCall(request).execute()) {
            String body = response.body() != null ? response.body().string() : "";
            log.debug("OpenWA response [{}]: {}", response.code(), body);

            if (!response.isSuccessful()) {
                throw new OpenWAException(response.code(), body);
            }

            if (body.isEmpty() || javaType.getRawClass() == Void.class) {
                return null;
            }

            return mapper.readValue(body, javaType);
        } catch (OpenWAException e) {
            throw e;
        } catch (IOException e) {
            throw new OpenWAException("HTTP communication error: " + e.getMessage(), e);
        }
    }

    private void executeVoid(Request request) {
        try (Response response = okHttp.newCall(request).execute()) {
            String body = response.body() != null ? response.body().string() : "";
            log.debug("OpenWA response [{}]: {}", response.code(), body);
            if (!response.isSuccessful()) {
                throw new OpenWAException(response.code(), body);
            }
        } catch (OpenWAException e) {
            throw e;
        } catch (IOException e) {
            throw new OpenWAException("HTTP communication error: " + e.getMessage(), e);
        }
    }
}
