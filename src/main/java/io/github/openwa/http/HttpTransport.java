package io.github.openwa.http;

import java.io.IOException;
import java.util.Map;

/**
 * Pluggable HTTP transport layer for the OpenWA Java SDK.
 *
 * <p>The SDK ships two built-in implementations:
 * <ul>
 *   <li>{@link OkHttpTransport}  – used automatically when OkHttp is on the classpath</li>
 *   <li>{@link RestTemplateTransport} – for Spring Boot projects using Spring Web</li>
 * </ul>
 *
 * <p>You can also supply your own implementation to use any other HTTP library:
 * <pre>{@code
 * OpenWAClient client = OpenWAClient.builder()
 *     .baseUrl("http://localhost:2785")
 *     .apiKey("your-key")
 *     .transport(new MyCustomTransport())
 *     .build();
 * }</pre>
 */
public interface HttpTransport {

    /**
     * Performs an HTTP GET request.
     *
     * @param url     absolute URL
     * @param headers request headers (including {@code X-API-Key})
     * @return response body as a String
     * @throws IOException on any network error
     */
    String get(String url, Map<String, String> headers) throws IOException;

    /**
     * Performs an HTTP POST request with a JSON body.
     *
     * @param url      absolute URL
     * @param headers  request headers
     * @param jsonBody serialised JSON string (may be {@code "{}"} for empty POST)
     * @return response body as a String
     * @throws IOException on any network error
     */
    String post(String url, Map<String, String> headers, String jsonBody) throws IOException;

    /**
     * Performs an HTTP PUT request with a JSON body.
     *
     * @param url      absolute URL
     * @param headers  request headers
     * @param jsonBody serialised JSON string
     * @return response body as a String
     * @throws IOException on any network error
     */
    String put(String url, Map<String, String> headers, String jsonBody) throws IOException;

    /**
     * Performs an HTTP DELETE request.
     *
     * @param url     absolute URL
     * @param headers request headers
     * @throws IOException on any network error
     */
    void delete(String url, Map<String, String> headers) throws IOException;

    /**
     * Returns the HTTP status code of the most recent call made by this transport
     * on the current thread.
     *
     * <p>The SDK reads this value immediately after each call to decide whether
     * to throw {@link io.github.openwa.exception.OpenWAException}.
     */
    int lastStatusCode();
}
