package com.sendly.models;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Where a number forwards its calls, and what happens when nobody answers.
 * Returned by {@code client.voice().numbers().getForwarding(...)} and
 * {@code setForwarding(...)}.
 */
public class VoiceForwarding {
    private final String object;
    private final String numberId;
    private final String phoneNumber;
    private final boolean active;
    private final String forwardTo;
    private final int ringTimeoutSecs;
    private final String callerId;
    private final boolean voicemailEnabled;
    private final String voicemailGreeting;
    private final boolean missedCallTextEnabled;
    private final String missedCallTextBody;
    private final String createdAt;
    private final String updatedAt;

    /**
     * Create a VoiceForwarding from a JSON object.
     */
    public VoiceForwarding(JsonObject json) {
        this.object = stringOr(json, "object", "voice_forwarding");
        this.numberId = stringOr(json, "numberId", null);
        this.phoneNumber = stringOr(json, "phoneNumber", null);
        this.active = json.has("active") && !json.get("active").isJsonNull() && json.get("active").getAsBoolean();
        this.forwardTo = stringOr(json, "forwardTo", null);
        this.ringTimeoutSecs = json.has("ringTimeoutSecs") && !json.get("ringTimeoutSecs").isJsonNull()
                ? json.get("ringTimeoutSecs").getAsInt() : 0;
        this.callerId = stringOr(json, "callerId", null);
        JsonObject voicemail = objectOrEmpty(json, "voicemail");
        this.voicemailEnabled = boolOf(voicemail, "enabled");
        this.voicemailGreeting = stringOr(voicemail, "greeting", null);
        JsonObject text = objectOrEmpty(json, "missedCallText");
        this.missedCallTextEnabled = boolOf(text, "enabled");
        this.missedCallTextBody = stringOr(text, "body", null);
        this.createdAt = stringOr(json, "createdAt", null);
        this.updatedAt = stringOr(json, "updatedAt", null);
    }

    private static String stringOr(JsonObject json, String key, String fallback) {
        JsonElement value = json.get(key);
        return value != null && !value.isJsonNull() ? value.getAsString() : fallback;
    }

    private static JsonObject objectOrEmpty(JsonObject json, String key) {
        JsonElement value = json.get(key);
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : new JsonObject();
    }

    private static boolean boolOf(JsonObject json, String key) {
        JsonElement value = json.get(key);
        return value != null && !value.isJsonNull() && value.getAsBoolean();
    }

    /** Always {@code "voice_forwarding"}. */
    public String getObject() { return object; }

    /** The forwarding number's id. */
    public String getNumberId() { return numberId; }

    /** The forwarding number, in E.164. */
    public String getPhoneNumber() { return phoneNumber; }

    /** True while calls are forwarded: the number's voice mode is {@code forward}. */
    public boolean isActive() { return active; }

    /** The phone that rings, in E.164. */
    public String getForwardTo() { return forwardTo; }

    /** Seconds it rings before the call counts as missed. */
    public int getRingTimeoutSecs() { return ringTimeoutSecs; }

    /**
     * {@code "caller"} shows the caller's number where the carrier network
     * allows it; {@code "number"} always shows the forwarding number.
     */
    public String getCallerId() { return callerId; }

    /** Whether a missed caller can leave a voicemail. */
    public boolean isVoicemailEnabled() { return voicemailEnabled; }

    /** The voicemail greeting, or {@code null} for the default. */
    public String getVoicemailGreeting() { return voicemailGreeting; }

    /** Whether a missed caller gets a text from the number. */
    public boolean isMissedCallTextEnabled() { return missedCallTextEnabled; }

    /** The missed-call text, or {@code null} for the default. */
    public String getMissedCallTextBody() { return missedCallTextBody; }

    /** ISO 8601. */
    public String getCreatedAt() { return createdAt; }

    /** ISO 8601. */
    public String getUpdatedAt() { return updatedAt; }

    @Override
    public String toString() {
        return "VoiceForwarding{" +
                "numberId='" + numberId + '\'' +
                ", active=" + active +
                ", forwardTo='" + forwardTo + '\'' +
                ", ringTimeoutSecs=" + ringTimeoutSecs +
                ", callerId='" + callerId + '\'' +
                ", voicemailEnabled=" + voicemailEnabled +
                ", missedCallTextEnabled=" + missedCallTextEnabled +
                '}';
    }
}
