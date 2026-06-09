package io.github.openwa.exception;

/**
 * Base runtime exception for all OpenWA SDK errors.
 */
public class OpenWAException extends RuntimeException {

    private final int httpStatus;
    private final String responseBody;

    public OpenWAException(String message) {
        super(message);
        this.httpStatus = -1;
        this.responseBody = null;
    }

    public OpenWAException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = -1;
        this.responseBody = null;
    }

    public OpenWAException(int httpStatus, String responseBody) {
        super("OpenWA API error [HTTP " + httpStatus + "]: " + responseBody);
        this.httpStatus = httpStatus;
        this.responseBody = responseBody;
    }

    /**
     * HTTP status code returned by OpenWA, or {@code -1} if the request
     * never reached the server (e.g. connection refused).
     */
    public int getHttpStatus() {
        return httpStatus;
    }

    /**
     * Raw response body from OpenWA, or {@code null} when the error
     * originated before a response was received.
     */
    public String getResponseBody() {
        return responseBody;
    }
}
