package io.github.openwa;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.github.openwa.client.AuthClient;
import io.github.openwa.client.MessageClient;
import io.github.openwa.client.SessionClient;
import io.github.openwa.client.WebhookClient;
import io.github.openwa.http.HttpTransport;
import io.github.openwa.http.OpenWAHttpClient;

/**
 * The primary entry point for interacting with the OpenWA Java SDK.
 *
 * <p>Construct an instance using the fluent {@link Builder} pattern. This client is
 * thread-safe and wraps all sub-clients (sessions, messages, webhooks, auth) for easy access.</p>
 *
 * <p><strong>Example Configurations:</strong></p>
 * <pre>{@code
 * // 1. Default OkHttp transport (automatically used if okhttp3 is on the classpath)
 * OpenWAClient client = OpenWAClient.builder()
 *     .baseUrl("http://localhost:2785")
 *     .apiKey("your-api-key")
 *     .build();
 *
 * // 2. Using Spring's RestTemplate as the HTTP engine (no OkHttp needed)
 * OpenWAClient client = OpenWAClient.builder()
 *     .baseUrl("http://localhost:2785")
 *     .apiKey("your-api-key")
 *     .transport(myRestTemplate)
 *     .build();
 *
 * // 3. Custom HttpTransport adapter (implement your own wrapper)
 * OpenWAClient client = OpenWAClient.builder()
 *     .baseUrl("http://localhost:2785")
 *     .apiKey("your-api-key")
 *     .transport(new MyCustomTransport())
 *     .build();
 *
 * // Using the sub-clients to send a text message:
 * String sessionId = "my-bot-session";
 * client.messages().sendText(sessionId, "1234567890", "Hello World!");
 * }</pre>
 */
public class OpenWAClient {

    private final SessionClient sessions;
    private final MessageClient messages;
    private final AuthClient    auth;
    private final WebhookClient webhooks;

    private OpenWAClient(Builder builder) {
        ObjectMapper mapper = buildObjectMapper();

        HttpTransport transport = resolveTransport(builder);

        OpenWAHttpClient httpClient = new OpenWAHttpClient(
                transport,
                mapper,
                builder.baseUrl,
                builder.apiKey
        );

        this.sessions  = new SessionClient(httpClient);
        this.messages  = new MessageClient(httpClient);
        this.auth      = new AuthClient(httpClient);
        this.webhooks  = new WebhookClient(httpClient);
    }

    // -------------------------------------------------------------------------
    // Public Sub-Client Accessors
    // -------------------------------------------------------------------------

    /**
     * Accesses the client responsible for session management (lifecycles, starting/stopping,
     * QR code status polling, etc.).
     *
     * @return The {@link SessionClient} instance.
     */
    public SessionClient sessions() { return sessions; }

    /**
     * Accesses the client responsible for sending text, media, location, contact card, and
     * bulk messaging.
     *
     * @return The {@link MessageClient} instance.
     */
    public MessageClient messages() { return messages; }

    /**
     * Accesses the client responsible for managing system API keys (requires admin-level credentials).
     *
     * @return The {@link AuthClient} instance.
     */
    public AuthClient auth() { return auth; }

    /**
     * Accesses the client responsible for managing webhook subscriptions.
     *
     * @return The {@link WebhookClient} instance.
     */
    public WebhookClient webhooks() { return webhooks; }

    // -------------------------------------------------------------------------
    // Builder Pattern
    // -------------------------------------------------------------------------

    /**
     * Creates a new builder instance to configure the OpenWA SDK.
     *
     * @return A fresh {@link Builder} instance.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder utility class to configure and instantiate the thread-safe {@link OpenWAClient}.
     */
    public static class Builder {

        private String        baseUrl                = "http://localhost:2785";
        private String        apiKey;
        private HttpTransport transport;
        private long          connectTimeoutSeconds  = 10;
        private long          readTimeoutSeconds     = 30;
        private long          writeTimeoutSeconds    = 30;

        private Builder() {}

        /**
         * Sets the base URL of your running OpenWA gateway instance.
         *
         * @param baseUrl The API gateway URL (e.g. {@code "http://localhost:2785"}). Trailing slashes are resolved automatically.
         * @return The builder instance for chaining.
         */
        public Builder baseUrl(String baseUrl) {
            if (baseUrl == null || baseUrl.isEmpty()) {
                throw new IllegalArgumentException("baseUrl must not be null or empty");
            }
            this.baseUrl = baseUrl.endsWith("/")
                    ? baseUrl.substring(0, baseUrl.length() - 1)
                    : baseUrl;
            return this;
        }

