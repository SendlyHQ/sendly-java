package com.sendly.models;

import com.google.gson.JsonObject;

/**
 * How the person on a call placed with {@code calls().clickToCall()} joins
 * it, from {@code Call.getConnect()}, which is {@code null} on every other
 * call.
 */
public class CallConnect {
    /** Join from a browser with the call's join token. */
    public static final String BROWSER = "browser";
    /** Sendly rings a phone first, then dials the call's number once it picks up. */
    public static final String PHONE = "phone";

    private final String type;
    private final String number;
    private final String answeredAt;

    /**
     * Create a CallConnect from a JSON object.
     */
    public CallConnect(JsonObject json) {
        this.type = getStringOrNull(json, "type");
        this.number = getStringOrNull(json, "number");
        this.answeredAt = getStringOrNull(json, "answeredAt");
    }

    private static String getStringOrNull(JsonObject json, String key) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsString() : null;
    }

    /** {@link #BROWSER} or {@link #PHONE}. */
    public String getType() {
        return type;
    }

    /** The phone Sendly rang first, in E.164, or {@code null} for a browser call. */
    public String getNumber() {
        return number;
    }

    /** When that phone picked up (ISO 8601); {@code null} until then, and always for a browser call. */
    public String getAnsweredAt() {
        return answeredAt;
    }

    @Override
    public String toString() {
        return "CallConnect{" +
                "type='" + type + '\'' +
                ", number='" + number + '\'' +
                ", answeredAt='" + answeredAt + '\'' +
                '}';
    }
}
