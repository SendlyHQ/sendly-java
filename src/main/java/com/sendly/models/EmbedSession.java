package com.sendly.models;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * A short-lived session for showing Sendly components inside your own app.
 * Hand {@link #getToken()} or a URL from {@link #getUrls()} to the browser,
 * never your API key.
 */
public class EmbedSession {
    public static final String COMPONENT_CONVERSATION = "conversation";
    public static final String COMPONENT_INBOX = "inbox";
    public static final String COMPONENT_VERIFICATION_STATUS = "verification-status";
    public static final String COMPONENT_CALL_BUTTON = "call-button";

    private String object;
    private String id;
    private String token;
    private String workspaceId;
    private List<String> components;
    private List<String> allowedOrigins;
    private String contactPhone;
    private boolean readOnly;
    private Theme theme;
    private Map<String, String> urls;
    private boolean testMode;
    private String expiresAt;
    private String createdAt;

    public String getObject() { return object; }
    public String getId() { return id; }
    public String getToken() { return token; }
    public String getWorkspaceId() { return workspaceId; }
    public List<String> getComponents() { return components == null ? Collections.emptyList() : components; }
    public List<String> getAllowedOrigins() { return allowedOrigins == null ? Collections.emptyList() : allowedOrigins; }
    public String getContactPhone() { return contactPhone; }
    public boolean isReadOnly() { return readOnly; }
    public Theme getTheme() { return theme; }
    /** Each component mapped to a ready-to-frame page. */
    public Map<String, String> getUrls() { return urls == null ? Collections.emptyMap() : urls; }
    public boolean isTestMode() { return testMode; }
    public String getExpiresAt() { return expiresAt; }
    public String getCreatedAt() { return createdAt; }

    /** How the components look. The accent color is null for the default. */
    public static class Theme {
        private String accentColor;
        private String appearance;
        private String radius;

        public String getAccentColor() { return accentColor; }
        public String getAppearance() { return appearance; }
        public String getRadius() { return radius; }
    }
}
