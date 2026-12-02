package com.sendly.resources;

import com.sendly.Sendly;
import com.sendly.exceptions.SendlyException;
import com.sendly.exceptions.ValidationException;
import com.sendly.models.CreateEmbedSessionRequest;
import com.sendly.models.EmbedSession;

/**
 * Embed API resource: short-lived sessions that show Sendly components (a
 * conversation, an inbox, the verification status) inside your own app.
 * Needs the sms:read and sms:send scopes.
 */
public class EmbedResource {
    private final Sendly client;

    public EmbedResource(Sendly client) {
        this.client = client;
    }

    /**
     * Create an embed session. While embedded components are off for your
     * account, this throws a {@link com.sendly.exceptions.NotFoundException}.
     *
     * @param request The session to create
     * @return The session, with its token and a URL per component
     * @throws SendlyException if the request fails
     */
    public EmbedSession createSession(CreateEmbedSessionRequest request) throws SendlyException {
        if (request == null || request.getComponents().isEmpty()) {
            throw new ValidationException("At least one component is required");
        }
        if (request.getAllowedOrigins().isEmpty()) {
            throw new ValidationException("At least one allowed origin is required");
        }
        if (request.getComponents().contains(EmbedSession.COMPONENT_CONVERSATION)
                && (request.getContactPhone() == null || request.getContactPhone().trim().isEmpty())) {
            throw new ValidationException("contactPhone is required for the conversation component");
        }

        return client.request("POST", "/embed/sessions", request.toJson(), EmbedSession.class);
    }
}
