package com.sendly.models;

import com.google.gson.JsonObject;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Request body for {@code calls().schedule()}: a call that rings your phone
 * first, at a time you choose, then dials {@code to} once you pick up.
 *
 * <pre>{@code
 * ScheduleCallRequest request = ScheduleCallRequest.builder()
 *     .to("+15555550123")
 *     .phone("+15555550142")
 *     .scheduledAt("2026-12-02T15:00:00Z")
 *     .remindBySms(true)
 *     .build();
 * }</pre>
 */
public class ScheduleCallRequest {
    private final String to;
    private final String connectNumber;
    private final String connectName;
    private final String scheduledAt;
    private final Boolean remindBySms;
    private final String from;
    private final Boolean record;
    private final Integer maxDurationSecs;
    private final CallConsent consent;
    private final Map<String, String> metadata;

    private ScheduleCallRequest(Builder builder) {
        this.to = builder.to;
        this.connectNumber = builder.connectNumber;
        this.connectName = builder.connectName;
        this.scheduledAt = builder.scheduledAt;
        this.remindBySms = builder.remindBySms;
        this.from = builder.from;
        this.record = builder.record;
        this.maxDurationSecs = builder.maxDurationSecs;
        this.consent = builder.consent;
        this.metadata = builder.metadata.isEmpty() ? null : new LinkedHashMap<>(builder.metadata);
    }

    public String getTo() { return to; }
    public String getConnectNumber() { return connectNumber; }
    public String getConnectName() { return connectName; }
    public String getScheduledAt() { return scheduledAt; }
    public Boolean getRemindBySms() { return remindBySms; }
    public String getFrom() { return from; }
    public Boolean getRecord() { return record; }
    public Integer getMaxDurationSecs() { return maxDurationSecs; }
    public CallConsent getConsent() { return consent; }
    public Map<String, String> getMetadata() { return metadata; }

    /** Serialize to the JSON body the API expects (camelCase keys). */
    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        if (to != null) o.addProperty("to", to);
        JsonObject connect = new JsonObject();
        connect.addProperty("type", CallConnect.PHONE);
        if (connectNumber != null) connect.addProperty("number", connectNumber);
        if (connectName != null) connect.addProperty("name", connectName);
        o.add("connect", connect);
        if (scheduledAt != null) o.addProperty("scheduledAt", scheduledAt);
        if (remindBySms != null) o.addProperty("remindBySms", remindBySms);
        if (from != null) o.addProperty("from", from);
        if (record != null) o.addProperty("record", record);
        if (maxDurationSecs != null) o.addProperty("maxDurationSecs", maxDurationSecs);
        if (consent != null) o.add("consent", consent.toJson());
        if (metadata != null) {
            JsonObject meta = new JsonObject();
            metadata.forEach(meta::addProperty);
            o.add("metadata", meta);
        }
        return o;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String to;
        private String connectNumber;
        private String connectName;
        private String scheduledAt;
        private Boolean remindBySms;
        private String from;
        private Boolean record;
        private Integer maxDurationSecs;
        private CallConsent consent;
        private final Map<String, String> metadata = new LinkedHashMap<>();

        /** Number to call, in E.164 format. US and Canada only. */
        public Builder to(String to) {
            this.to = to;
            return this;
        }

        /**
         * Your own phone, rung first at {@link #scheduledAt(String)}. A US or
         * Canadian number in E.164 that is not {@code to}, the {@code from}
         * number or another Sendly number, and not on the do-not-call list.
         */
        public Builder phone(String number) {
            return phone(number, null);
        }

        /** Like {@link #phone(String)}, shown to the other side as {@code name} (1 to 100 characters). */
        public Builder phone(String number, String name) {
            this.connectNumber = number;
            this.connectName = name;
            return this;
        }

        /**
         * When to ring your phone (ISO 8601 with a time zone), from 2 minutes
         * to 30 days ahead. Both numbers must be inside calling hours then.
         */
        public Builder scheduledAt(String scheduledAt) {
            this.scheduledAt = scheduledAt;
            return this;
        }

        /**
         * Text your phone a reminder from the {@code from} number when it
         * doesn't pick up at the scheduled time. Sent only when that number
         * can text yours, and charged like any SMS. Defaults to {@code false}.
         */
        public Builder remindBySms(boolean remindBySms) {
            this.remindBySms = remindBySms;
            return this;
        }

        /** A local voice-enabled number in your workspace to call from. Optional when there is exactly one. */
        public Builder from(String from) {
            this.from = from;
            return this;
        }

        /**
         * Record the call, or not. Defaults to the workspace setting. Nothing
         * announces the recording, so tell the other person.
         */
        public Builder record(boolean record) {
            this.record = record;
            return this;
        }

        /** Longest the call may run once answered, 60 to 3600 seconds. */
        public Builder maxDurationSecs(int maxDurationSecs) {
            this.maxDurationSecs = maxDurationSecs;
            return this;
        }

        /** Optional consent attestation, stored with the call. */
        public Builder consent(CallConsent consent) {
            this.consent = consent;
            return this;
        }

        /** Attach one key/value pair, with the same limits as {@code CreateCallRequest}. */
        public Builder metadata(String key, String value) {
            this.metadata.put(key, value);
            return this;
        }

        /** Replace the metadata map wholesale. */
        public Builder metadata(Map<String, String> metadata) {
            this.metadata.clear();
            if (metadata != null) {
                this.metadata.putAll(metadata);
            }
            return this;
        }

        public ScheduleCallRequest build() {
            return new ScheduleCallRequest(this);
        }
    }
}
