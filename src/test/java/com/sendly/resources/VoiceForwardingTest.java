package com.sendly.resources;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sendly.Sendly;
import com.sendly.TestHelpers;
import com.sendly.exceptions.NotFoundException;
import com.sendly.exceptions.ValidationException;
import com.sendly.models.Call;
import com.sendly.models.IdempotentRequestOptions;
import com.sendly.models.SetVoiceForwardingRequest;
import com.sendly.models.VoiceForwarding;
import com.sendly.models.VoiceMode;
import com.sendly.models.VoiceNumber;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for call forwarding on voice numbers.
 */
class VoiceForwardingTest {
    private static final String NUMBER_ID = "5f0c1c2e-2a44-4d4b-9d51-0a9b0f6f4a11";
    private static final String PHONE = "+15555550188";

    private static final String FORWARDING_JSON =
        "{\"object\":\"voice_forwarding\",\"numberId\":\"" + NUMBER_ID + "\",\"phoneNumber\":\"" + PHONE + "\"," +
        "\"active\":true,\"forwardTo\":\"+15555550199\",\"ringTimeoutSecs\":20,\"callerId\":\"caller\"," +
        "\"voicemail\":{\"enabled\":true,\"greeting\":null},\"missedCallText\":{\"enabled\":true,\"body\":null}," +
        "\"createdAt\":\"2026-12-01T10:00:00.000Z\",\"updatedAt\":\"2026-12-01T10:00:00.000Z\"}";

    private static final String RINGING_NUMBER_JSON =
        "{\"id\":\"" + NUMBER_ID + "\",\"object\":\"voice_number\",\"phoneNumber\":\"" + PHONE + "\"," +
        "\"phoneNumberType\":\"local\",\"countryCode\":\"US\",\"isDefault\":true," +
        "\"voiceEnabled\":true,\"voiceMode\":\"ring_dashboard\",\"agentId\":null,\"emergencyAddress\":null," +
        "\"ratePerMinute\":{\"inbound\":2,\"outbound\":2,\"agent\":10}}";

    private MockWebServer mockServer;
    private Sendly client;

    @BeforeEach
    void setUp() throws IOException {
        mockServer = new MockWebServer();
        mockServer.start();
        Sendly.Builder builder = new Sendly.Builder()
                .baseUrl(mockServer.url("/").toString())
                .maxRetries(0);
        client = new Sendly("sk_live_123", builder);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockServer.shutdown();
    }

    @Test
    void getForwarding_readsTheSettings() throws Exception {
        mockServer.enqueue(TestHelpers.mockSuccess(FORWARDING_JSON));

        VoiceForwarding fwd = client.voice().numbers().getForwarding(PHONE);

        RecordedRequest request = mockServer.takeRequest();
        assertEquals("GET", request.getMethod());
        assertTrue(request.getPath().endsWith("/voice/numbers/%2B15555550188/forwarding"));
        assertEquals("+15555550199", fwd.getForwardTo());
        assertTrue(fwd.isActive());
        assertTrue(fwd.isVoicemailEnabled());
        assertNull(fwd.getVoicemailGreeting());
        assertTrue(fwd.isMissedCallTextEnabled());
        assertEquals(20, fwd.getRingTimeoutSecs());
    }

    @Test
    void setForwarding_putsOnlyTheFieldsSet() throws Exception {
        mockServer.enqueue(TestHelpers.mockSuccess(FORWARDING_JSON));

        client.voice().numbers().setForwarding(NUMBER_ID, SetVoiceForwardingRequest.builder()
                .forwardTo("+15555550199")
                .ringTimeoutSecs(20)
                .missedCallTextEnabled(true)
                .build(), new IdempotentRequestOptions("fwd-1"));

        RecordedRequest request = mockServer.takeRequest();
        assertEquals("PUT", request.getMethod());
        assertTrue(request.getPath().endsWith("/voice/numbers/" + NUMBER_ID + "/forwarding"));
        assertEquals("fwd-1", request.getHeader("Idempotency-Key"));
        JsonObject body = JsonParser.parseString(request.getBody().readUtf8()).getAsJsonObject();
        assertEquals(JsonParser.parseString(
                "{\"forwardTo\":\"+15555550199\",\"ringTimeoutSecs\":20," +
                "\"missedCallText\":{\"enabled\":true}}"), body);
    }

    @Test
    void setForwarding_requiresForwardTo() {
        assertThrows(ValidationException.class, () -> client.voice().numbers().setForwarding(NUMBER_ID,
                SetVoiceForwardingRequest.builder().forwardTo(" ").build()));
        assertThrows(ValidationException.class, () -> client.voice().numbers().setForwarding("",
                SetVoiceForwardingRequest.builder().forwardTo("+15555550199").build()));
        assertEquals(0, mockServer.getRequestCount());
    }

    @Test
    void deleteForwarding_returnsTheNumber() throws Exception {
        mockServer.enqueue(TestHelpers.mockSuccess(RINGING_NUMBER_JSON));

        VoiceNumber number = client.voice().numbers().deleteForwarding(PHONE);

        assertEquals("DELETE", mockServer.takeRequest().getMethod());
        assertEquals(VoiceMode.RING_DASHBOARD, number.getVoiceMode());
        assertEquals("forward", VoiceMode.FORWARD);
    }

    @Test
    void forwardingNotEnabled_throwsNotFoundException() {
        mockServer.enqueue(new MockResponse()
                .setResponseCode(404)
                .setBody("{\"error\":\"forwarding_not_enabled\",\"message\":\"Call forwarding isn't switched on for this workspace.\"}")
                .addHeader("Content-Type", "application/json"));

        NotFoundException e = assertThrows(NotFoundException.class, () -> client.voice().numbers().getForwarding(PHONE));

        assertEquals("forwarding_not_enabled", e.getApiErrorCode());
    }

    @Test
    void call_readsForwarding() {
        Call call = new Call(JsonParser.parseString(
                "{\"id\":\"c1\",\"forwarding\":{\"to\":\"+15555550199\",\"outcome\":\"answered\",\"voicemailTaken\":false,\"missedCallText\":null}}")
                .getAsJsonObject());

        assertEquals("answered", call.getForwarding().get("outcome").getAsString());
    }
}
