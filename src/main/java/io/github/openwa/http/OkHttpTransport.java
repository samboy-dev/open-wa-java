package io.github.openwa.http;

import io.github.openwa.exception.OpenWAException;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * {@link HttpTransport} implementation backed by OkHttp 3.x.
 *
 * <p>This class is used automatically by {@link io.github.openwa.OpenWAClient.Builder}
 * when OkHttp is found on the classpath and no custom transport is provided.
 *
 * <p><b>OkHttp is an optional dependency of this SDK.</b>  If your project does not
 * use OkHttp, supply a different transport (e.g. {@link RestTemplateTransport}) to
 * avoid {@code NoClassDefFoundError}.
 */
public class OkHttpTransport implements HttpTransport {

    private static final Logger log = LoggerFactory.getLogger(OkHttpTransport.class);
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient okHttp;

    /** Status code of the last completed call on this instance. */
    private volatile int lastStatus = -1;

    /**
     * Creates an {@link OkHttpTransport} with the given pre-configured client.
     */
    public OkHttpTransport(OkHttpClient okHttp) {
        this.okHttp = okHttp;
    }

    /**
     * Convenience constructor that creates a default {@link OkHttpClient} with
     * the given timeout values.
     */
    public OkHttpTransport(long connectTimeoutSeconds,
                           long readTimeoutSeconds,
                           long writeTimeoutSeconds) {
        this.okHttp = new OkHttpClient.Builder()
                .connectTimeout(connectTimeoutSeconds, TimeUnit.SECONDS)
                .readTimeout(readTimeoutSeconds, TimeUnit.SECONDS)
                .writeTimeout(writeTimeoutSeconds, TimeUnit.SECONDS)
                .build();
    }

    @Override
    public String get(String url, Map<String, String> headers) throws IOException {
        Request request = buildRequest(url, headers).get().build();
        return execute(request);
    }

    @Override
    public String post(String url, Map<String, String> headers, String jsonBody) throws IOException {
        RequestBody body = RequestBody.create(JSON_MEDIA_TYPE, jsonBody);
        Request request = buildRequest(url, headers).post(body).build();
        return execute(request);
    }

    @Override
    public String put(String url, Map<String, String> headers, String jsonBody) throws IOException {
        RequestBody body = RequestBody.create(JSON_MEDIA_TYPE, jsonBody);
        Request request = buildRequest(url, headers).put(body).build();
        return execute(request);
    }

    @Override
    public void delete(String url, Map<String, String> headers) throws IOException {
        Request request = buildRequest(url, headers).delete().build();
        execute(request);
    }

    @Override
    public int lastStatusCode() {
        return lastStatus;
    }

    // -------------------------------------------------------------------------
    // Internals
    // -------------------------------------------------------------------------

    private Request.Builder buildRequest(String url, Map<String, String> headers) {
        log.debug("OpenWA → {}", url);
        Request.Builder builder = new Request.Builder().url(url);
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            builder.addHeader(entry.getKey(), entry.getValue());
        }
        return builder;
    }

    private String execute(Request request) throws IOException {
        try (Response response = okHttp.newCall(request).execute()) {
            lastStatus = response.code();
            String body = response.body() != null ? response.body().string() : "";
            log.debug("OpenWA ← [{}] {}", lastStatus, body);
            return body;
        }
    }
}
