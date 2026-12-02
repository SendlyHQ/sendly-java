package com.sendly.resources;

import com.google.gson.JsonObject;
import com.sendly.Sendly;
import com.sendly.exceptions.SendlyException;
import com.sendly.exceptions.ValidationException;
import com.sendly.models.Call;
import com.sendly.models.CallListResponse;
import com.sendly.models.CallRecording;
import com.sendly.models.CallSummary;
import com.sendly.models.CallConsent;
import com.sendly.models.CallConnect;
import com.sendly.models.ClickToCallRequest;
import com.sendly.models.HumanCall;
import com.sendly.models.ScheduleCallRequest;
import com.sendly.models.CreateCallRequest;
import com.sendly.models.IdempotentRequestOptions;
import com.sendly.models.ListCallsOptions;

/**
 * Calls resource: phone calls handled by your AI agents.
 * <p>
 * Place an outbound call that one of your agents talks on, list and inspect
 * calls (with the transcript of an agent-handled call), transfer the caller on
 * an incoming call to another number, end a call, and fetch a recording. Which numbers can call is configured with {@code voice()} or in
 * the dashboard: switch voice on for a number, pick how it answers, and
 * register its emergency address. {@code voice().numbers().list()} reports
 * each number's voice settings so you can find a {@code from} number.
 * </p>
 * <p>
 * Calls are prepaid from the workspace balance per started minute: an
 * agent-handled outbound call costs 10 credits a minute (2 for the call, 8 for
 * the agent). An unanswered call costs nothing.
 * </p>
 * <p>
 * Reads need the {@code calls:read} scope, writes {@code calls:write} and a
 * live API key. Until voice is enabled for your workspace every method answers
 * 404 {@code voice_not_enabled}, a {@code NotFoundException}.
 * </p>
 *
 * <pre>{@code
 * Call call = client.calls().create(CreateCallRequest.builder()
 *     .to("+15555550123")
 *     .agentId("3c4d5e6f-7081-4293-a4b5-c6d7e8f90a1b")
 *     .context("You are calling Jordan to confirm the 3pm appointment on Tuesday.")
 *     .metadata("crmId", "lead_8812")
 *     .build());
 *
 * Call finished = client.calls().get(call.getId());
 * System.out.println(finished.getStatus() + " " + finished.getHangupClass());
 * for (CallTranscriptLine line : finished.getTranscript()) {
 *     System.out.println(line.getSpeaker() + ": " + line.getText());
 * }
 * }</pre>
 *
 * @see <a href="https://sendly.live/docs/voice">Voice docs</a>
 */
public class CallsResource {
    private final Sendly client;

    public CallsResource(Sendly client) {
        this.client = client;
    }

    /**
     * Place a phone call that one of your AI agents handles. The call is
     * returned while it rings ({@code status} "ringing"); poll {@link #get(String)}
     * or subscribe to the {@code call.started} and {@code call.completed}
     * webhooks to follow it.
     * <p>
     * An idempotency key is generated automatically and reused across the
     * SDK's own retries; see {@link #create(CreateCallRequest, IdempotentRequestOptions)}
     * to supply your own.
     * </p>
     *
     * @param request Who to call, which agent talks, and optionally which
     *                number to call from, context for the agent and metadata
     * @return The new call, ringing
     * @throws SendlyException if the request fails; 402
     *         {@code insufficient_credits} when the balance does not cover a
     *         minute, 428 {@code e911_required} until the number has an
     *         emergency address, 409 {@code lines_busy} when every line is in
     *         use, 409 {@code agent_kind_unsupported} when the agent's kind
     *         is {@code sip} or {@code websocket} (those answer incoming
     *         calls only); see {@code CallErrorCode} for the full list
     */
    public Call create(CreateCallRequest request) throws SendlyException {
        return create(request, null);
    }

