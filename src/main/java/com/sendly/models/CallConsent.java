package com.sendly.models;

import com.google.gson.JsonObject;

/**
 * Your attestation that the person agreed to be called by an AI agent. It is
 * stored with the call; the API cannot check it.
 *
 * <pre>{@code
 * CallConsent consent = CallConsent.of(CallConsent.PRIOR_EXPRESS_WRITTEN, "2026-11-02T15:04:05Z")
 *     .withSource("Booking form");
 * }</pre>
 */
public final class CallConsent {
    /** Written consent, which telemarketing calls with an artificial voice need. */
    public static final String PRIOR_EXPRESS_WRITTEN = "prior_express_written";
    /** Consent that was not written, enough for calls that are not telemarketing. */
    public static final String PRIOR_EXPRESS = "prior_express";

    private final String type;
    private final String capturedAt;
    private final String source;

    private CallConsent(String type, String capturedAt, String source) {
        this.type = type;
        this.capturedAt = capturedAt;
        this.source = source;
    }

    /**
     * @param type {@link #PRIOR_EXPRESS_WRITTEN} or {@link #PRIOR_EXPRESS}
     * @param capturedAt When the consent was given, as an ISO 8601 timestamp. Not in the future.
     */
    public static CallConsent of(String type, String capturedAt) {
        return new CallConsent(type, capturedAt, null);
    }

    /** Where or how the consent was captured, such as a form URL or a CRM record id (up to 500 characters). */
    public CallConsent withSource(String source) {
        return new CallConsent(type, capturedAt, source);
    }

    public String getType() { return type; }
    public String getCapturedAt() { return capturedAt; }
    public String getSource() { return source; }

    /** Serialize to the JSON object the API expects (camelCase keys). */
    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        if (type != null) o.addProperty("type", type);
        if (capturedAt != null) o.addProperty("capturedAt", capturedAt);
        if (source != null) o.addProperty("source", source);
        return o;
    }
}
