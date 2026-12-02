package com.sendly.models;

import com.google.gson.JsonObject;

/**
 * An agent's warm handover to a person (preview). The agent puts the caller
 * on hold, rings {@link #getNumber()}, briefs the person and connects them
 * once they press 1 or say yes; otherwise it offers a call back or a text.
 * Only {@code sendly} agents on phone calls hand over. Sending a handover
 * before the preview is on is refused with 403 {@code handover_not_enabled}.
 *
 * <pre>{@code
 * VoiceAgentHandover handover = VoiceAgentHandover.builder()
 *     .enabled(true)
 *     .number("+15125550142")
 *     .whenToHandOver("The caller wants to cancel")
 *     .build();
 * }</pre>
 */
public class VoiceAgentHandover {
    private final Boolean enabled;
    private final String number;
    private final String whenToHandOver;

    /**
     * Create a VoiceAgentHandover from a JSON object.
     */
    public VoiceAgentHandover(JsonObject json) {
        this.enabled = json.has("enabled") && !json.get("enabled").isJsonNull() && json.get("enabled").getAsBoolean();
        this.number = json.has("number") && !json.get("number").isJsonNull() ? json.get("number").getAsString() : null;
        this.whenToHandOver = json.has("whenToHandOver") && !json.get("whenToHandOver").isJsonNull()
                ? json.get("whenToHandOver").getAsString() : "";
    }

    private VoiceAgentHandover(Builder builder) {
        this.enabled = builder.enabled;
        this.number = builder.number;
        this.whenToHandOver = builder.whenToHandOver;
    }

    /** Whether the agent hands callers to a person. */
    public boolean isEnabled() {
        return Boolean.TRUE.equals(enabled);
    }

    /** The person's number, in E.164, or {@code null}. */
    public String getNumber() {
        return number;
    }

    /** When to hand over, besides the caller asking for a person. */
    public String getWhenToHandOver() {
        return whenToHandOver;
    }

    /** Serialize to the JSON body the API expects. Unset fields are omitted. */
    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        if (enabled != null) o.addProperty("enabled", enabled);
        if (number != null) o.addProperty("number", number);
        if (whenToHandOver != null) o.addProperty("whenToHandOver", whenToHandOver);
        return o;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Boolean enabled;
        private String number;
        private String whenToHandOver;

        /** Switch the handover on or off. */
        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        /** A US or Canadian number in E.164; required while enabled. */
        public Builder number(String number) {
            this.number = number;
            return this;
        }

        /** Up to 1,000 characters on when to hand over. */
        public Builder whenToHandOver(String whenToHandOver) {
            this.whenToHandOver = whenToHandOver;
            return this;
        }

        public VoiceAgentHandover build() {
            return new VoiceAgentHandover(this);
        }
    }

    @Override
    public String toString() {
        return "VoiceAgentHandover{" +
                "enabled=" + enabled +
                ", number='" + number + '\'' +
                '}';
    }
}
