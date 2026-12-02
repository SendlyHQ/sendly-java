package com.sendly.resources;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sendly.Sendly;
import com.sendly.exceptions.NotFoundException;
import com.sendly.exceptions.ValidationException;
import com.sendly.models.CreateEmbedSessionRequest;
import com.sendly.models.EmbedSession;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class EmbedTest {
    private static final String SESSION =
        "{\"object\":\"embed_session\",\"id\":\"embs_0123456789abcdef0123456789abcdef\","
            + "\"token\":\"emb_payload.signature\",\"workspaceId\":\"ws_1\",\"components\":[\"conversation\"],"
            + "\"allowedOrigins\":[\"https://crm.example.com\"],\"contactPhone\":\"+15555550123\",\"readOnly\":false,"
            + "\"theme\":{\"accentColor\":\"#2563eb\",\"appearance\":\"system\",\"radius\":\"md\"},"
            + "\"urls\":{\"conversation\":\"https://sendly.live/embed/conversation?token=emb_payload.signature\"},"
            + "\"testMode\":false,\"expiresAt\":\"2026-12-01T18:15:00.000Z\",\"createdAt\":\"2026-12-01T18:00:00.000Z\"}";

    private MockWebServer mockServer;
    private Sendly client;

    @BeforeEach
    void setUp() throws IOException {
        mockServer = new MockWebServer();
        mockServer.start();
        client = new Sendly("sk_test_123", new Sendly.Builder()
                .baseUrl(mockServer.url("/api/v1").toString())
                .maxRetries(0));
    }

    @AfterEach
    void tearDown() throws IOException {
        mockServer.shutdown();
    }

    @Test
    void testCreateSession_postsTheBodyAndMapsTheSession() throws Exception {
        mockServer.enqueue(new MockResponse().setResponseCode(201).setBody(SESSION)
                .addHeader("Content-Type", "application/json"));

        EmbedSession session = client.embed().createSession(CreateEmbedSessionRequest.builder()
                .component(EmbedSession.COMPONENT_CONVERSATION)
                .contactPhone("+15555550123")
                .allowedOrigin("https://crm.example.com")
                .expiresInMinutes(30)
                .accentColor("#2563eb")
                .build());

        RecordedRequest request = mockServer.takeRequest();
        assertEquals("POST", request.getMethod());
        assertEquals("/api/v1/embed/sessions", request.getPath());
        JsonObject body = JsonParser.parseString(request.getBody().readUtf8()).getAsJsonObject();
        assertEquals("conversation", body.getAsJsonArray("components").get(0).getAsString());
        assertEquals("https://crm.example.com", body.getAsJsonArray("allowedOrigins").get(0).getAsString());
        assertEquals("+15555550123", body.get("contactPhone").getAsString());
        assertEquals(30, body.get("expiresInMinutes").getAsInt());
        assertEquals("#2563eb", body.getAsJsonObject("theme").get("accentColor").getAsString());
        assertEquals(1, body.getAsJsonObject("theme").size());
        assertFalse(body.has("workspaceId"));
        assertFalse(body.has("readOnly"));

        assertEquals("embs_0123456789abcdef0123456789abcdef", session.getId());
        assertEquals("emb_payload.signature", session.getToken());
        assertEquals("ws_1", session.getWorkspaceId());
        assertEquals("#2563eb", session.getTheme().getAccentColor());
        assertTrue(session.getUrls().get("conversation").endsWith("token=emb_payload.signature"));
        assertFalse(session.isReadOnly());
        assertFalse(session.isTestMode());
    }

    @Test
    void testCreateSession_validatesBeforeCallingTheApi() {
        assertThrows(ValidationException.class, () -> client.embed().createSession(null));
        assertThrows(ValidationException.class, () -> client.embed().createSession(
                CreateEmbedSessionRequest.builder().allowedOrigin("https://crm.example.com").build()));
        assertThrows(ValidationException.class, () -> client.embed().createSession(
                CreateEmbedSessionRequest.builder().component("inbox").build()));
        assertThrows(ValidationException.class, () -> client.embed().createSession(
                CreateEmbedSessionRequest.builder().component("conversation")
                        .allowedOrigin("https://crm.example.com").build()));
        assertEquals(0, mockServer.getRequestCount());
    }

    @Test
    void testCreateSession_notEnabled() {
        mockServer.enqueue(new MockResponse().setResponseCode(404)
                .setBody("{\"error\":\"embed_not_enabled\",\"message\":\"Embedded components are not enabled for your account.\"}")
                .addHeader("Content-Type", "application/json"));

        assertThrows(NotFoundException.class, () -> client.embed().createSession(
                CreateEmbedSessionRequest.builder().component("inbox")
                        .allowedOrigin("https://crm.example.com").readOnly(true).build()));
    }
}