    /**
     * Place a phone call with per-call options.
     *
     * @param request Who to call and which agent talks
     * @param options Per-call options (optional idempotency key)
     * @return The new call, ringing
     * @throws SendlyException if the request fails
     */
    public Call create(CreateCallRequest request, IdempotentRequestOptions options) throws SendlyException {
        if (request == null) {
            throw new ValidationException("Request is required");
        }
        if (request.getTo() == null || request.getTo().trim().isEmpty()) {
            throw new ValidationException("A destination 'to' is required");
        }
        if (request.getAgentId() == null || request.getAgentId().trim().isEmpty()) {
            throw new ValidationException("An 'agentId' is required: calls placed over the API are answered by an AI agent");
        }
        CallConsent consent = request.getConsent();
        if (consent == null || consent.getType() == null || consent.getType().trim().isEmpty()
                || consent.getCapturedAt() == null || consent.getCapturedAt().trim().isEmpty()) {
            throw new ValidationException("A 'consent' with type and capturedAt is required: an AI agent handles every call placed over the API");
        }

        JsonObject response = client.post("/calls", request.toJson(), idempotencyKeyOf(options));
        return new Call(response);
    }

    /**
     * Place a call that a person takes instead of an AI agent. The call is
     * returned while it rings. With {@code browser()} it carries a join
     * token for the Sendly calling client in your own web app; with
     * {@code phone(number)} Sendly rings that phone first and dials the
     * call's number once it picks up. The same calling hours (8am to 9pm in
     * the recipient's local time), do-not-call list, lines and daily minutes
     * apply as for any call, and it is charged at the phone call rate.
     * Ringing your phone first uses two lines, so that call costs twice the
     * rate from the moment the lead answers, and counts as two lines and
     * twice its minutes toward the daily limit.
     * Requires a live key, the {@code calls:write} scope and click-to-call
     * switched on for the workspace.
     *
     * @param request Who to call and how you join
     * @return The new call, ringing, with {@code getJoin()} for a browser call
     * @throws SendlyException if the request fails; 404
     *         {@code human_calls_not_enabled} until click-to-call is switched
     *         on, 409 {@code do_not_call} or {@code lines_busy}, 422
     *         {@code outside_calling_hours}, 428 {@code e911_required}
     */
    public HumanCall clickToCall(ClickToCallRequest request) throws SendlyException {
        return clickToCall(request, null);
    }

    /**
     * Place a click-to-call call with per-call options.
     *
     * @param request Who to call and how you join
     * @param options Per-call options (optional idempotency key)
     * @return The new call, ringing
     * @throws SendlyException if the request fails
     */
    public HumanCall clickToCall(ClickToCallRequest request, IdempotentRequestOptions options) throws SendlyException {
        if (request == null) {
            throw new ValidationException("Request is required");
        }
        if (request.getTo() == null || request.getTo().trim().isEmpty()) {
            throw new ValidationException("A destination 'to' is required");
        }
        String type = request.getConnectType();
        if (!CallConnect.BROWSER.equals(type) && !CallConnect.PHONE.equals(type)) {
            throw new ValidationException("Choose how you join: browser() or phone(number)");
        }
        if (CallConnect.PHONE.equals(type)
                && (request.getConnectNumber() == null || request.getConnectNumber().trim().isEmpty())) {
            throw new ValidationException("A connect number is required for a phone connect");
        }

        JsonObject response = client.post("/calls", request.toJson(), idempotencyKeyOf(options));
        return new HumanCall(response);
    }

    /**
     * Schedule a call that rings your phone first, then dials {@code to} once
     * you pick up, at {@code scheduledAt} (2 minutes to 30 days ahead). The
     * call is returned with status {@code scheduled} and nothing is dialled
     * until then. At that time every check runs again (calling hours,
     * do-not-call list, credits, lines and daily minutes); one that fails
     * ends the call {@code failed} or {@code cancelled} with a
     * {@code hangupClass} naming it, and it is not retried. Like any call
     * that rings your phone first, it uses two lines and costs twice the
     * phone call rate from the moment {@code to} answers. Requires a live
     * key, the {@code calls:write} scope and click-to-call switched on for
     * the workspace.
     *
     * @param request Who to call, your phone, and when
     * @return The scheduled call, with {@code getScheduledAt()}
     * @throws SendlyException if the request fails; 400
     *         {@code invalid_request} when {@code scheduledAt} is not 2
     *         minutes to 30 days ahead, 404 {@code human_calls_not_enabled}
     *         until click-to-call is switched on, 422
     *         {@code outside_calling_hours} when either number is outside
     *         calling hours at {@code scheduledAt}
     */
    public HumanCall schedule(ScheduleCallRequest request) throws SendlyException {
        return schedule(request, null);
    }

