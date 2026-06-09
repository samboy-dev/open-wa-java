package io.github.openwa.spring;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the OpenWA Java SDK.
 */
@ConfigurationProperties(prefix = "openwa")
public class OpenWAProperties {

    /**
     * The base URL of the OpenWA Gateway (e.g., http://localhost:2785).
     */
    private String baseUrl = "http://localhost:2785";

    /**
     * The X-API-Key used to authenticate requests.
     */
    private String apiKey;

    /**
     * Connection timeout in seconds (default: 10).
     */
    private long connectTimeout = 10;

    /**
     * Read timeout in seconds (default: 30).
     */
    private long readTimeout = 30;

    /**
     * Write timeout in seconds (default: 30).
     */
    private long writeTimeout = 30;

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public long getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(long connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public long getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(long readTimeout) {
        this.readTimeout = readTimeout;
    }

    public long getWriteTimeout() {
        return writeTimeout;
    }

    public void setWriteTimeout(long writeTimeout) {
        this.writeTimeout = writeTimeout;
    }
}
