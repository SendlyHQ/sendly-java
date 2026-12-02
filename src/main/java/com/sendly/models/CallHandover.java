package com.sendly.models;

import com.google.gson.JsonObject;

/**
 * An AI agent's warm handover to a person (preview). The status is
 * {@code dialing}, {@code connected} or {@code failed}.
 */
public class CallHandover {
    private final String to;
    private final String status;
    private final String reason;
    private final String briefing;
    private final String failureReason;
    private final String acceptedBy;
    private final String startedAt;
    private final String connectedAt;

    /**
     * Create a CallHandover from a JSON object.
     */
    public CallHandover(JsonObject json) {
        this.to = getStringOrNull(json, "to");
        this.status = getStringOrNull(json, "status");
        this.reason = getStringOrNull(json, "reason");
        this.briefing = getStringOrNull(json, "briefing");
        this.failureReason = getStringOrNull(json, "failureReason");
        this.acceptedBy = getStringOrNull(json, "acceptedBy");
        this.startedAt = getStringOrNull(json, "startedAt");
        this.connectedAt = getStringOrNull(json, "connectedAt");
    }

    private static String getStringOrNull(JsonObject json, String key) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsString() : null;
    }

    /** The person's number, in E.164. */
    public String getTo() {
        return to;
    }

    /** {@code dialing}, {@code connected} or {@code failed}. */
    public String getStatus() {
        return status;
    }

    /** Why the agent handed over. */
    public String getReason() {
        return reason;
    }

    /** What the agent told the person before connecting them. */
    public String getBriefing() {
        return briefing;
    }

    /** {@code declined}, {@code no_answer}, {@code voicemail}, {@code failed} or {@code caller_left}; {@code null} unless failed. */
    public String getFailureReason() {
        return failureReason;
    }

    /** {@code keypad} or {@code voice}; {@code null} until the person accepts. */
    public String getAcceptedBy() {
        return acceptedBy;
    }

    /** When the handover started (ISO 8601). */
    public String getStartedAt() {
        return startedAt;
    }

    /** When the caller was connected (ISO 8601), or {@code null}. */
    public String getConnectedAt() {
        return connectedAt;
    }

    /** True once the caller is talking to the person. */
    public boolean isConnected() {
        return "connected".equals(status);
    }

    @Override
    public String toString() {
        return "CallHandover{" +
                "to='" + to + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
