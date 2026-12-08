package com.sendly.models;

/**
 * Webhook event types emitted by Sendly. Use the {@code value} string when
 * subscribing so you catch typos at compile time.
 */
public enum WebhookEventType {
    /**
     * @deprecated The API has never emitted this and rejects it when you
     *     subscribe. It will be removed in the next major version.
     */
    @Deprecated
    MESSAGE_QUEUED("message.queued"),
    MESSAGE_SENT("message.sent"),
    MESSAGE_DELIVERED("message.delivered"),
    MESSAGE_READ("message.read"),
    MESSAGE_FAILED("message.failed"),
    MESSAGE_BOUNCED("message.bounced"),
    MESSAGE_RETRYING("message.retrying"),
    MESSAGE_RECEIVED("message.received"),
    MESSAGE_OPT_OUT("message.opt_out"),
    MESSAGE_OPT_IN("message.opt_in"),
    VERIFICATION_CREATED("verification.created"),
    VERIFICATION_DELIVERED("verification.delivered"),
    VERIFICATION_VERIFIED("verification.verified"),
    VERIFICATION_EXPIRED("verification.expired"),
    VERIFICATION_FAILED("verification.failed"),
    VERIFICATION_RESENT("verification.resent"),
    VERIFICATION_DELIVERY_FAILED("verification.delivery_failed"),
    CONVERSATION_CREATED("conversation.created"),
    CONVERSATION_UPDATED("conversation.updated"),
    DRAFT_CREATED("draft.created"),
    DRAFT_APPROVED("draft.approved"),
    DRAFT_REJECTED("draft.rejected"),
    CONTACT_AUTO_FLAGGED("contact.auto_flagged"),
    CONTACT_MARKED_VALID("contact.marked_valid"),
    CONTACTS_LOOKUP_COMPLETED("contacts.lookup_completed"),
    CONTACTS_BULK_MARKED_VALID("contacts.bulk_marked_valid"),
    BRAND_VERIFIED("brand.verified"),
    BRAND_FAILED("brand.failed"),
    CAMPAIGN_APPROVED("campaign.approved"),
    CAMPAIGN_REJECTED("campaign.rejected"),
    CAMPAIGN_SUSPENDED("campaign.suspended"),
    ASSIGNMENT_CONFIRMED("assignment.confirmed"),
    ASSIGNMENT_FAILED("assignment.failed"),
    RCS_BRAND_VERIFIED("rcs_brand.verified"),
    RCS_BRAND_FAILED("rcs_brand.failed"),
    RCS_AGENT_TESTING("rcs_agent.testing"),
    RCS_AGENT_LIVE("rcs_agent.live"),
    RCS_AGENT_REJECTED("rcs_agent.rejected"),
    RCS_AGENT_ACTION_REQUIRED("rcs_agent.action_required"),
    PORT_COMPLETED("port.completed"),
    PORT_OUT_REQUESTED("port_out.requested"),
    PORT_OUT_COMPLETED("port_out.completed"),
    PORT_OUT_REJECTED("port_out.rejected"),
    PORT_OUT_CANCELLED("port_out.cancelled"),
    NUMBER_ACTIVATED("number.activated"),
    NUMBER_FAILED("number.failed"),
    NUMBER_REQUIREMENTS_REQUIRED("number.requirements_required"),
    NUMBER_RELEASED("number.released"),
    NUMBER_HEALTH_CHANGED("number.health_changed"),
    WHATSAPP_ACCOUNT_CONNECTED("whatsapp_account.connected"),
    WHATSAPP_ACCOUNT_FAILED("whatsapp_account.failed"),
    WHATSAPP_TEMPLATE_APPROVED("whatsapp_template.approved"),
    WHATSAPP_TEMPLATE_REJECTED("whatsapp_template.rejected"),
    WHATSAPP_TEMPLATE_PAUSED("whatsapp_template.paused"),
    CALL_STARTED("call.started"),
    CALL_COMPLETED("call.completed"),
    CALL_RECORDING_READY("call.recording.ready"),
    CALL_SCHEDULED("call.scheduled"),
    CALL_SCHEDULE_CANCELLED("call.schedule_cancelled"),
    CALL_FORWARDED("call.forwarded"),
    CALL_MISSED("call.missed"),
    CALL_VOICEMAIL("call.voicemail"),
    CALL_SUMMARIZED("call.summarized"),
    CALL_TRANSFERRED("call.transferred"),
    CALL_INITIATED("call.initiated"),
    CALL_RINGING("call.ringing"),
    CALL_NO_ANSWER("call.no_answer"),
    CALL_MACHINE_DETECTED("call.machine_detected"),
    CALL_TRANSCRIBED("call.transcribed"),
    SHORT_CODE_ACTION_REQUIRED("short_code.action_required"),
    SHORT_CODE_REJECTED("short_code.rejected"),
    SHORT_CODE_FILED("short_code.filed"),
    SHORT_CODE_LIVE("short_code.live"),
    SHORT_CODE_SUSPENDED("short_code.suspended"),
    SHORT_CODE_REACTIVATED("short_code.reactivated"),
    SHORT_CODE_CANCELLED("short_code.cancelled"),
    SHORT_CODE_PAYMENT_SUCCEEDED("short_code.payment_succeeded"),
    SHORT_CODE_PAYMENT_FAILED("short_code.payment_failed");

    private final String value;

    WebhookEventType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}
