package com.sendly.models;

import com.google.gson.JsonObject;

/**
 * Request for {@code client.voice().numbers().setForwarding(...)}. Only
 * {@code forwardTo} is required; anything left unset takes its default:
 * 25 seconds of ringing, the caller's number as caller ID, voicemail on and
 * the missed-call text off. Settings are replaced as a whole, so a greeting
 * or text left unset goes back to the default.
 */
public class SetVoiceForwardingRequest {
    private final String forwardTo;
    private final Integer ringTimeoutSecs;
    private final String callerId;
    private final Boolean voicemailEnabled;
    private final String voicemailGreeting;
    private final Boolean missedCallTextEnabled;
    private final String missedCallTextBody;

    private SetVoiceForwardingRequest(Builder b) {
        this.forwardTo = b.forwardTo;
        this.ringTimeoutSecs = b.ringTimeoutSecs;
        this.callerId = b.callerId;
        this.voicemailEnabled = b.voicemailEnabled;
        this.voicemailGreeting = b.voicemailGreeting;
        this.missedCallTextEnabled = b.missedCallTextEnabled;
        this.missedCallTextBody = b.missedCallTextBody;
    }

    public String getForwardTo() { return forwardTo; }

    /** The wire body, with only the fields that were set. */
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("forwardTo", forwardTo);
        if (ringTimeoutSecs != null) json.addProperty("ringTimeoutSecs", ringTimeoutSecs);
        if (callerId != null) json.addProperty("callerId", callerId);
        JsonObject voicemail = new JsonObject();
        if (voicemailEnabled != null) voicemail.addProperty("enabled", voicemailEnabled);
        if (voicemailGreeting != null) voicemail.addProperty("greeting", voicemailGreeting);
        if (voicemail.size() > 0) json.add("voicemail", voicemail);
        JsonObject text = new JsonObject();
        if (missedCallTextEnabled != null) text.addProperty("enabled", missedCallTextEnabled);
        if (missedCallTextBody != null) text.addProperty("body", missedCallTextBody);
        if (text.size() > 0) json.add("missedCallText", text);
        return json;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String forwardTo;
        private Integer ringTimeoutSecs;
        private String callerId;
        private Boolean voicemailEnabled;
        private String voicemailGreeting;
        private Boolean missedCallTextEnabled;
        private String missedCallTextBody;

        /** The US or Canadian phone to ring, in E.164. Required. */
        public Builder forwardTo(String forwardTo) {
            this.forwardTo = forwardTo;
            return this;
        }

        /**
         * Seconds to ring, 10 to 60. Keep it shorter than the time the phone
         * takes to send calls to its own voicemail.
         */
        public Builder ringTimeoutSecs(int ringTimeoutSecs) {
            this.ringTimeoutSecs = ringTimeoutSecs;
            return this;
        }

        /** {@code "caller"} (default) or {@code "number"}. */
        public Builder callerId(String callerId) {
            this.callerId = callerId;
            return this;
        }

        /** Whether a missed caller can leave a voicemail. */
        public Builder voicemailEnabled(boolean enabled) {
            this.voicemailEnabled = enabled;
            return this;
        }

        /** The voicemail greeting; unset uses the default. */
        public Builder voicemailGreeting(String greeting) {
            this.voicemailGreeting = greeting;
            return this;
        }

        /**
         * Whether a missed caller gets a text from the number. It is sent
         * only when the number may send SMS and the caller has not opted out,
         * and costs normal SMS credits.
         */
        public Builder missedCallTextEnabled(boolean enabled) {
            this.missedCallTextEnabled = enabled;
            return this;
        }

        /** The text, up to 320 characters; unset sends the default. */
        public Builder missedCallTextBody(String body) {
            this.missedCallTextBody = body;
            return this;
        }

        public SetVoiceForwardingRequest build() {
            return new SetVoiceForwardingRequest(this);
        }
    }
}
