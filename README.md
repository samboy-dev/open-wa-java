# OpenWA Java SDK

[![Java Version](https://img.shields.io/badge/Java-8%2B-blue.svg)](https://www.oracle.com/java/technologies/javase-downloads.html)
[![Maven Central](https://img.shields.io/badge/Maven%20Central-1.0.0-green.svg)](https://search.maven.org/)
[![License](https://img.shields.io/badge/License-MIT-purple.svg)](https://opensource.org/licenses/MIT)

A lightweight, high-performance, and pluggable Java 8+ SDK for the [OpenWA WhatsApp API Gateway](https://github.com/rmyndharis/OpenWA).

This SDK provides a fully-typed Java API to control WhatsApp sessions, send text/media messages, configure webhooks, and manage API keys. It works seamlessly in both standalone Java applications and Spring Boot projects.

---

## Key Features

- **Java 8+ Compatibility**: Built on Java 8 to support legacy and modern enterprise environments alike.
- **Zero Hard HTTP Dependencies**: No hard classpath requirements for OkHttp or Spring! Use our pluggable HTTP transport mechanism.
- **OkHttp Support (Auto-detected)**: Automatically uses OkHttp if detected on the classpath.
- **Spring Boot Support (Auto-configured)**: Integrates directly with Spring Boot's auto-config mechanism and can use `RestTemplate` as the underlying HTTP engine.
- **Fully Typed Models**: Complete set of request/response objects for all OpenWA endpoints.
- **Thread-Safe**: Client instances and their sub-clients are entirely thread-safe and reusable.

---

## Project Structure

```
open-wa-java/
├── pom.xml
└── src/
    ├── main/java/io/github/openwa/
    │   ├── OpenWAClient.java                   ← Main builder & entry point
    │   ├── exception/
    │   │   └── OpenWAException.java            ← Runtime exceptions mapping status codes
    │   ├── http/
    │   │   ├── HttpTransport.java              ← Pluggable transport interface
    │   │   ├── OkHttpTransport.java            ← OkHttp 3.x implementation (Optional)
    │   │   ├── RestTemplateTransport.java      ← Spring RestTemplate adapter (Optional)
    │   │   └── OpenWAHttpClient.java           ← Core JSON/HTTP execution layer
    │   ├── client/
    │   │   ├── SessionClient.java              ← Session lifecycle (create, start, qr code)
    │   │   ├── MessageClient.java              ← Chat messages (text, image, audio, bulk)
    │   │   ├── AuthClient.java                 ← API key creation & management
    │   │   └── WebhookClient.java              ← Webhook endpoints registration
    │   ├── model/
    │   │   ├── session/                        ← Session Request/Response models
    │   │   ├── message/                        ← Message Request/Response models
    │   │   ├── auth/                           ← Auth Request/Response models
    │   │   └── webhook/                        ← Webhook Request/Response models
    │   └── spring/
    │       ├── OpenWAProperties.java           ← Spring @ConfigurationProperties
    │       └── OpenWAAutoConfiguration.java    ← Spring Boot auto-config bootstrap
    └── test/java/io/github/openwa/
        └── OpenWAClientTest.java               ← Integration tests (using MockWebServer)
```

---

## Installation

### Add Dependency (Maven)

Include the dependency in your `pom.xml`:

```xml

<dependency>
    <groupId>io.github.samboy</groupId>
    <artifactId>open-wa-java-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

#### Choose Your HTTP Client (Optional)

By default, the SDK compiles with OkHttp and Spring Web marked as **optional dependencies**. This means you must add your preferred client library to your project:

**Option A: Using OkHttp (Recommended for standalone applications)**
```xml
<dependency>
    <groupId>com.squareup.okhttp3</groupId>
    <artifactId>okhttp</artifactId>
    <version>3.14.9</version>
</dependency>
```

**Option B: Using Spring Web (Recommended for Spring Boot applications)**
```xml
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-web</artifactId>
    <version>5.3.31</version>
</dependency>
```

---

## Configuration & Usage

### 1. Plain Java Setup

If you are writing a standard Java application, instantiate the client using the builder:

```java
import io.github.samboy.OpenWAClient;
import io.github.samboy.model.session.SessionResponse;

public class App {
    public static void main(String[] args) {
        // OkHttp is auto-detected on the classpath and used by default
        OpenWAClient client = OpenWAClient.builder()
                .baseUrl("http://localhost:2785")
                .apiKey("your-api-key")
                .connectTimeout(10) // seconds
                .readTimeout(30)    // seconds
                .build();

        // Retrieve sessions
        for (SessionResponse session : client.sessions().listAll()) {
            System.out.println("Active Session: " + session.getId());
        }
    }
}
```

### 2. Spring Boot Integration

The SDK comes with built-in auto-configuration. If `openwa.api-key` is configured, the SDK automatically registers `OpenWAClient` and all sub-clients (`SessionClient`, `MessageClient`, `AuthClient`, `WebhookClient`) as Spring Beans.

#### Step A: Configure Properties

Add the properties to your `application.yml` or `application.properties`:

```yaml
openwa:
  base-url: http://localhost:2785
  api-key: dev-admin-key # Replace with your secure OpenWA key
  connect-timeout: 10
  read-timeout: 30
  write-timeout: 30
```

#### Step B: HTTP Transport Auto-Resolution in Spring Boot
The SDK will resolve the HTTP library dynamically during autoconfiguration:
1. If a bean implementing `HttpTransport` is found, it uses it.
2. If a `RestTemplate` bean is found in the Spring application context, the SDK wraps it in a `RestTemplateTransport` automatically (preventing classpath class-loading errors if OkHttp is not in your project).
3. Otherwise, it falls back to auto-detecting OkHttp on the classpath.

#### Step C: Inject and Use

```java
import io.github.samboy.client.MessageClient;
import io.github.samboy.client.SessionClient;
import io.github.samboy.model.message.MessageResponse;
import io.github.samboy.model.session.SessionResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Autowired
    private SessionClient sessionClient;

    @Autowired
    private MessageClient messageClient;

    public void sendWhatsAppAlert(String sessionName, String targetPhone, String alertMessage) {
        // Create session if it doesn't exist
        SessionResponse session = sessionClient.create(sessionName);
        String sessionId = session.getId();

        // Connect the session to WhatsApp web
        sessionClient.start(sessionId);

        // Send a text message (the SDK automatically appends '@c.us' for bare numbers)
        MessageResponse response = messageClient.sendText(sessionId, targetPhone, alertMessage);
        System.out.println("Alert sent successfully. Message ID: " + response.getMessageId());
    }
}
```

---

## Detailed Pluggable Transports

If you have specific networking requirements (proxies, custom headers, SSL configurations), you can plug in a custom `HttpTransport` adapter during instantiation:

```java
OpenWAClient client = OpenWAClient.builder()
        .baseUrl("http://localhost:2785")
        .apiKey("my-api-key")
        .transport(new HttpTransport() {
            @Override
            public <T> T execute(String method, String url, Object requestBody, Class<T> responseType, java.util.Map<String, String> headers) {
                // Your custom HTTP implementation (e.g. Apache HttpClient, Java 11 HttpClient, WebClient)
                return null; 
            }
        })
        .build();
```

---

## API Reference

### `SessionClient`
Used to manage the life cycle of WhatsApp sessions.

| Method | Description |
|---|---|
| `create(String name)` | Creates a new session with default settings. |
| `create(CreateSessionRequest)` | Creates a session with custom proxies or arguments. |
| `listAll()` | Lists all sessions registered in OpenWA. |
| `findById(String sessionId)` | Gets metadata about a specific session. |
| `delete(String sessionId)` | Deletes a session and clean its storage. |
| `start(String sessionId)` | Connects the session to the browser/WhatsApp Web. |
| `stop(String sessionId)` | Disconnects the session. |
| `getQRCode(String sessionId)` | Returns the current Base64 QR Code string. |
| `getStatus(String sessionId)` | Gets the session state (`qr_ready`, `ready`, etc.). |
| `getGroups(String sessionId)` | Lists all group chats for the active session. |

---

### `MessageClient`
Sends messages, manages media, replies, and manages chat interactivity.

| Method | Description |
|---|---|
| `sendText(sessionId, chatId, text)` | Sends a plain text message. |
| `sendImage(sessionId, chatId, imageUrl, caption)` | Sends an image from a public URL. |
| `sendImageBase64(sessionId, chatId, base64, mimetype, caption)` | Sends an image encoded in Base64. |
| `sendVideo(sessionId, chatId, videoUrl, caption)` | Sends a video file from a URL. |
| `sendAudio(sessionId, chatId, audioUrl)` | Sends an audio track/voice note. |
| `sendDocument(sessionId, chatId, url, filename, caption)` | Sends a document or attachment. |
| `sendLocation(sessionId, chatId, lat, lng, name, address)` | Sends a location pin. |
| `sendContact(sessionId, chatId, contactName, contactNumber)` | Sends a contact card (VCF). |
| `sendSticker(sessionId, chatId, stickerUrl)` | Sends a sticker from a URL. |
| `reply(sessionId, chatId, quotedMessageId, text)` | Replies to a specific message ID. |
| `forward(sessionId, fromChatId, toChatId, messageId)` | Forwards an existing message. |
| `react(sessionId, chatId, messageId, emoji)` | Reacts to a message with an emoji. |
| `deleteMessage(sessionId, chatId, messageId, forEveryone)` | Deletes a message. |
| `sendBulk(sessionId, SendBulkMessageRequest)` | Submits a batch of bulk messages. |
| `getBatchStatus(sessionId, batchId)` | Returns the progress/status of a bulk batch. |
| `cancelBatch(sessionId, batchId)` | Cancels a running bulk transmission. |

---

### `AuthClient` (Requires Admin API Key)
Manages credentials and security tokens.

| Method | Description |
|---|---|
| `createApiKey(String name)` | Generates a new API token. |
| `createApiKey(CreateApiKeyRequest)` | Generates a new token with specific role/IP restrictions. |
| `listApiKeys()` | Lists all created API keys. |
| `getApiKey(String id)` | Retrieves details of an API key. |
| `updateApiKey(String id, Map updates)` | Modifies scopes or roles of an API key. |
| `deleteApiKey(String id)` | Deletes an API key. |

---

### `WebhookClient`
Binds server endpoints to receive incoming messages, status updates, or group events.

| Method | Description |
|---|---|
| `create(sessionId, url, events...)` | Creates a webhook subscription. |
| `listBySession(String sessionId)` | Lists active webhooks for a session. |
| `delete(sessionId, webhookId)` | Unregisters a webhook. |
| `test(sessionId, webhookId)` | Submits a test payload to verify endpoint connectivity. |

---

## Error Handling

All client methods throw a runtime exception `OpenWAException` when a gateway request fails:

```java
import io.github.samboy.exception.OpenWAException;

try{
        messageClient.sendText(sessionId, "1234567890","Hello");
}catch(
OpenWAException e){
        System.err.

println("Failed with status: "+e.getHttpStatus()); // e.g. 404, 401
        System.err.

println("API Response: "+e.getResponseBody());
        }
```

---

## License

This project is open-source and licensed under the [MIT License](LICENSE).
