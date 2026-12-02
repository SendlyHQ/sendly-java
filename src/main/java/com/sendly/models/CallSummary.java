package com.sendly.models;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * AI-written notes on an answered call (preview), from
 * {@code calls().summary(id)} or {@link Call#getSummary()}. The status is
 * {@code none}, {@code pending}, {@code ready}, {@code failed} or
 * {@code skipped}; the text fields are set only when it is {@code ready}.
 */
public class CallSummary {
    private final String callId;
    private final String status;
    private final String summary;
    private final String callerIntent;
    private final String outcome;
    private final List<String> nextSteps;
    private final String sentiment;
    private final String followUpAt;
    private final String failureReason;
    private final String completedAt;

    /**
     * Create a CallSummary from a JSON object.
     */
    public CallSummary(JsonObject json) {
        this.callId = getStringOrNull(json, "callId");
        this.status = getStringOrNull(json, "status");
        this.summary = getStringOrNull(json, "summary");
        this.callerIntent = getStringOrNull(json, "callerIntent");
        this.outcome = getStringOrNull(json, "outcome");
        List<String> steps = new ArrayList<>();
        if (json.has("nextSteps") && json.get("nextSteps").isJsonArray()) {
            JsonArray array = json.getAsJsonArray("nextSteps");
            for (int i = 0; i < array.size(); i++) {
                if (!array.get(i).isJsonNull()) {
                    steps.add(array.get(i).getAsString());
                }
            }
        }
        this.nextSteps = Collections.unmodifiableList(steps);
        this.sentiment = getStringOrNull(json, "sentiment");
        this.followUpAt = getStringOrNull(json, "followUpAt");
        this.failureReason = getStringOrNull(json, "failureReason");
        this.completedAt = getStringOrNull(json, "completedAt");
    }

    private static String getStringOrNull(JsonObject json, String key) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsString() : null;
    }

    /** The call the notes belong to. */
    public String getCallId() {
        return callId;
    }

    /** {@code none}, {@code pending}, {@code ready}, {@code failed} or {@code skipped}. */
    public String getStatus() {
        return status;
    }

    /** What happened on the call, or {@code null} unless ready. */
    public String getSummary() {
        return summary;
    }

    /** What the other party wanted, or {@code null} unless ready. */
    public String getCallerIntent() {
        return callerIntent;
    }

    /** How the call ended for them, or {@code null} unless ready. */
    public String getOutcome() {
        return outcome;
    }

    /** Up to 5 follow-up actions, in order; empty unless ready. */
    public List<String> getNextSteps() {
        return nextSteps;
    }

    /** {@code positive}, {@code neutral}, {@code negative} or {@code mixed}, or {@code null}. */
    public String getSentiment() {
        return sentiment;
    }

    /** When they asked to be contacted again (ISO 8601), or {@code null}. */
    public String getFollowUpAt() {
        return followUpAt;
    }

    /** Why there are no notes when failed or skipped, or {@code null}. */
    public String getFailureReason() {
        return failureReason;
    }

    /** When the notes were written or given up on (ISO 8601), or {@code null}. */
    public String getCompletedAt() {
        return completedAt;
    }

    /** True when the notes are written. */
    public boolean isReady() {
        return "ready".equals(status);
    }

    @Override
    public String toString() {
        return "CallSummary{" +
                "callId='" + callId + '\'' +
                ", status='" + status + '\'' +
                ", sentiment='" + sentiment + '\'' +
                '}';
    }
}
