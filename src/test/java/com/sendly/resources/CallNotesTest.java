package com.sendly.resources;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sendly.Sendly;
import com.sendly.TestHelpers;
import com.sendly.exceptions.SendlyException;
import com.sendly.exceptions.ValidationException;
import com.sendly.models.Call;
import com.sendly.models.CallSummary;
import com.sendly.models.UpdateVoiceAgentRequest;
import com.sendly.models.VoiceAgent;
import com.sendly.models.VoiceAgentHandover;
import com.sendly.models.VoiceCallSummarySettings;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for call notes and the agent handover to a person (preview).
 */
class CallNotesTest {
    private static final String CALL_ID = "6f1c2d3e-4a5b-4c6d-8e9f-0a1b2c3d4e5f";
    private static final String NOTES_JSON =
        "{\"object\":\"call_summary\",\"callId\":\"" + CALL_ID + "\",\"status\":\"ready\"," +
        "\"summary\":\"The caller asked to move their cleaning to Friday.\"," +
        "\"callerIntent\":\"Reschedule a cleaning.\",\"outcome\":\"Request taken.\"," +
        "\"nextSteps\":[\"Move the booking\",\"Text the caller\"],\"sentiment\":\"positive\"," +
        "\"followUpAt\":null,\"failureReason\":null,\"completedAt\":\"2026-12-01T15:04:05.000Z\"}";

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
    void summary_readsTheNotes() throws Exception {
        mockServer.enqueue(TestHelpers.mockSuccess(NOTES_JSON));

        CallSummary notes = client.calls().summary(CALL_ID);

        assertTrue(notes.isReady());
        assertEquals("Reschedule a cleaning.", notes.getCallerIntent());
        assertEquals(2, notes.getNextSteps().size());
        RecordedRequest request = mockServer.takeRequest();
        assertEquals("GET", request.getMethod());
        assertTrue(request.getPath().endsWith("/calls/" + CALL_ID + "/summary"));
    }

    @Test
    void summary_requiresAnId() {
        assertThrows(ValidationException.class, () -> client.calls().summary(""));
    }

    @Test
    void summary_surfacesNotEnabled() {
        mockServer.enqueue(new MockResponse().setResponseCode(404)
                .setBody("{\"error\":\"call_summaries_not_enabled\",\"message\":\"Call summaries aren't switched on for this workspace yet.\"}"));

        SendlyException err = assertThrows(SendlyException.class, () -> client.calls().summary(CALL_ID));
        assertEquals("call_summaries_not_enabled", err.getApiErrorCode());
    }

    @Test
    void get_readsSummaryAndHandover() throws Exception {
        mockServer.enqueue(TestHelpers.mockSuccess("{\"id\":\"" + CALL_ID + "\",\"object\":\"call\",\"summary\":" + NOTES_JSON +
                ",\"handover\":{\"to\":\"+15555550142\",\"status\":\"connected\",\"reason\":\"Asked for a person\"," +
                "\"briefing\":\"Wants to reschedule\",\"failureReason\":null,\"acceptedBy\":\"keypad\"," +
                "\"startedAt\":\"2026-12-01T15:00:00.000Z\",\"connectedAt\":\"2026-12-01T15:00:20.000Z\"}}"));

        Call call = client.calls().get(CALL_ID);

        assertEquals("positive", call.getSummary().getSentiment());
        assertTrue(call.getHandover().isConnected());
        assertEquals("keypad", call.getHandover().getAcceptedBy());
    }

    @Test
    void callSummaries_getAndUpdate() throws Exception {
        mockServer.enqueue(TestHelpers.mockSuccess("{\"object\":\"voice_call_summary_settings\",\"enabled\":false}"));
        mockServer.enqueue(TestHelpers.mockSuccess("{\"object\":\"voice_call_summary_settings\",\"enabled\":true}"));

        VoiceCallSummarySettings current = client.voice().callSummaries().get();
        VoiceCallSummarySettings saved = client.voice().callSummaries().update(true);

        assertFalse(current.isEnabled());
        assertTrue(saved.isEnabled());
        mockServer.takeRequest();
        RecordedRequest patch = mockServer.takeRequest();
        assertEquals("PATCH", patch.getMethod());
        JsonObject body = JsonParser.parseString(patch.getBody().readUtf8()).getAsJsonObject();
        assertTrue(body.get("enabled").getAsBoolean());
    }

    @Test
    void agentUpdate_sendsHandover() throws Exception {
        mockServer.enqueue(TestHelpers.mockSuccess("{\"id\":\"agent_1\",\"object\":\"voice_agent\",\"name\":\"Front desk\"," +
                "\"handover\":{\"enabled\":true,\"number\":\"+15555550142\",\"whenToHandOver\":\"billing\"}}"));

        VoiceAgent agent = client.voice().agents().update("agent_1", UpdateVoiceAgentRequest.builder()
                .handover(VoiceAgentHandover.builder().enabled(true).number("+15555550142").whenToHandOver("billing").build())
                .build());

        RecordedRequest request = mockServer.takeRequest();
        JsonObject body = JsonParser.parseString(request.getBody().readUtf8()).getAsJsonObject();
        JsonObject handover = body.getAsJsonObject("handover");
        assertTrue(handover.get("enabled").getAsBoolean());
        assertEquals("+15555550142", handover.get("number").getAsString());
        assertEquals("billing", handover.get("whenToHandOver").getAsString());
        assertTrue(agent.getHandover().isEnabled());
        assertEquals("billing", agent.getHandover().getWhenToHandOver());
    }
}
