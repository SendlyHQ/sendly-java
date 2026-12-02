package com.sendly.models;

/**
 * {@code error} codes the calls and voice endpoints ({@code calls()} and
 * {@code voice()}) answer with, surfaced on
 * {@code SendlyException.getApiErrorCode()}.
 */
public final class CallErrorCode {
    /** 404: voice is not enabled for this workspace yet. */
    public static final String VOICE_NOT_ENABLED = "voice_not_enabled";
    /** 404: calls to phone numbers are not enabled for this workspace yet. */
    public static final String OUTBOUND_CALLS_NOT_ENABLED = "outbound_calls_not_enabled";
    /** 503: outbound calling, or switching voice on for a number, is not available right now. */
    public static final String VOICE_UNAVAILABLE = "voice_unavailable";
    /** 503: AI agents are not switched on for this deployment yet. */
    public static final String AGENTS_UNAVAILABLE = "agents_unavailable";
    /**
     * 400: calls placed over the API are answered by an AI agent; pass
     * {@code agentId}. Also: a number set to {@code agent} mode needs an agent.
     */
    public static final String AGENT_REQUIRED = "agent_required";
    /** 404: that agent does not exist in this workspace. */
    public static final String AGENT_NOT_FOUND = "agent_not_found";
    /** 409: switch the agent on before calling with it or pointing a number at it. */
    public static final String AGENT_DISABLED = "agent_disabled";
    /** 409: the agent still answers one or more numbers; point them elsewhere before deleting it. */
    public static final String AGENT_IN_USE = "agent_in_use";
    /**
     * 409: the agent's kind is {@code sip} or {@code websocket}, which answer
     * incoming calls only; a {@code custom_llm} agent can place calls.
     */
    public static final String AGENT_KIND_UNSUPPORTED = "agent_kind_unsupported";
    /**
     * 403: the agent's kind is one of your own (or a connection or
     * {@code rotateSigningSecret} was sent) and the workspace's
     * bring-your-own-agent feature is off; support switches it on.
     */
    public static final String BYO_AGENTS_NOT_ENABLED = "byo_agents_not_enabled";
    /** 409: the workspace already has the most agents it can hold (20). */
    public static final String AGENT_LIMIT = "agent_limit";
    /** 400: {@code voiceMode} is not {@code none}, {@code ring_dashboard} or {@code agent}. */
    public static final String INVALID_VOICE_MODE = "invalid_voice_mode";
    /**
     * 400: an emergency address field is missing or malformed; or 422: the
     * address could not be validated, and the response body's
     * {@code suggested} holds a corrected address when one was found.
     */
    public static final String INVALID_ADDRESS = "invalid_address";
    /** 400: emergency addresses apply to US and Canadian numbers only. */
    public static final String E911_NOT_APPLICABLE = "e911_not_applicable";
    /** 503: voice could not be switched on for the number; try again. */
    public static final String VOICE_ATTACH_FAILED = "voice_attach_failed";
    /**
     * 503: the emergency address registration was refused. Permanent when the
     * message says the number couldn't be found for emergency registration
     * (contact support); otherwise try again later.
     */
    public static final String CARRIER_REFUSED = "carrier_refused";
    /** 400: the number is not a valid phone number, or you tried to call your own number. */
    public static final String INVALID_NUMBER = "invalid_number";
    /** 400: calls can only be placed to US and Canadian numbers. */
    public static final String DESTINATION_NOT_SUPPORTED = "destination_not_supported";
    /** 400: {@code metadata} breaks the key or value limits. */
    public static final String INVALID_METADATA = "invalid_metadata";
    /** 400: another field is invalid; the message names it. */
    public static final String INVALID_REQUEST = "invalid_request";
    /** 400: the workspace has more than one voice-enabled number; choose {@code from}. */
    public static final String FROM_NUMBER_REQUIRED = "from_number_required";
    /** 400: calls can only be placed from US and Canadian numbers. */
    public static final String FROM_NUMBER_NOT_SUPPORTED = "from_number_not_supported";
    /** 409: enable voice on one of your numbers first. */
    public static final String NO_VOICE_NUMBER = "no_voice_number";
    /** 404: the number (a call's {@code from}, or the number you are configuring) is not active in your workspace. */
    public static final String NUMBER_NOT_FOUND = "number_not_found";
    /** 428: register an emergency address for the number before placing calls. */
    public static final String E911_REQUIRED = "e911_required";
    /** 402: the balance does not cover one minute at the agent rate, or (on a transfer) the workspace has no credits left. */
    public static final String INSUFFICIENT_CREDITS = "insufficient_credits";
    /** 409: every line in the workspace is in use; try again in a moment. */
    public static final String LINES_BUSY = "lines_busy";
    /** 429: today's calling limit has been reached: the workspace's or platform's minutes, or the from number's calls for the UTC day. */
    public static final String DAILY_CALL_LIMIT = "daily_call_limit";
    /** 429: too many calls placed in the last minute, or faster than the workspace's calling guardrails allow. */
    public static final String RATE_LIMIT_EXCEEDED = "rate_limit_exceeded";
    /**
     * 429: this address has sent too many invalid API keys, so the key is
     * wrong. Never retried automatically; {@code getRetryAfter()} says when
     * the lockout ends.
     */
    public static final String TOO_MANY_FAILED_KEY_ATTEMPTS = "too_many_failed_key_attempts";
    /** 429: too many API key checks are already running; retried automatically after a second. */
    public static final String TOO_MANY_CONCURRENT_VERIFICATIONS = "too_many_concurrent_verifications";
    /** 404: no call with that id is in this workspace. */
    public static final String CALL_NOT_FOUND = "call_not_found";
    /** 409: the call is not in progress, so it can't be transferred. */
    public static final String CALL_NOT_ACTIVE = "call_not_active";
    /** 409: only incoming phone calls can be transferred. */
    public static final String CALL_NOT_TRANSFERABLE = "call_not_transferable";
    /** 409: a transfer is already under way, or the call has had 3 transfer attempts. */
    public static final String TRANSFER_IN_PROGRESS = "transfer_in_progress";
    /** 400: no transfer number was given and the agent has none ({@code tools.transferTo}). */
    public static final String TRANSFER_TO_REQUIRED = "transfer_to_required";
    /** 403: the transfer number is not the agent's, and calling out is not switched on for the workspace. */
    public static final String OUTBOUND_NOT_ENABLED = "outbound_not_enabled";
    /** 403: phone calls and voice changes need a live API key. */
    public static final String LIVE_KEY_REQUIRED = "live_key_required";
    /**
     * 403: the key's workspace role may not do this: place or end calls,
     * change a number's voice settings or emergency address, or manage agents.
     */
    public static final String FORBIDDEN = "forbidden";
    /** 403: the API key lacks the {@code calls:read} or {@code calls:write} scope. */
    public static final String INSUFFICIENT_PERMISSIONS = "insufficient_permissions";
    /** 500: something went wrong on Sendly's side. */
    public static final String VOICE_INTERNAL_ERROR = "voice_internal_error";
    /** 404: click-to-call is not switched on for this workspace yet. */
    public static final String HUMAN_CALLS_NOT_ENABLED = "human_calls_not_enabled";
    /** 409: only calls placed with connect type {@code browser} can be joined from a browser. */
    public static final String CALL_NOT_JOINABLE = "call_not_joinable";
    /** 409: the call has already ended. */
    public static final String CALL_ENDED = "call_ended";
    /** 409: the number is on the workspace's do-not-call list. */
    public static final String DO_NOT_CALL = "do_not_call";
    /** 422: calls can only be placed between 8am and 9pm in the recipient's local time. */
    public static final String OUTSIDE_CALLING_HOURS = "outside_calling_hours";
    /** 409: the call is no longer scheduled: it has already rung or ended. */
    public static final String CALL_NOT_SCHEDULED = "call_not_scheduled";

    private CallErrorCode() {}
}