    /**
     * Schedule a call with per-call options.
     *
     * @param request Who to call, your phone, and when
     * @param options Per-call options (optional idempotency key)
     * @return The scheduled call
     * @throws SendlyException if the request fails
     */
    public HumanCall schedule(ScheduleCallRequest request, IdempotentRequestOptions options) throws SendlyException {
        if (request == null) {
            throw new ValidationException("Request is required");
        }
        if (request.getTo() == null || request.getTo().trim().isEmpty()) {
            throw new ValidationException("A destination 'to' is required");
        }
        if (request.getConnectNumber() == null || request.getConnectNumber().trim().isEmpty()) {
            throw new ValidationException("Your phone is required for a scheduled call: phone(number)");
        }
        if (request.getScheduledAt() == null || request.getScheduledAt().trim().isEmpty()) {
            throw new ValidationException("'scheduledAt' is required");
        }

        JsonObject response = client.post("/calls", request.toJson(), idempotencyKeyOf(options));
        return new HumanCall(response);
    }

    /**
     * Cancel a scheduled call before it rings. It becomes {@code cancelled}
     * with {@code hangupClass} "schedule_cancelled"; cancelling it again
     * returns it as it is. Requires a live key and the {@code calls:write}
     * scope.
     *
     * @param id The call's id
     * @return The cancelled call
     * @throws SendlyException if the request fails; 404
     *         {@code call_not_found}, 409 {@code call_not_scheduled} when the
     *         call has already rung or ended
     */
    public Call cancel(String id) throws SendlyException {
        return cancel(id, null);
    }

    /**
     * Cancel a scheduled call with per-call options.
     *
     * @param id      The call's id
     * @param options Per-call options (optional idempotency key)
     * @return The cancelled call
     * @throws SendlyException if the request fails
     */
    public Call cancel(String id, IdempotentRequestOptions options) throws SendlyException {
        requireId(id);
        JsonObject response = client.post("/calls/" + PathParams.encode(id) + "/cancel", new JsonObject(), idempotencyKeyOf(options));
        return new Call(response);
    }

    /**
     * Move a scheduled call to a new time, while it is still
     * {@code scheduled}. Requires a live key and the {@code calls:write}
     * scope.
     *
     * @param id          The call's id
     * @param scheduledAt The new time (ISO 8601 with a time zone), 2 minutes
     *                    to 30 days ahead
     * @return The call, still scheduled, with the new {@code scheduledAt}
     * @throws SendlyException if the request fails; 400
     *         {@code invalid_request}, 404 {@code call_not_found}, 409
     *         {@code call_not_scheduled} when the call has already rung or
     *         ended, 422 {@code outside_calling_hours} when either number is
     *         outside calling hours at the new time
     */
    public Call reschedule(String id, String scheduledAt) throws SendlyException {
        return reschedule(id, scheduledAt, null);
    }

    /**
     * Move a scheduled call to a new time, with per-call options.
     *
     * @param id          The call's id
     * @param scheduledAt The new time (ISO 8601 with a time zone)
     * @param options     Per-call options (optional idempotency key)
     * @return The call, still scheduled, with the new {@code scheduledAt}
     * @throws SendlyException if the request fails
     */
    public Call reschedule(String id, String scheduledAt, IdempotentRequestOptions options) throws SendlyException {
        requireId(id);
        if (scheduledAt == null || scheduledAt.trim().isEmpty()) {
            throw new ValidationException("'scheduledAt' is required");
        }
        JsonObject body = new JsonObject();
        body.addProperty("scheduledAt", scheduledAt);
        JsonObject response = client.patch("/calls/" + PathParams.encode(id), body, idempotencyKeyOf(options));
        return new Call(response);
    }

