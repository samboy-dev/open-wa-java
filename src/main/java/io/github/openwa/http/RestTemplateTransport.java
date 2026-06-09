package io.github.openwa.http;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;

/**
 * {@link HttpTransport} implementation backed by Spring's {@link RestTemplate}.
 *
 * <p>Use this in Spring Boot applications to avoid pulling OkHttp onto the classpath:
 * <pre>{@code
 * @Bean
 * @ConditionalOnMissingBean
 * public OpenWAClient openWAClient(RestTemplate restTemplate) {
 *     return OpenWAClient.builder()
 *         .baseUrl(properties.getBaseUrl())
 *         .apiKey(properties.getApiKey())
 *         .transport(restTemplate)          // ← just pass your RestTemplate
 *         .build();
 * }
 * }</pre>
 *
 * <p><b>spring-web is an optional dependency of this SDK.</b>  This class will only
 * be loaded if Spring Web is present on the classpath.
 */
public class RestTemplateTransport implements HttpTransport {

    private static final Logger log = LoggerFactory.getLogger(RestTemplateTransport.class);

    private final RestTemplate restTemplate;

    /** HTTP status code of the most recent call on this instance. */
    private volatile int lastStatus = -1;

    /**
     * Creates a {@link RestTemplateTransport} wrapping the given {@link RestTemplate}.
     *
     * @param restTemplate a pre-configured {@link RestTemplate} (may include interceptors,
     *                     message converters, timeouts, etc.)
     */
    public RestTemplateTransport(RestTemplate restTemplate) {
        if (restTemplate == null) {
            throw new IllegalArgumentException("restTemplate must not be null");
        }
        this.restTemplate = restTemplate;
    }

    @Override
    public String get(String url, Map<String, String> headers) throws IOException {
        log.debug("OpenWA GET → {}", url);
        HttpEntity<Void> entity = new HttpEntity<>(buildHeaders(headers));
        return exchange(url, HttpMethod.GET, entity);
    }

    @Override
    public String post(String url, Map<String, String> headers, String jsonBody) throws IOException {
        log.debug("OpenWA POST → {} body={}", url, jsonBody);
        HttpEntity<String> entity = new HttpEntity<>(jsonBody, buildHeaders(headers));
        return exchange(url, HttpMethod.POST, entity);
    }

    @Override
    public String put(String url, Map<String, String> headers, String jsonBody) throws IOException {
        log.debug("OpenWA PUT → {} body={}", url, jsonBody);
        HttpEntity<String> entity = new HttpEntity<>(jsonBody, buildHeaders(headers));
        return exchange(url, HttpMethod.PUT, entity);
    }

    @Override
    public void delete(String url, Map<String, String> headers) throws IOException {
        log.debug("OpenWA DELETE → {}", url);
        HttpEntity<Void> entity = new HttpEntity<>(buildHeaders(headers));
        exchange(url, HttpMethod.DELETE, entity);
    }

    @Override
    public int lastStatusCode() {
        return lastStatus;
    }

    // -------------------------------------------------------------------------
    // Internals
    // -------------------------------------------------------------------------

    private HttpHeaders buildHeaders(Map<String, String> headers) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            httpHeaders.set(entry.getKey(), entry.getValue());
        }
        return httpHeaders;
    }

    private <T> String exchange(String url, HttpMethod method, HttpEntity<T> entity) throws IOException {
        try {
            ResponseEntity<String> response =
                    restTemplate.exchange(url, method, entity, String.class);
            lastStatus = response.getStatusCodeValue();
            String body = response.getBody() != null ? response.getBody() : "";
            log.debug("OpenWA ← [{}] {}", lastStatus, body);
            return body;
        } catch (HttpStatusCodeException ex) {
            // RestTemplate throws for 4xx/5xx — capture status and body so
            // OpenWAHttpClient can map it to OpenWAException correctly.
            lastStatus = ex.getRawStatusCode();
            String body = ex.getResponseBodyAsString();
            log.debug("OpenWA ← [{}] {}", lastStatus, body);
            return body;
        } catch (Exception ex) {
            throw new IOException("RestTemplate communication error: " + ex.getMessage(), ex);
        }
    }
}
