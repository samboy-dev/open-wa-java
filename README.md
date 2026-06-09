# OpenWA Java SDK

A Java 8 SDK for the [OpenWA](https://github.com/rmyndharis/OpenWA) WhatsApp API Gateway.
Provides a clean, typed API client for your Spring Boot 2.x projects.

---

## Project Structure

```
open-wa-java/
├── pom.xml
└── src/
    ├── main/java/io/github/openwa/
    │   ├── OpenWAClient.java                   ← Main entry point / builder
    │   ├── exception/
    │   │   └── OpenWAException.java            ← Runtime exception
    │   ├── http/
    │   │   └── OpenWAHttpClient.java           ← Internal HTTP transport (OkHttp)
    │   ├── client/
    │   │   ├── SessionClient.java              ← Session lifecycle management
    │   │   ├── MessageClient.java              ← All message types
    │   │   ├── AuthClient.java                 ← API key management
    │   │   └── WebhookClient.java              ← Webhook management
    │   ├── model/
    │   │   ├── session/
    │   │   │   ├── CreateSessionRequest.java
    │   │   │   ├── SessionResponse.java
    │   │   │   └── QRCodeResponse.java
    │   │   ├── message/
    │   │   │   ├── SendTextRequest.java
    │   │   │   ├── SendMediaRequest.java
    │   │   │   ├── SendLocationRequest.java
    │   │   │   ├── SendBulkMessageRequest.java
    │   │   │   ├── MessageResponse.java
    │   │   │   └── BulkMessageResponse.java
    │   │   ├── auth/
    │   │   │   ├── CreateApiKeyRequest.java
    │   │   │   └── ApiKeyResponse.java
    │   │   └── webhook/
    │   │       ├── CreateWebhookRequest.java
    │   │       └── WebhookResponse.java
    │   └── spring/
    │       ├── OpenWAProperties.java           ← @ConfigurationProperties
    │       └── OpenWAAutoConfiguration.java    ← Spring Boot auto-config
    └── test/java/io/github/openwa/
        └── OpenWAClientTest.java               ← Unit tests (MockWebServer)
```

---

## Step 1 — Install the SDK in your Spring Boot project

### Option A: Install to local Maven repository

```bash
cd C:\Users\Sam\Desktop\Workspace\open-wa-java
mvn install -DskipTests
```

Then add to your Spring Boot project's `pom.xml`:

```xml
<dependency>
    <groupId>io.github.openwa</groupId>
    <artifactId>open-wa-java-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Option B: Copy source files directly

Copy the entire `src/main/java/io/github/openwa/` folder into your project's source tree.
Make sure you have these dependencies in **your** Spring Boot project's `pom.xml`:

```xml
<!-- OkHttp 3.x (Java 8 compatible) -->
<dependency>
    <groupId>com.squareup.okhttp3</groupId>
    <artifactId>okhttp</artifactId>
    <version>3.14.9</version>
</dependency>

<!-- Jackson -->
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
</dependency>
<dependency>
    <groupId>com.fasterxml.jackson.datatype</groupId>
    <artifactId>jackson-datatype-jsr310</artifactId>
</dependency>
```

---

## Step 2 — Configure your Spring Boot application

Add to `application.properties`:

```properties
openwa.base-url=http://localhost:2785
openwa.api-key=dev-admin-key
openwa.connect-timeout=10
openwa.read-timeout=30
openwa.write-timeout=30
```

Or `application.yml`:

```yaml
openwa:
  base-url: http://localhost:2785
  api-key: dev-admin-key
  connect-timeout: 10
  read-timeout: 30
  write-timeout: 30
```

> **Note:** The default API key printed by OpenWA on first startup in development mode is `dev-admin-key`.
> In production, OpenWA generates a secure random key (`owa_k1_...`). Check the console output or the `data/.api-key` file.

---

## Step 3 — Use the SDK in your Spring Boot service

```java
import io.github.openwa.client.MessageClient;
import io.github.openwa.client.SessionClient;
import io.github.openwa.model.session.QRCodeResponse;
import io.github.openwa.model.session.SessionResponse;
import io.github.openwa.model.message.MessageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WhatsAppService {

    // Inject individual clients directly — auto-configured by the SDK
    @Autowired
    private SessionClient sessionClient;

    @Autowired
    private MessageClient messageClient;

    /**
     * Full workflow: create session → start → wait for QR → send message
     */
    public String setupAndSend(String sessionName, String phoneNumber, String message) {

        // 1. Create the session
        SessionResponse session = sessionClient.create(sessionName);
        String sessionId = session.getId();
        System.out.println("Session created: " + sessionId);

        // 2. Start the WhatsApp Web browser connection
        sessionClient.start(sessionId);

        // 3. Poll until QR code is ready (usually takes 2-5 seconds)
        QRCodeResponse qr = null;
        for (int i = 0; i < 30; i++) {
            try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
            String status = sessionClient.getStatus(sessionId);
            if ("qr_ready".equals(status)) {
                qr = sessionClient.getQRCode(sessionId);
                break;
            }
            if ("ready".equals(status)) break; // Already authenticated
        }

        if (qr != null) {
            // Display this to the user — it's a Base64 data-URL image
            System.out.println("QR Code (scan with WhatsApp app): " + qr.getQrCode());

            // 4. Wait for the user to scan (poll for ready status)
            for (int i = 0; i < 60; i++) {
                try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
                if ("ready".equals(sessionClient.getStatus(sessionId))) {
                    System.out.println("Session authenticated!");
                    break;
                }
            }
        }

        // 5. Send the message
        // phoneNumber can be bare digits ("628123456789") or with suffix ("628123456789@c.us")
        MessageResponse result = messageClient.sendText(sessionId, phoneNumber, message);
        System.out.println("Message sent: " + result.getMessageId());
        return result.getMessageId();
    }
}
```

---

## Complete API Reference

### SessionClient

| Method | Description |
|---|---|
| `create(String name)` | Create a new session |
| `create(CreateSessionRequest)` | Create with proxy options |
| `listAll()` | List all sessions |
| `findById(String sessionId)` | Get session details |
| `delete(String sessionId)` | Delete a session |
| `start(String sessionId)` | Start WhatsApp connection |
| `stop(String sessionId)` | Stop WhatsApp connection |
| `getQRCode(String sessionId)` | Get the QR code to scan |
| `getStatus(String sessionId)` | Get current status string |
| `getGroups(String sessionId)` | List groups in this session |

**Session statuses:** `created` → `initializing` → `qr_ready` → `authenticating` → `ready`

---

### MessageClient

| Method | Description |
|---|---|
| `sendText(sessionId, chatId, text)` | Send text message |
| `sendImage(sessionId, chatId, imageUrl)` | Send image from URL |
| `sendImage(sessionId, chatId, imageUrl, caption)` | Send image with caption |
| `sendImageBase64(sessionId, chatId, base64, mimetype, caption)` | Send Base64 image |
| `sendVideo(sessionId, chatId, videoUrl, caption)` | Send video from URL |
| `sendAudio(sessionId, chatId, audioUrl)` | Send audio/voice |
| `sendDocument(sessionId, chatId, url, filename, caption)` | Send document/file |
| `sendLocation(sessionId, chatId, lat, lng, description, address)` | Send location pin |
| `sendContact(sessionId, chatId, contactName, contactNumber)` | Send contact card |
| `sendSticker(sessionId, chatId, stickerUrl)` | Send sticker |
| `reply(sessionId, chatId, quotedMessageId, text)` | Reply to a message |
| `forward(sessionId, fromChatId, toChatId, messageId)` | Forward a message |
| `react(sessionId, chatId, messageId, emoji)` | Add emoji reaction |
| `deleteMessage(sessionId, chatId, messageId, forEveryone)` | Delete message |
| `sendBulk(sessionId, SendBulkMessageRequest)` | Send batch messages |
| `getBatchStatus(sessionId, batchId)` | Poll bulk batch status |
| `cancelBatch(sessionId, batchId)` | Cancel running batch |
| `getMessages(sessionId, chatId, limit, offset)` | Get message history |

**Chat ID format:**
- Individual: `"628123456789@c.us"` (the SDK auto-appends `@c.us` for bare numbers)
- Group: `"120363000123456789@g.us"`

---

### AuthClient (requires admin API key)

| Method | Description |
|---|---|
| `createApiKey(String name)` | Create a new API key |
| `createApiKey(CreateApiKeyRequest)` | Create with role/IP restrictions |
| `listApiKeys()` | List all API keys |
| `getApiKey(String id)` | Get one API key |
| `updateApiKey(String id, Map updates)` | Update API key |
| `deleteApiKey(String id)` | Delete API key |
| `revokeApiKey(String id)` | Deactivate API key |

---

### WebhookClient

| Method | Description |
|---|---|
| `create(sessionId, url, events...)` | Create a webhook |
| `listBySession(String sessionId)` | List webhooks for session |
| `findById(sessionId, webhookId)` | Get webhook details |
| `update(sessionId, webhookId, updates)` | Update a webhook |
| `delete(sessionId, webhookId)` | Delete a webhook |
| `test(sessionId, webhookId)` | Send test payload |

**Available webhook events:**
`message.received`, `message.sent`, `message.ack`, `message.revoked`,
`session.status`, `session.qr`, `session.authenticated`, `session.disconnected`,
`group.join`, `group.leave`, `group.update`

---

## Error Handling

All SDK methods throw `OpenWAException` (a `RuntimeException`) on failure:

```java
import io.github.openwa.exception.OpenWAException;

try {
    MessageResponse msg = messageClient.sendText(sessionId, "628123456789", "Hello!");
} catch (OpenWAException e) {
    System.err.println("HTTP Status: " + e.getHttpStatus());
    System.err.println("Response:    " + e.getResponseBody());
}
```

---

## Running Tests

```bash
cd C:\Users\Sam\Desktop\Workspace\open-wa-java
mvn test
```
