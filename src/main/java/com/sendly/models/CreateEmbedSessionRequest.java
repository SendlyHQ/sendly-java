package com.sendly.models;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Request body for {@code embed().createSession()}: a short-lived session that
 * shows Sendly components inside your own app.
 *
 * <pre>{@code
 * CreateEmbedSessionRequest request = CreateEmbedSessionRequest.builder()
 *     .component(EmbedSession.COMPONENT_CONVERSATION)
 *     .contactPhone("+15555550123")
 *     .allowedOrigin("https://crm.example.com")
 *     .accentColor("#2563eb")
 *     .build();
 * }</pre>
 */
public class CreateEmbedSessionRequest {
    private final List<String> components;
    private final List<String> allowedOrigins;
    private final String contactPhone;
    private final String workspaceId;
    private final Integer expiresInMinutes;
    private final Boolean readOnly;
    private final String accentColor;
    private final String appearance;
    private final String radius;

    private CreateEmbedSessionRequest(Builder builder) {
        this.components = Collections.unmodifiableList(new ArrayList<>(builder.components));
        this.allowedOrigins = Collections.unmodifiableList(new ArrayList<>(builder.allowedOrigins));
        this.contactPhone = builder.contactPhone;
        this.workspaceId = builder.workspaceId;
        this.expiresInMinutes = builder.expiresInMinutes;
        this.readOnly = builder.readOnly;
        this.accentColor = builder.accentColor;
        this.appearance = builder.appearance;
        this.radius = builder.radius;
    }

    public List<String> getComponents() { return components; }
    public List<String> getAllowedOrigins() { return allowedOrigins; }
    public String getContactPhone() { return contactPhone; }
    public String getWorkspaceId() { return workspaceId; }
    public Integer getExpiresInMinutes() { return expiresInMinutes; }
    public Boolean getReadOnly() { return readOnly; }
    public String getAccentColor() { return accentColor; }
    public String getAppearance() { return appearance; }
    public String getRadius() { return radius; }

    /** Serialize to the JSON body the API expects (camelCase keys). */
    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        JsonArray c = new JsonArray();
        components.forEach(c::add);
        o.add("components", c);
        JsonArray origins = new JsonArray();
        allowedOrigins.forEach(origins::add);
        o.add("allowedOrigins", origins);
        if (contactPhone != null) o.addProperty("contactPhone", contactPhone);
        if (workspaceId != null) o.addProperty("workspaceId", workspaceId);
        if (expiresInMinutes != null) o.addProperty("expiresInMinutes", expiresInMinutes);
        if (readOnly != null) o.addProperty("readOnly", readOnly);
        if (accentColor != null || appearance != null || radius != null) {
            JsonObject theme = new JsonObject();
            if (accentColor != null) theme.addProperty("accentColor", accentColor);
            if (appearance != null) theme.addProperty("appearance", appearance);
            if (radius != null) theme.addProperty("radius", radius);
            o.add("theme", theme);
        }
        return o;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final List<String> components = new ArrayList<>();
        private final List<String> allowedOrigins = new ArrayList<>();
        private String contactPhone;
        private String workspaceId;
        private Integer expiresInMinutes;
        private Boolean readOnly;
        private String accentColor;
        private String appearance;
        private String radius;

        /** Add a component: conversation, inbox, verification-status or call-button. */
        public Builder component(String component) {
            this.components.add(component);
            return this;
        }

        /** Add an https origin (scheme and host only) allowed to frame the components. 1 to 5. */
        public Builder allowedOrigin(String origin) {
            this.allowedOrigins.add(origin);
            return this;
        }

        /** The contact to show, in E.164 format. Required for the conversation component. */
        public Builder contactPhone(String contactPhone) {
            this.contactPhone = contactPhone;
            return this;
        }

        /** With an enterprise master key, a workspace the enterprise owns. */
        public Builder workspaceId(String workspaceId) {
            this.workspaceId = workspaceId;
            return this;
        }

        /** Minutes until the session expires. 15 by default, 60 at most. */
        public Builder expiresInMinutes(int expiresInMinutes) {
            this.expiresInMinutes = expiresInMinutes;
            return this;
        }

        /** Hide the composer so the components only show messages. */
        public Builder readOnly(boolean readOnly) {
            this.readOnly = readOnly;
            return this;
        }

        /** Accent color as a hex code, such as {@code #2563eb}. */
        public Builder accentColor(String accentColor) {
            this.accentColor = accentColor;
            return this;
        }

        /** light, dark or system. */
        public Builder appearance(String appearance) {
            this.appearance = appearance;
            return this;
        }

        /** none, sm, md, lg or full. */
        public Builder radius(String radius) {
            this.radius = radius;
            return this;
        }

        public CreateEmbedSessionRequest build() {
            return new CreateEmbedSessionRequest(this);
        }
    }
}