    /**
     * Get a new join token for a call placed with connect type
     * {@code browser} for a browser that didn't join before its token expired. Once a browser has joined, leaving ends the call.
     * Each token lets one browser join this call only and stops working
     * after ten minutes. Requires a live key and the {@code calls:write} scope.
     *
     * @param id The call's id
     * @return The call, with a new {@code getJoin()}
     * @throws SendlyException if the request fails; 409
     *         {@code call_not_joinable} or {@code call_ended}
     */
    public HumanCall joinToken(String id) throws SendlyException {
        requireId(id);
        JsonObject response = client.post("/calls/" + PathParams.encode(id) + "/token", new JsonObject(), null);
        return new HumanCall(response);
    }

    /**
     * List calls, most recently started first, 50 per page.
     *
     * @return The first page of calls
     * @throws SendlyException if the request fails
     */
    public CallListResponse list() throws SendlyException {
        return list(null);
    }

    /**
     * List calls with filters and paging. Live calls are reconciled before
     * they are returned, so a ring past its deadline shows as
     * {@code no_answer}.
     *
     * @param options Filters (status, direction, kind, agentId, agentKind, to, from) and
     *                paging (limit 1 to 100, offset); may be null
     * @return One page of calls
     * @throws SendlyException if the request fails; 400
     *         {@code invalid_request} for an unknown filter value
     */
    public CallListResponse list(ListCallsOptions options) throws SendlyException {
        JsonObject response = client.get("/calls", options != null ? options.toParams() : null);
        return new CallListResponse(response);
    }

    /**
     * Retrieve one call. Agent-handled calls carry their transcript; other
     * calls return {@code null} from {@code getTranscript()}.
     *
     * @param id The call's id
     * @return The call
     * @throws SendlyException if the request fails; 404
     *         {@code call_not_found} when the call is not in this workspace
     */
    public Call get(String id) throws SendlyException {
        requireId(id);
        JsonObject response = client.get("/calls/" + PathParams.encode(id), null);
        return new Call(response);
    }

    /**
     * End a call. A ringing call becomes {@code cancelled}
     * ({@code hangupClass} "caller_cancelled"), an active call becomes
     * {@code completed} ("normal"). A call that has already ended is returned
     * unchanged.
     * <p>
     * An idempotency key is generated automatically and reused across the
     * SDK's own retries; see {@link #hangup(String, IdempotentRequestOptions)}
     * to supply your own.
     * </p>
     *
     * @param id The call's id
     * @return The call after the hangup
     * @throws SendlyException if the request fails; 404
     *         {@code call_not_found} when the call is not in this workspace
     */
    public Call hangup(String id) throws SendlyException {
        return hangup(id, null);
    }

    /**
     * End a call with per-call options.
     *
     * @param id      The call's id
     * @param options Per-call options (optional idempotency key)
     * @return The call after the hangup
     * @throws SendlyException if the request fails
     */
    public Call hangup(String id, IdempotentRequestOptions options) throws SendlyException {
        requireId(id);
        JsonObject response = client.post("/calls/" + PathParams.encode(id) + "/hangup", new JsonObject(), idempotencyKeyOf(options));
        return new Call(response);
    }

    /**
     * Transfer the caller on an incoming phone call to the agent's transfer
     * number ({@code tools.transferTo}), whatever kind of agent is on the
     * call. See {@link #transfer(String, String, IdempotentRequestOptions)}.
     *
     * @param id The call's id
     * @return The call, {@code transfer.status} "pending"
     * @throws SendlyException if the request fails; 400
     *         {@code transfer_to_required} when the agent has no transfer
     *         number
     */
    public Call transfer(String id) throws SendlyException {
        return transfer(id, null, null);
    }

