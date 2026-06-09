package io.github.openwa.model.message;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request body for sending a location pin message.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SendLocationRequest {

    private String chatId;
    private double latitude;
    private double longitude;
    private String description;
    private String address;

    public SendLocationRequest() {}

    public SendLocationRequest(String chatId, double latitude, double longitude) {
        this.chatId    = chatId;
        this.latitude  = latitude;
        this.longitude = longitude;
    }

    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
