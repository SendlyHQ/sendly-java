package com.sendly.models;

import com.google.gson.JsonObject;

/**
 * Whether Sendly writes AI notes after each answered call (preview).
 */
public class VoiceCallSummarySettings {
    private final boolean enabled;

    /**
     * Create the settings from a JSON object.
     */
    public VoiceCallSummarySettings(JsonObject json) {
        this.enabled = json.has("enabled") && !json.get("enabled").isJsonNull() && json.get("enabled").getAsBoolean();
    }

    /** Whether notes are written. Off by default. */
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public String toString() {
        return "VoiceCallSummarySettings{enabled=" + enabled + '}';
    }
}
