package io.github.openwa.model.session;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * QR code response returned by {@code GET /api/sessions/{id}/qr}.
 *
 * <p>The {@code qrCode} field is a data-URL string
 * ({@code "data:image/png;base64,..."}) that can be rendered directly in
 * an {@code <img>} tag or decoded to display in a terminal / Swing UI.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class QRCodeResponse {

    /** Base64 data-URL of the QR code image. */
    private String qrCode;

    /** Current session status (usually {@code "qr_ready"}). */
    private String status;

    public QRCodeResponse() {}

    public String getQrCode() { return qrCode; }
    public void setQrCode(String qrCode) { this.qrCode = qrCode; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    /**
     * Extracts the raw Base64 bytes portion from the data-URL.
     * Returns the full string unchanged if it does not contain a comma.
     */
    public String getBase64Data() {
        if (qrCode != null && qrCode.contains(",")) {
            return qrCode.substring(qrCode.indexOf(',') + 1);
        }
        return qrCode;
    }
}