        /**
         * Configures the authorization key. This key is typically printed by OpenWA
         * to the console on its first startup, or provisioned via the admin dashboard.
         *
         * @param apiKey The secret key used in the {@code X-API-Key} header.
         * @return The builder instance for chaining.
         */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /**
         * Sets a custom HTTP engine implementing the {@link HttpTransport} interface.
         *
         * <p>Use this option to integrate custom proxy logic, override headers, or run the
         * SDK without OkHttp on the runtime classpath. Timeout settings specified directly
         * on the builder are ignored when passing a custom transport.</p>
         *
         * @param transport A custom implementation of {@link HttpTransport}.
         * @return The builder instance for chaining.
         */
        public Builder transport(HttpTransport transport) {
            this.transport = transport;
            return this;
        }

        /**
         * Convenience builder method that wraps a Spring {@link org.springframework.web.client.RestTemplate}
         * as the client's HTTP engine.
         *
         * <p>Requires {@code spring-web} to be on the classpath. Any connection or read timeout values should
         * be configured directly on the {@code RestTemplate}'s underlying request factory.</p>
         *
         * @param restTemplate A pre-configured {@code RestTemplate} instance.
         * @return The builder instance for chaining.
         */
        public Builder transport(org.springframework.web.client.RestTemplate restTemplate) {
            this.transport = new io.github.openwa.http.RestTemplateTransport(restTemplate);
            return this;
        }

        /**
         * Configures the maximum duration (in seconds) the client will wait to establish a TCP connection.
         * This value is ignored if a custom transport is configured.
         *
         * @param seconds The connection timeout in seconds (default is 10).
         * @return The builder instance for chaining.
         */
        public Builder connectTimeout(long seconds) {
            this.connectTimeoutSeconds = seconds;
            return this;
        }

        /**
         * Configures the maximum duration (in seconds) the client will wait for data bytes once a connection
         * is established. This value is ignored if a custom transport is configured.
         *
         * @param seconds The socket read timeout in seconds (default is 30).
         * @return The builder instance for chaining.
         */
        public Builder readTimeout(long seconds) {
            this.readTimeoutSeconds = seconds;
            return this;
        }

        /**
         * Configures the maximum duration (in seconds) to wait when sending data write requests.
         * This value is ignored if a custom transport is configured.
         *
         * @param seconds The socket write timeout in seconds (default is 30).
         * @return The builder instance for chaining.
         */
        public Builder writeTimeout(long seconds) {
            this.writeTimeoutSeconds = seconds;
            return this;
        }

        /**
         * Assembles all configurations and builds a new {@link OpenWAClient} instance.
         *
         * @return A fully initialized {@link OpenWAClient}.
         * @throws IllegalStateException if the API key is not configured.
         */
        public OpenWAClient build() {
            if (apiKey == null || apiKey.isEmpty()) {
                throw new IllegalStateException("apiKey must be set before calling build()");
            }
            return new OpenWAClient(this);
        }
    }

    // -------------------------------------------------------------------------
    // Internal Utilities & Discovery
    // -------------------------------------------------------------------------

    /**
     * Resolves which HTTP transport engine to use.
     *
     * <p>We dynamically check if the developer specified a transport. If not,
     * we attempt to locate OkHttp on the runtime classpath. If both checks fail,
     * we throw an descriptive exception guiding the developer on how to proceed.</p>
     */
    private static HttpTransport resolveTransport(Builder builder) {
        if (builder.transport != null) {
            return builder.transport;
        }

        // Auto-detect OkHttp via reflection without a hard compile-time dependency requirement
        try {
            Class.forName("okhttp3.OkHttpClient");
            return new io.github.openwa.http.OkHttpTransport(
                    builder.connectTimeoutSeconds,
                    builder.readTimeoutSeconds,
                    builder.writeTimeoutSeconds);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "No HttpTransport was configured and OkHttp (okhttp3) is missing from the classpath.\n" +
                    "To resolve this, please either:\n" +
                    "  (a) Add 'okhttp3:okhttp' as a dependency, or\n" +
                    "  (b) Inject a Spring RestTemplate using '.transport(restTemplate)', or\n" +
                    "  (c) Provide a custom implementation using '.transport(yourCustomAdapter)'.");
        }
    }

    private static ObjectMapper buildObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        return mapper;
    }
}
