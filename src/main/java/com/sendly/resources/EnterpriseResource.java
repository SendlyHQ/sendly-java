package com.sendly.resources;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sendly.Sendly;
import com.sendly.exceptions.SendlyException;
import com.sendly.exceptions.ValidationException;
import com.sendly.models.ListWorkspacesOptions;
import com.sendly.models.VerificationSubmitInput;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnterpriseResource {
    private final Sendly client;
    private final Workspaces workspaces;
    private final Webhooks webhooks;
    private final Analytics analytics;
    private final Settings settings;
    private final Billing billing;
    private final Credits credits;
    private final Agents agents;

    public EnterpriseResource(Sendly client) {
        this.client = client;
        this.workspaces = new Workspaces(client);
        this.webhooks = new Webhooks(client);
        this.analytics = new Analytics(client);
        this.settings = new Settings(client);
        this.billing = new Billing(client);
        this.credits = new Credits(client);
        this.agents = new Agents(client);
    }

    public Workspaces workspaces() {
        return workspaces;
    }

    public Webhooks webhooks() {
        return webhooks;
    }

    public Analytics analytics() {
        return analytics;
    }

    public Settings settings() {
        return settings;
    }

    public Billing billing() {
        return billing;
    }

    public Credits credits() {
        return credits;
    }

    public Agents agents() {
        return agents;
    }

    public JsonObject getAccount() throws SendlyException {
        return client.get("/enterprise/account", null);
    }

    public JsonObject provision(JsonObject options) throws SendlyException {
        if (options == null) {
            throw new ValidationException("Provision options are required");
        }
        if (!options.has("name") || options.get("name").getAsString().trim().isEmpty()) {
            throw new ValidationException("Workspace name is required");
        }
        return client.post("/enterprise/workspaces/provision", options);
    }

    public JsonObject generateBusinessPage(JsonObject options) throws SendlyException {
        if (options == null) {
            throw new ValidationException("Business page options are required");
        }
        if (!options.has("businessName") || options.get("businessName").getAsString().trim().isEmpty()) {
            throw new ValidationException("businessName is required");
        }
        return client.post("/enterprise/business-page/generate", options);
    }

    public JsonObject uploadVerificationDocument(File file) throws SendlyException {
        return uploadVerificationDocument(file, null, null);
    }

    public JsonObject uploadVerificationDocument(File file, String workspaceId, String verificationId) throws SendlyException {
        return uploadVerificationDocument(file, workspaceId, verificationId, null);
    }

    /**
     * Upload a business registration document with an explicit content type.
     * <p>
     * The API accepts only {@code image/png}, {@code image/jpeg},
     * {@code image/gif}, {@code image/webp} and {@code application/pdf}, up
     * to 10 MB. Without a content type it is taken from the file's extension
     * ({@code .png}, {@code .jpg}, {@code .jpeg}, {@code .gif}, {@code .webp}
     * or {@code .pdf}); pass one for a file named otherwise.
     *
     * @param file           The document
     * @param workspaceId    Optional workspace whose verification gets the document
     * @param verificationId Optional verification that gets the document
     * @param contentType    The document's content type, such as {@code image/png}; null to use the extension
     * @return The stored document's {@code url} and {@code id}
     * @throws SendlyException if the request fails
     */
    public JsonObject uploadVerificationDocument(File file, String workspaceId, String verificationId,
                                                 String contentType) throws SendlyException {
        if (file == null || !file.exists()) {
            throw new ValidationException("A valid file is required");
        }

        if (contentType == null || contentType.trim().isEmpty()) {
            contentType = "application/octet-stream";
            String name = file.getName().toLowerCase();
            if (name.endsWith(".jpg") || name.endsWith(".jpeg")) contentType = "image/jpeg";
            else if (name.endsWith(".png")) contentType = "image/png";
            else if (name.endsWith(".gif")) contentType = "image/gif";
            else if (name.endsWith(".pdf")) contentType = "application/pdf";
            else if (name.endsWith(".webp")) contentType = "image/webp";
        }
        MediaType mediaType = MediaType.parse(contentType.trim());
        if (mediaType == null) {
            throw new ValidationException("Invalid content type: " + contentType);
        }

        MultipartBody.Builder bodyBuilder = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", file.getName(),
                        RequestBody.create(file, mediaType));

        if (workspaceId != null && !workspaceId.isEmpty()) {
            bodyBuilder.addFormDataPart("workspaceId", workspaceId);
        }
        if (verificationId != null && !verificationId.isEmpty()) {
            bodyBuilder.addFormDataPart("verificationId", verificationId);
        }

        return client.postMultipart("/enterprise/verification-document/upload", bodyBuilder.build());
    }

    public static class Workspaces {
        private final Sendly client;

        public Workspaces(Sendly client) {
            this.client = client;
        }

        public JsonObject create(String name) throws SendlyException {
            return create(name, null);
        }

        public JsonObject create(String name, String description) throws SendlyException {
            if (name == null || name.trim().isEmpty()) {
                throw new ValidationException("Workspace name is required");
            }

            JsonObject body = new JsonObject();
            body.addProperty("name", name.trim());
            if (description != null && !description.trim().isEmpty()) {
                body.addProperty("description", description.trim());
            }

            return client.post("/enterprise/workspaces", body);
        }

        public JsonObject list() throws SendlyException {
            return client.get("/enterprise/workspaces", null);
        }

        /**
         * List workspaces with filters, sorting and paging.
         *
         * @param options Filters to send; null lists with the API's defaults
         * @return The workspaces page
         * @throws SendlyException if the request fails
         */
        public JsonObject list(ListWorkspacesOptions options) throws SendlyException {
            return client.get("/enterprise/workspaces", options != null ? options.toParams() : null);
        }

        public JsonObject get(String workspaceId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            return client.get("/enterprise/workspaces/" + PathParams.encode(workspaceId), null);
        }

        public void delete(String workspaceId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            client.delete("/enterprise/workspaces/" + PathParams.encode(workspaceId));
        }

        /**
         * Submit (or resubmit) a verification for an enterprise workspace.
         *
         * <p>Partial-update friendly (May 2026): for resubmit on an existing
         * workspace, you only need to set the fields you want to change —
         * everything else is preserved from the existing record. Hosted
         * page URLs ({@code /biz/}, {@code /opt-in/}, {@code /legal/})
         * generated during provision are auto-preserved.</p>
         *
         * <p>For sole proprietors leave {@code brn}, {@code brnType},
         * {@code brnCountry} unset — the server strips them before
         * forwarding to the carrier.</p>
         *
         * <p>Null fields are dropped from the JSON body, so omitting a
         * field on the input means "do not change".</p>
         */
        public JsonObject submitVerification(String workspaceId, VerificationSubmitInput data) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (data == null || data.isEmpty()) {
                throw new ValidationException("Verification data is required");
            }
            return client.post("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/verification/submit", data);
        }

        /**
         * Convenience alias for resubmits. Reads more naturally when you
         * only want to update a few fields after a rejection. Identical
         * semantics to {@link #submitVerification(String, VerificationSubmitInput)}.
         */
        public JsonObject resubmitVerification(String workspaceId, VerificationSubmitInput partial) throws SendlyException {
            return submitVerification(workspaceId, partial);
        }

        /**
         * Raw {@link JsonObject} overload kept for callers that build the
         * payload by hand. Prefer the typed
         * {@link #submitVerification(String, VerificationSubmitInput)} form.
         */
        public JsonObject submitVerification(String workspaceId, JsonObject data) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (data == null || data.size() == 0) {
                throw new ValidationException("Verification data is required");
            }
            return client.post("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/verification/submit", data);
        }

        /**
         * Give a workspace the verification of another workspace you own,
         * sharing its toll-free number.
         *
         * @param workspaceId       Workspace that inherits the verification
         * @param sourceWorkspaceId Workspace whose verification is inherited
         * @return The inherited verification
         * @throws SendlyException if the request fails
         */
        public JsonObject inheritVerification(String workspaceId, String sourceWorkspaceId) throws SendlyException {
            return inheritVerification(workspaceId, sourceWorkspaceId, false);
        }

        /**
         * Give a workspace the verification of another workspace you own.
         *
         * @param workspaceId       Workspace that inherits the verification
         * @param sourceWorkspaceId Workspace whose verification is inherited
         * @param purchaseNewNumber True to copy only the business details,
         *                          buy the workspace its own toll-free number
         *                          and submit it for verification. The
         *                          response then has {@code newNumber: true},
         *                          and its {@code tollFreeNumber} is null if no
         *                          number could be bought. False shares the
         *                          source workspace's verified number.
         * @return The inherited verification
         * @throws SendlyException if the request fails
         */
        public JsonObject inheritVerification(String workspaceId, String sourceWorkspaceId, boolean purchaseNewNumber) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (sourceWorkspaceId == null || sourceWorkspaceId.isEmpty()) {
                throw new ValidationException("Source workspace ID is required");
            }

            JsonObject body = new JsonObject();
            body.addProperty("sourceWorkspaceId", sourceWorkspaceId);
            if (purchaseNewNumber) {
                body.addProperty("purchaseNewNumber", true);
            }

            return client.post("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/verification/inherit", body);
        }

        public JsonObject getVerification(String workspaceId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            return client.get("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/verification", null);
        }

        public JsonObject transferCredits(String workspaceId, String sourceWorkspaceId, int amount) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (sourceWorkspaceId == null || sourceWorkspaceId.isEmpty()) {
                throw new ValidationException("Source workspace ID is required");
            }
            if (amount <= 0) {
                throw new ValidationException("Amount must be a positive integer");
            }

            JsonObject body = new JsonObject();
            body.addProperty("source_workspace_id", sourceWorkspaceId);
            body.addProperty("amount", amount);

            return client.post("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/transfer-credits", body);
        }

        public JsonObject getCredits(String workspaceId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            return client.get("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/credits", null);
        }

        /**
         * Create a test API key named "API key" for a workspace.
         *
         * @param workspaceId Workspace ID
         * @return The created key, including the raw key value (shown only once)
         * @throws SendlyException if the request fails
         */
        public JsonObject createKey(String workspaceId) throws SendlyException {
            return createKey(workspaceId, null, null);
        }

        /**
         * Create an API key for a workspace.
         *
         * @param workspaceId Workspace ID
         * @param name        Key name; null or empty names the key "API key"
         * @param type        {@code test} or {@code live}; null creates a test key
         * @return The created key, including the raw key value (shown only once)
         * @throws SendlyException if the request fails
         */
        public JsonObject createKey(String workspaceId, String name, String type) throws SendlyException {
            validateWorkspaceId(workspaceId);

            JsonObject body = new JsonObject();
            body.addProperty("name", name != null && !name.isEmpty() ? name : "API key");
            if (type != null && !type.isEmpty()) {
                body.addProperty("type", type);
            }

            return client.post("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/keys", body);
        }

        public List<JsonObject> listKeys(String workspaceId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            JsonObject response = client.get("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/keys", null);

            List<JsonObject> keys = new ArrayList<>();
            JsonArray array = null;

            if (response.has("data") && response.get("data").isJsonArray()) {
                array = response.getAsJsonArray("data");
            } else if (response.has("keys") && response.get("keys").isJsonArray()) {
                array = response.getAsJsonArray("keys");
            }

            if (array != null) {
                for (int i = 0; i < array.size(); i++) {
                    keys.add(array.get(i).getAsJsonObject());
                }
            }

            return keys;
        }

        public void revokeKey(String workspaceId, String keyId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (keyId == null || keyId.isEmpty()) {
                throw new ValidationException("Key ID is required");
            }
            client.delete("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/keys/" + PathParams.encode(keyId));
        }

        /**
         * List a workspace's opt-in pages.
         *
         * @param workspaceId Workspace ID
         * @return {@code {"data": [...]}}: the API answers with a list of
         *         pages, which is returned under {@code data}
         * @throws SendlyException if the request fails
         */
        public JsonObject listOptInPages(String workspaceId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            return client.get("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/opt-in-pages", null);
        }

        public JsonObject createOptInPage(String workspaceId, JsonObject options) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (options == null) {
                throw new ValidationException("Opt-in page options are required");
            }
            if (!options.has("businessName") || options.get("businessName").getAsString().trim().isEmpty()) {
                throw new ValidationException("businessName is required");
            }
            return client.post("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/opt-in-pages", options);
        }

        public JsonObject updateOptInPage(String workspaceId, String pageId, JsonObject options) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (pageId == null || pageId.isEmpty()) {
                throw new ValidationException("Page ID is required");
            }
            if (options == null) {
                throw new ValidationException("Update options are required");
            }
            return client.patch("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/opt-in-pages/" + PathParams.encode(pageId), options);
        }

        public void deleteOptInPage(String workspaceId, String pageId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (pageId == null || pageId.isEmpty()) {
                throw new ValidationException("Page ID is required");
            }
            client.delete("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/opt-in-pages/" + PathParams.encode(pageId));
        }

        public JsonObject setWebhook(String workspaceId, JsonObject options) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (options == null) {
                throw new ValidationException("Webhook options are required");
            }
            if (!options.has("url") || options.get("url").getAsString().trim().isEmpty()) {
                throw new ValidationException("Webhook URL is required");
            }
            return client.put("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/webhooks", options);
        }

        /**
         * List a workspace's webhooks.
         *
         * @param workspaceId Workspace ID
         * @return {@code {"data": [...]}}: the API answers with a list of
         *         webhooks, which is returned under {@code data}
         * @throws SendlyException if the request fails
         */
        public JsonObject listWebhooks(String workspaceId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            return client.get("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/webhooks", null);
        }

        public void deleteWebhooks(String workspaceId) throws SendlyException {
            deleteWebhooks(workspaceId, null);
        }

        public void deleteWebhooks(String workspaceId, String webhookId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            String path = "/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/webhooks";
            if (webhookId != null && !webhookId.isEmpty()) {
                path += "?webhookId=" + webhookId;
            }
            client.delete(path);
        }

        public JsonObject testWebhook(String workspaceId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            return client.post("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/webhooks/test", new JsonObject());
        }

        public JsonObject suspend(String workspaceId) throws SendlyException {
            return suspend(workspaceId, null);
        }

        public JsonObject suspend(String workspaceId, String reason) throws SendlyException {
            validateWorkspaceId(workspaceId);
            JsonObject body = new JsonObject();
            if (reason != null && !reason.isEmpty()) {
                body.addProperty("reason", reason);
            }
            return client.post("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/suspend", body);
        }

        public JsonObject resume(String workspaceId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            return client.post("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/resume", new JsonObject());
        }

        public JsonObject provisionBulk(JsonArray workspaces) throws SendlyException {
            if (workspaces == null || workspaces.size() == 0) {
                throw new ValidationException("Workspaces array is required");
            }
            if (workspaces.size() > 100) {
                throw new ValidationException("Maximum 100 workspaces per bulk provision");
            }

            JsonObject body = new JsonObject();
            body.add("workspaces", workspaces);

            return client.post("/enterprise/workspaces/provision/bulk", body);
        }

        public JsonObject setCustomDomain(String workspaceId, String pageId, String domain) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (pageId == null || pageId.isEmpty()) {
                throw new ValidationException("Page ID is required");
            }
            if (domain == null || domain.isEmpty()) {
                throw new ValidationException("Domain is required");
            }

            JsonObject body = new JsonObject();
            body.addProperty("domain", domain);

            return client.put("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/pages/" + PathParams.encode(pageId) + "/domain", body);
        }

        public JsonObject sendInvitation(String workspaceId, String email, String role) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (email == null || email.isEmpty()) {
                throw new ValidationException("Email is required");
            }
            if (role == null || role.isEmpty()) {
                throw new ValidationException("Role is required");
            }

            JsonObject body = new JsonObject();
            body.addProperty("email", email);
            body.addProperty("role", role);

            return client.post("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/invitations", body);
        }

        /**
         * List a workspace's invitations.
         *
         * @param workspaceId Workspace ID
         * @return {@code {"data": [...]}}: the API answers with a list of
         *         invitations, which is returned under {@code data}
         * @throws SendlyException if the request fails
         */
        public JsonObject listInvitations(String workspaceId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            return client.get("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/invitations", null);
        }

        public void cancelInvitation(String workspaceId, String inviteId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (inviteId == null || inviteId.isEmpty()) {
                throw new ValidationException("Invitation ID is required");
            }
            client.delete("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/invitations/" + PathParams.encode(inviteId));
        }

        public JsonObject getQuota(String workspaceId) throws SendlyException {
            validateWorkspaceId(workspaceId);
            return client.get("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/quota", null);
        }

        public JsonObject setQuota(String workspaceId, Integer monthlyMessageQuota) throws SendlyException {
            validateWorkspaceId(workspaceId);
            if (monthlyMessageQuota == null) {
                throw new ValidationException("Monthly message quota is required");
            }

            JsonObject body = new JsonObject();
            body.addProperty("monthlyMessageQuota", monthlyMessageQuota);

            return client.put("/enterprise/workspaces/" + PathParams.encode(workspaceId) + "/quota", body);
        }

        private void validateWorkspaceId(String workspaceId) {
            if (workspaceId == null || workspaceId.isEmpty()) {
                throw new ValidationException("Workspace ID is required");
            }
        }
    }

    public static class Webhooks {
        private final Sendly client;

        public Webhooks(Sendly client) {
            this.client = client;
        }

        public JsonObject set(String url) throws SendlyException {
            if (url == null || url.isEmpty()) {
                throw new ValidationException("Webhook URL is required");
            }

            JsonObject body = new JsonObject();
            body.addProperty("url", url);

            return client.post("/enterprise/webhooks", body);
        }

        public JsonObject get() throws SendlyException {
            return client.get("/enterprise/webhooks", null);
        }

        public void delete() throws SendlyException {
            client.delete("/enterprise/webhooks");
        }

        public JsonObject test() throws SendlyException {
            return client.post("/enterprise/webhooks/test", new JsonObject());
        }

        public JsonObject rotateSecret() throws SendlyException {
            return client.post("/enterprise/webhooks/rotate-secret", new JsonObject());
        }
    }

    public static class Analytics {
        private final Sendly client;

        public Analytics(Sendly client) {
            this.client = client;
        }

        public JsonObject overview() throws SendlyException {
            return client.get("/enterprise/analytics/overview", null);
        }

        public JsonObject messages() throws SendlyException {
            return messages(null, null);
        }

        public JsonObject messages(String period, String workspaceId) throws SendlyException {
            Map<String, String> params = new HashMap<>();
            if (period != null && !period.isEmpty()) {
                params.put("period", period);
            }
            if (workspaceId != null && !workspaceId.isEmpty()) {
                params.put("workspaceId", workspaceId);
            }
            return client.get("/enterprise/analytics/messages", params.isEmpty() ? null : params);
        }

        /**
         * Delivery statistics for each workspace.
         *
         * @return {@code {"data": [...]}}: the API answers with one entry per
         *         workspace, returned under {@code data}
         * @throws SendlyException if the request fails
         */
        public JsonObject delivery() throws SendlyException {
            return client.get("/enterprise/analytics/delivery", null);
        }

        public JsonObject credits() throws SendlyException {
            return credits(null);
        }

        public JsonObject credits(String period) throws SendlyException {
            Map<String, String> params = new HashMap<>();
            if (period != null && !period.isEmpty()) {
                params.put("period", period);
            }
            return client.get("/enterprise/analytics/credits", params.isEmpty() ? null : params);
        }
    }

    public static class Settings {
        private final Sendly client;

        public Settings(Sendly client) {
            this.client = client;
        }

        public JsonObject getAutoTopUp() throws SendlyException {
            return client.get("/enterprise/settings/auto-top-up", null);
        }

        public JsonObject updateAutoTopUp(JsonObject options) throws SendlyException {
            if (options == null) {
                throw new ValidationException("Auto top-up options are required");
            }
            return client.put("/enterprise/settings/auto-top-up", options);
        }
    }

    public static class Billing {
        private final Sendly client;

        public Billing(Sendly client) {
            this.client = client;
        }

        public JsonObject getBreakdown() throws SendlyException {
            return getBreakdown(null, null, null);
        }

        public JsonObject getBreakdown(String period, Integer page, Integer limit) throws SendlyException {
            Map<String, String> params = new HashMap<>();
            if (period != null && !period.isEmpty()) {
                params.put("period", period);
            }
            if (page != null) {
                params.put("page", String.valueOf(page));
            }
            if (limit != null) {
                params.put("limit", String.valueOf(limit));
            }
            return client.get("/enterprise/billing/workspace-breakdown", params.isEmpty() ? null : params);
        }
    }

    public static class Credits {
        private final Sendly client;

        public Credits(Sendly client) {
            this.client = client;
        }

        public JsonObject get() throws SendlyException {
            return client.get("/enterprise/credits", null);
        }

        public JsonObject deposit(int amount) throws SendlyException {
            return deposit(amount, null);
        }

        public JsonObject deposit(int amount, String description) throws SendlyException {
            if (amount <= 0) {
                throw new ValidationException("Amount must be a positive integer");
            }

            JsonObject body = new JsonObject();
            body.addProperty("amount", amount);
            if (description != null && !description.isEmpty()) {
                body.addProperty("description", description);
            }

            return client.post("/enterprise/credits/deposit", body);
        }
    }

    /**
     * Adds agents in one request. Preview: the account needs the feature
     * turned on, or the API answers 403 {@code feature_disabled}.
     */
    public static class Agents {
        private final Sendly client;

        public Agents(Sendly client) {
            this.client = client;
        }

        /**
         * Adds an agent: their workspace, a hosted opt-in page, a toll-free
         * number (bought, which costs money, unless {@code tollFreeNumber}
         * names the one already on the workspace's verification), the
         * toll-free verification, and optionally an invitation and an API key.
         * Runs in the background; read progress with {@link #get(String)}.
         * The same {@code externalId} always returns the same onboarding, and
         * restarts it from the failed step when it failed.
         *
         * @param options The body: externalId, name, business, and optionally
         *                tollFreeNumber, invite and apiKey
         * @return The onboarding
         * @throws SendlyException if the request fails
         */
        public JsonObject onboard(JsonObject options) throws SendlyException {
            return onboard(options, null);
        }

        /**
         * Same as {@link #onboard(JsonObject)}, sending your own
         * Idempotency-Key.
         *
         * @param options        The body
         * @param idempotencyKey 1-255 printable ASCII characters, or null
         * @return The onboarding
         * @throws SendlyException if the request fails
         */
        public JsonObject onboard(JsonObject options, String idempotencyKey) throws SendlyException {
            if (options == null) {
                throw new ValidationException("Onboarding options are required");
            }
            if (!options.has("externalId") || options.get("externalId").getAsString().trim().isEmpty()) {
                throw new ValidationException("externalId is required");
            }
            if (!options.has("name") || options.get("name").getAsString().trim().isEmpty()) {
                throw new ValidationException("name is required");
            }
            return client.post("/enterprise/agents", options, idempotencyKey);
        }

        /**
         * Reads an onboarding: each step's status and, for a failed step, the
         * exact error. The first read after the api_key step completes carries
         * the key's secret in {@code apiKey.key}.
         *
         * @param onboardingId The onboarding's id
         * @return The onboarding
         * @throws SendlyException if the request fails
         */
        public JsonObject get(String onboardingId) throws SendlyException {
            if (onboardingId == null || onboardingId.isEmpty()) {
                throw new ValidationException("Onboarding ID is required");
            }
            return client.get("/enterprise/agents/" + PathParams.encode(onboardingId), null);
        }
    }
}
