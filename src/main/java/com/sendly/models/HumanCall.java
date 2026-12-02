package com.sendly.models;

import com.google.gson.JsonObject;

/**
 * A call placed with {@code calls().clickToCall()}, as that method and
 * {@code calls().joinToken()} return it: a {@link Call} with
 * {@link #getJoin()}.
 */
public class HumanCall extends Call {
    private final CallJoin join;

    /**
     * Create a HumanCall from a JSON object.
     */
    public HumanCall(JsonObject json) {
        super(json);
        this.join = json.has("join") && json.get("join").isJsonObject()
                ? new CallJoin(json.getAsJsonObject("join")) : null;
    }

    /** What a browser needs to join the call, or {@code null} when the connect type is {@code phone}. */
    public CallJoin getJoin() {
        return join;
    }
}
