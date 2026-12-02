package com.sendly.models;

import com.google.gson.JsonObject;

/**
 * What a browser needs to join a call placed with connect type
 * {@code browser}: a signed token for that call only, the URL the Sendly
 * calling client connects to, and when the token stops working.
 */
public class CallJoin {
    private final String token;
    private final String url;
    private final String expiresAt;

    /**
     * Create a CallJoin from a JSON object.
     */
    public CallJoin(JsonObject json) {
        this.token = getStringOrNull(json, "token");
        this.url = getStringOrNull(json, "url");
        this.expiresAt = getStringOrNull(json, "expiresAt");
    }

    private static String getStringOrNull(JsonObject json, String key) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsString() : null;
    }

    /** A signed token that lets one browser join this call only. */
    public String getToken() {
        return token;
    }

    /** Where the Sendly calling client connects. */
    public String getUrl() {
        return url;
    }

    /** When the token stops working (ISO 8601), ten minutes after it was issued. */
    public String getExpiresAt() {
        return expiresAt;
    }

    @Override
    public String toString() {
        return "CallJoin{url='" + url + "', expiresAt='" + expiresAt + "'}";
    }
}