    /**
     * Transfer the caller on an incoming phone call to a number. See
     * {@link #transfer(String, String, IdempotentRequestOptions)}.
     *
     * @param id The call's id
     * @param to The number to transfer the caller to, in E.164; {@code null}
     *           uses the agent's transfer number
     * @return The call, {@code transfer.status} "pending"
     * @throws SendlyException if the request fails
     */
    public Call transfer(String id, String to) throws SendlyException {
        return transfer(id, to, null);
    }

    /**
     * Transfer the caller on an incoming phone call to another number, with
     * per-call options. Works whatever kind of agent is on the call.
     * <p>
     * {@code to} is a US or Canadian number in E.164 that is not
     * premium-rate, not the number the caller dialled and not a number the
     * agent answers. Left {@code null}, the caller goes to the agent's
     * transfer number ({@code tools.transferTo}); any other number needs
     * calling out switched on for the workspace. The call is returned at
     * once (202) with {@code getTransfer().getStatus()} "pending"; follow the
     * outcome with {@link #get(String)}. Once the caller is handed over the
     * call ends {@code completed} with {@code hangupClass} "transferred"; a
     * failed transfer leaves the caller on the call.
     * </p>
     * <p>
     * An idempotency key is generated automatically and reused across the
     * SDK's own retries unless you supply your own.
     * </p>
     *
     * @param id      The call's id
     * @param to      The number to transfer the caller to, in E.164;
     *                {@code null} uses the agent's transfer number
     * @param options Per-call options (optional idempotency key)
     * @return The call, {@code transfer.status} "pending"
     * @throws SendlyException if the request fails; 400
     *         {@code invalid_request} for a {@code to} that breaks the rules
     *         above, 400 {@code transfer_to_required} when no number was
     *         given and the agent has none, 402 {@code insufficient_credits}
     *         when the workspace has no credits left, 403
     *         {@code outbound_not_enabled} when {@code to} is not the
     *         agent's transfer number and calling out is off, 404
     *         {@code call_not_found}, 409 {@code call_not_active},
     *         {@code call_not_transferable} (not an incoming phone call) or
     *         {@code transfer_in_progress} (a transfer is under way, or the
     *         call has had 3 transfer attempts)
     */
    public Call transfer(String id, String to, IdempotentRequestOptions options) throws SendlyException {
        requireId(id);
        JsonObject body = new JsonObject();
        if (to != null) {
            body.addProperty("to", to);
        }
        JsonObject response = client.post("/calls/" + PathParams.encode(id) + "/transfer", body, idempotencyKeyOf(options));
        return new Call(response);
    }

    /**
     * Fetch a call's recording. When the status is {@code ready} the response
     * carries a signed download URL that works for five minutes; fetch again
     * for a fresh one. Recordings are Ogg/Opus; agent-handled calls are
     * recorded dual-channel, the agent on the left channel and the other
     * party on the right.
     *
     * @param id The call's id
     * @return The recording's status and, when ready, its URL and expiry
     * @throws SendlyException if the request fails; 404
     *         {@code call_not_found} when the call is not in this workspace
     */
    public CallRecording recording(String id) throws SendlyException {
        requireId(id);
        JsonObject response = client.get("/calls/" + PathParams.encode(id) + "/recording", null);
        return new CallRecording(response);
    }

    /**
     * Fetch a call's AI notes (preview): summary, what the caller wanted,
     * outcome, next steps, sentiment and any follow-up time. Notes are written
     * shortly after an answered agent call ends, once call summaries are
     * switched on with {@code voice().updateCallSummarySettings(true)}.
     *
     * @param id The call's id
     * @return The notes, or their state while they are not ready
     * @throws SendlyException if the request fails; 404 {@code call_not_found}
     *         or {@code call_summaries_not_enabled}
     */
    public CallSummary summary(String id) throws SendlyException {
        requireId(id);
        JsonObject response = client.get("/calls/" + PathParams.encode(id) + "/summary", null);
        return new CallSummary(response);
    }

    private static void requireId(String id) throws ValidationException {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Call ID is required");
        }
    }

    private static String idempotencyKeyOf(IdempotentRequestOptions options) {
        return options != null ? options.getIdempotencyKey() : null;
    }
}
