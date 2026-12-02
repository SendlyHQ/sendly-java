package com.sendly.models;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A phone call: placed over the API and handled by an AI agent, or taken on
 * one of the workspace's voice-enabled numbers.
 * <p>
 * Timestamps are ISO 8601 strings. {@link #getTranscript()} is populated only
 * by {@code calls().get(id)} and only for agent-handled calls; it is
 * {@code null} everywhere else.
 * </p>
 */
public class Call {
    private final String id;
    private final String object;
    private final String kind;
    private final String channel;
    private final String direction;
    private final String status;
    private final String handledBy;
    private final String agentId;
    private final String from;
    private final String to;
    private final String callerName;
    private final String calleeName;
    private final String startedAt;
    private final String answeredAt;
    private final String endedAt;
    private final int durationSecs;
    private final int creditsCharged;
    private final String billing;
    private final String hangupClass;
    private final String endReason;
    private final Integer sipCode;
    private final String agentKind;
    private final boolean agentFallback;
    private final CallTransfer transfer;
    private final JsonObject forwarding;
    private final String recordingStatus;
    private final Map<String, String> metadata;
    private final List<CallTranscriptLine> transcript;
    private final CallConnect connect;
    private final String scheduledAt;
    private final CallSummary summary;
    private final CallHandover handover;

    /**
     * Create a Call from a JSON object.
     */
    public Call(JsonObject json) {
        this.id = getStringOrNull(json, "id");
        this.object = getStringOrNull(json, "object");
        this.kind = getStringOrNull(json, "kind");
        this.channel = getStringOrNull(json, "channel");
        this.direction = getStringOrNull(json, "direction");
        this.status = getStringOrNull(json, "status");
        this.handledBy = getStringOrNull(json, "handledBy");
        this.agentId = getStringOrNull(json, "agentId");
        this.from = getStringOrNull(json, "from");
        this.to = getStringOrNull(json, "to");
        this.callerName = getStringOrNull(json, "callerName");
        this.calleeName = getStringOrNull(json, "calleeName");
        this.startedAt = getStringOrNull(json, "startedAt");
        this.answeredAt = getStringOrNull(json, "answeredAt");
        this.endedAt = getStringOrNull(json, "endedAt");
        this.durationSecs = getIntOrZero(json, "durationSecs");
        this.creditsCharged = getIntOrZero(json, "creditsCharged");
        this.billing = getStringOrNull(json, "billing");
        this.hangupClass = getStringOrNull(json, "hangupClass");
        this.endReason = getStringOrNull(json, "endReason");
        this.sipCode = getIntOrNull(json, "sipCode");
        this.agentKind = getStringOrNull(json, "agentKind");
        this.agentFallback = json.has("agentFallback") && !json.get("agentFallback").isJsonNull()
                && json.get("agentFallback").getAsBoolean();
        this.transfer = json.has("transfer") && json.get("transfer").isJsonObject()
                ? new CallTransfer(json.getAsJsonObject("transfer")) : null;
        this.forwarding = json.has("forwarding") && json.get("forwarding").isJsonObject()
                ? json.getAsJsonObject("forwarding") : null;
        this.recordingStatus = getStringOrNull(json, "recordingStatus");
        this.connect = json.has("connect") && json.get("connect").isJsonObject()
                ? new CallConnect(json.getAsJsonObject("connect")) : null;
        this.scheduledAt = getStringOrNull(json, "scheduledAt");

        Map<String, String> meta = new LinkedHashMap<>();
        if (json.has("metadata") && json.get("metadata").isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("metadata").entrySet()) {
                JsonElement value = entry.getValue();
                if (value != null && value.isJsonPrimitive()) {
                    meta.put(entry.getKey(), value.getAsString());
                }
            }
        }
        this.metadata = Collections.unmodifiableMap(meta);

        if (json.has("transcript") && json.get("transcript").isJsonArray()) {
            List<CallTranscriptLine> lines = new ArrayList<>();
            JsonArray array = json.getAsJsonArray("transcript");
            for (int i = 0; i < array.size(); i++) {
                if (array.get(i).isJsonObject()) {
                    lines.add(new CallTranscriptLine(array.get(i).getAsJsonObject()));
                }
            }
            this.transcript = Collections.unmodifiableList(lines);
        } else {
            this.transcript = null;
        }
        this.summary = json.has("summary") && json.get("summary").isJsonObject()
                ? new CallSummary(json.getAsJsonObject("summary")) : null;
        this.handover = json.has("handover") && json.get("handover").isJsonObject()
                ? new CallHandover(json.getAsJsonObject("handover")) : null;
    }

    private static String getStringOrNull(JsonObject json, String key) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsString() : null;
    }

    private static Integer getIntOrNull(JsonObject json, String key) {
        return json.has(key) && !json.get(key).isJsonNull() ? Integer.valueOf(json.get(key).getAsInt()) : null;
    }

    private static int getIntOrZero(JsonObject json, String key) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsInt() : 0;
    }

    /** Unique call identifier. */
    public String getId() {
        return id;
    }

    /** Always {@code "call"}. */
    public String getObject() {
        return object;
    }

    /** {@code "pstn"} for a phone call, {@code "internal"} for a browser call between teammates; see {@link CallKind}. */
    public String getKind() {
        return kind;
    }

    /**
     * {@code "phone"}, {@code "whatsapp"} or {@code "browser"}; see
     * {@link CallChannel}. An unknown value is returned as sent, and
     * {@code null} when the API sends none.
     */
    public String getChannel() {
        return channel;
    }

    /** {@code "inbound"} or {@code "outbound"}; see {@link CallDirection}. */
    public String getDirection() {
        return direction;
    }

    /** Where the call is in its life; see {@link CallStatus}. */
    public String getStatus() {
        return status;
    }

    /** {@code "agent"} when an AI agent is on the line, {@code "dashboard"} when the team answers; see {@link CallHandledBy}. */
    public String getHandledBy() {
        return handledBy;
    }

    /** The agent handling the call, or {@code null}. */
    public String getAgentId() {
        return agentId;
    }

    /** Calling number in E.164, or {@code null} on an internal call. */
    public String getFrom() {
        return from;
    }

    /** Called number in E.164, or {@code null} on an internal call. */
    public String getTo() {
        return to;
    }

    /** Display name of the calling party, or {@code null}. */
    public String getCallerName() {
        return callerName;
    }

    /** Display name of the called party, or {@code null}. */
    public String getCalleeName() {
        return calleeName;
    }

    /** When the call was created (ISO 8601). */
    public String getStartedAt() {
        return startedAt;
    }

    /** When the call was answered (ISO 8601), or {@code null} while ringing or if never answered. */
    public String getAnsweredAt() {
        return answeredAt;
    }

    /** When the call ended (ISO 8601), or {@code null} while live. */
    public String getEndedAt() {
        return endedAt;
    }

    /** Answered seconds; 0 until the call has ended. */
    public int getDurationSecs() {
        return durationSecs;
    }

    /** Credits charged so far (final once {@link #getBilling()} is {@code "settled"}). */
    public int getCreditsCharged() {
        return creditsCharged;
    }

    /** {@code "metered"} while a phone call runs, {@code "settled"} once final, {@code "unbilled"} when never charged; see {@link CallBilling}. */
    public String getBilling() {
        return billing;
    }

    /**
     * Why the call ended, or {@code null} while live. Unrecognised reasons
     * are reported as {@code "ended"}. A scheduled call that is cancelled, or
     * fails a check at its time, ends with {@code "schedule_cancelled"},
     * {@code "outside_calling_hours"}, {@code "do_not_call"},
     * {@code "insufficient_credits"}, {@code "lines_busy"},
     * {@code "daily_call_limit"}, {@code "calls_not_enabled"},
     * {@code "account_suspended"}, {@code "key_revoked"},
     * {@code "member_removed"} or {@code "permission_removed"}.
     */
    public String getHangupClass() {
        return hangupClass;
    }

    /**
     * How the call ended on the phone network, or {@code null} while live:
     * {@code "completed"}, {@code "busy"}, {@code "declined"},
     * {@code "no_answer"}, {@code "unavailable"}, {@code "invalid_number"},
     * {@code "blocked"} (refused by the called party's phone company, usually
     * as suspected spam), {@code "rejected"}, {@code "network_error"},
     * {@code "cancelled"}, {@code "not_placed"} or {@code "ended"}. A value
     * added later is returned as sent.
     */
    public String getEndReason() {
        return endReason;
    }

    /**
     * The phone network's final response code when an outgoing call was not
     * answered, such as 486, 480 or 608. {@code null} while live, once
     * answered, or when none was received.
     */
    public Integer getSipCode() {
        return sipCode;
    }

    /**
     * Which kind of agent answered: {@code "sendly"}, or one of your own
     * ({@code "custom_llm"}, {@code "sip"}, {@code "websocket"}); see
     * {@link VoiceAgentKind}. {@code null} when no agent handled the call. A
     * kind added later is returned as sent.
     */
    public String getAgentKind() {
        return agentKind;
    }

    /**
     * True when your own agent could not be reached (or dropped), so Sendly
     * said a short line and transferred the caller or took a message.
     */
    public boolean isAgentFallback() {
        return agentFallback;
    }

    /**
     * The latest transfer on the call, or {@code null} when it was never
     * transferred. A failed transfer leaves the caller on the call.
     */
    public CallTransfer getTransfer() {
        return transfer;
    }

    /**
     * What happened to a call the number forwarded to another phone, or
     * {@code null} for any other call: {@code to}, {@code outcome},
     * {@code voicemailTaken}, {@code missedCallText} and {@code sipCode}.
     */
    public JsonObject getForwarding() {
        return forwarding;
    }

    /** {@code null}, {@code "recording"}, {@code "ready"} or {@code "failed"}; see {@link CallRecordingStatus}. */
    public String getRecordingStatus() {
        return recordingStatus;
    }

    /** The key/value pairs attached when the call was created; empty when none. */
    public Map<String, String> getMetadata() {
        return metadata;
    }

    /**
     * What was said on an agent-handled call, in order. Only populated by
     * {@code calls().get(id)} for agent-handled calls; {@code null} otherwise
     * (an answered call where nothing was said returns an empty list).
     */
    public List<CallTranscriptLine> getTranscript() {
        return transcript;
    }

    /**
     * How the person joins a call placed with {@code calls().clickToCall()},
     * or {@code null} on every other call.
     */
    public CallConnect getConnect() {
        return connect;
    }

    /**
     * When Sendly rings your phone for a call placed with
     * {@code calls().schedule()} (ISO 8601), or {@code null} on every other
     * call. Present before and after the call rings.
     */
    public String getScheduledAt() {
        return scheduledAt;
    }

    /**
     * The call's AI notes (preview). Only populated by {@code calls().get(id)}
     * once call summaries are switched on; {@code null} otherwise.
     */
    public CallSummary getSummary() {
        return summary;
    }

    /**
     * The agent's warm handover to a person (preview). Only populated by
     * {@code calls().get(id)} when the agent handed the call over.
     */
    public CallHandover getHandover() {
        return handover;
    }

    @Override
    public String toString() {
        return "Call{" +
                "id='" + id + '\'' +
                ", direction='" + direction + '\'' +
                ", status='" + status + '\'' +
                ", handledBy='" + handledBy + '\'' +
                ", from='" + from + '\'' +
                ", to='" + to + '\'' +
                ", durationSecs=" + durationSecs +
                ", creditsCharged=" + creditsCharged +
                ", hangupClass='" + hangupClass + '\'' +
                ", endReason='" + endReason + '\'' +
                ", sipCode=" + sipCode +
                ", agentKind='" + agentKind + '\'' +
                '}';
    }
}
