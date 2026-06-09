package io.github.samboy.model.session;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request body used to create a new WhatsApp session.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateSessionRequest {

    private String name;
    private String proxyUrl;
    private String proxyType;

    public CreateSessionRequest() {}

    public CreateSessionRequest(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    /**
     * Optional proxy URL, e.g. {@code "http://user:pass@proxy.example.com:8080"}.
     */
    public String getProxyUrl() { return proxyUrl; }
    public void setProxyUrl(String proxyUrl) { this.proxyUrl = proxyUrl; }

    /**
     * Optional proxy type: {@code "http"}, {@code "https"}, {@code "socks4"},
     * or {@code "socks5"}.
     */
    public String getProxyType() { return proxyType; }
    public void setProxyType(String proxyType) { this.proxyType = proxyType; }
}
