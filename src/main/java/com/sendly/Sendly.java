package com.sendly;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.sendly.exceptions.*;
import com.sendly.resources.Media;
import com.sendly.resources.Messages;
import com.sendly.resources.WebhooksResource;
import com.sendly.resources.AccountResource;
import com.sendly.resources.VerifyResource;
import com.sendly.resources.TemplatesResource;
import com.sendly.resources.CampaignsResource;
import com.sendly.resources.ContactsResource;
import com.sendly.resources.ConversationsResource;
import com.sendly.resources.LabelsResource;
import com.sendly.resources.DraftsResource;
import com.sendly.resources.RulesResource;
import com.sendly.resources.EnterpriseResource;
import com.sendly.resources.BusinessUpgradeResource;
import com.sendly.resources.NumbersResource;
import com.sendly.resources.TenDlcResource;
import com.sendly.resources.LinksResource;
import com.sendly.resources.WhatsAppResource;
import com.sendly.resources.RcsResource;
import com.sendly.resources.ShortCodesResource;
import com.sendly.resources.CallsResource;
import com.sendly.resources.VoiceResource;
import com.sendly.resources.EmbedResource;
import okhttp3.*;
import okio.BufferedSink;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * Sendly API Client
 * <p>
 * Official Java SDK for the Sendly SMS API.
 * </p>
 *
 * <pre>{@code
 * Sendly client = new Sendly("sk_live_v1_xxx");
 * Message message = client.messages().send("+15551234567", "Hello!");
 * }</pre>
 */
public class Sendly {
    public static final String VERSION = "4.8.0";
    public static final String DEFAULT_BASE_URL = "https://sendly.live/api/v1";
    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

    private static final Pattern PRINTABLE_ASCII_PATTERN = Pattern.compile("^[\\x20-\\x7E]+$");
    private static final int MAX_RATE_LIMIT_WAIT_SECONDS = 60;
    private static final Set<String> RETRYABLE_RATE_LIMIT_CODES = Set.of(
            "rate_limit_exceeded", "rate_limited", "too_many_concurrent_verifications", "provision_rate_limit");

    private final String apiKey;
    private final String baseUrl;
    private final OkHttpClient httpClient;
    private final Gson gson;
    private final int maxRetries;
    private String organizationId;
    private final Messages messages;
    private final Media media;
    private final WebhooksResource webhooks;
    private final AccountResource account;
    private final VerifyResource verify;
    private final TemplatesResource templates;
    private final CampaignsResource campaigns;
    private final ContactsResource contacts;
    private final ConversationsResource conversations;
    private final LabelsResource labels;
    private final DraftsResource drafts;
    private final RulesResource rules;
    private final EnterpriseResource enterprise;
    private final BusinessUpgradeResource businessUpgrade;
    private final NumbersResource numbers;
    private final TenDlcResource tenDlc;
    private final LinksResource links;
    private final WhatsAppResource whatsapp;
    private final RcsResource rcs;
    private final ShortCodesResource shortCodes;
    private final CallsResource calls;
    private final VoiceResource voice;
    private final EmbedResource embed;

    /**
     * Create a new Sendly client with default settings.
     *
     * @param apiKey Your Sendly API key
     */
    public Sendly(String apiKey) {
        this(apiKey, new Builder());
    }

    /**
     * Create a new Sendly client with custom configuration.
     *
     * @param apiKey  Your Sendly API key
     * @param builder Configuration builder
     */
    public Sendly(String apiKey, Builder builder) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new AuthenticationException("API key is required");
        }

        this.apiKey = apiKey;
        this.baseUrl = builder.baseUrl;
        this.maxRetries = builder.maxRetries;
        this.organizationId = builder.organizationId != null ? builder.organizationId : System.getenv("SENDLY_ORG_ID");

        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(builder.connectTimeout.toMillis(), TimeUnit.MILLISECONDS)
                .readTimeout(builder.readTimeout.toMillis(), TimeUnit.MILLISECONDS)
                .writeTimeout(builder.writeTimeout.toMillis(), TimeUnit.MILLISECONDS)
                .build();

        this.gson = new GsonBuilder()
                .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                .create();

        this.messages = new Messages(this);
        this.media = new Media(this);
        this.webhooks = new WebhooksResource(this);
        this.account = new AccountResource(this);
        this.verify = new VerifyResource(this);
        this.templates = new TemplatesResource(this);
        this.campaigns = new CampaignsResource(this);
        this.contacts = new ContactsResource(this);
        this.conversations = new ConversationsResource(this);
        this.labels = new LabelsResource(this);
        this.drafts = new DraftsResource(this);
        this.rules = new RulesResource(this);
        this.enterprise = new EnterpriseResource(this);
        this.businessUpgrade = new BusinessUpgradeResource(this);
        this.numbers = new NumbersResource(this);
        this.tenDlc = new TenDlcResource(this);
        this.links = new LinksResource(this);
        this.whatsapp = new WhatsAppResource(this);
        this.rcs = new RcsResource(this);
        this.shortCodes = new ShortCodesResource(this);
        this.calls = new CallsResource(this);
        this.voice = new VoiceResource(this);
        this.embed = new EmbedResource(this);
    }

    /**
     * Get the Messages resource.
     *
     * @return Messages resource
     */
    public Messages messages() {
        return messages;
    }

    /**
     * Get the Media resource.
     *
     * @return Media resource
     */
    public Media media() {
        return media;
    }

    /**
     * Get the Webhooks resource.
     *
     * @return Webhooks resource
     */
    public WebhooksResource webhooks() {
        return webhooks;
    }

    /**
     * Get the Account resource.
     *
     * @return Account resource
     */
    public AccountResource account() {
        return account;
    }

    /**
     * Get the Verify resource.
     *
     * @return Verify resource
     */
    public VerifyResource verify() {
        return verify;
    }

    /**
     * Get the Templates resource.
     *
     * @return Templates resource
     */
    public TemplatesResource templates() {
        return templates;
    }

    /**
     * Get the Campaigns resource.
     *
     * @return Campaigns resource
     */
    public CampaignsResource campaigns() {
        return campaigns;
    }

    /**
     * Get the Contacts resource.
     *
     * @return Contacts resource
     */
    public ContactsResource contacts() {
        return contacts;
    }

    /**
     * Get the Conversations resource.
     *
     * @return Conversations resource
     */
    public ConversationsResource conversations() {
        return conversations;
    }

    /**
     * Get the Labels resource.
     *
     * @return Labels resource
     */
    public LabelsResource labels() {
        return labels;
    }

    /**
     * Get the Drafts resource.
     *
     * @return Drafts resource
     */
    public DraftsResource drafts() {
        return drafts;
    }

    /**
     * Get the Rules resource.
     *
     * @return Rules resource
     */
    public RulesResource rules() {
        return rules;
    }

    /**
     * Get the Enterprise resource.
     *
     * @return Enterprise resource
     */
    public EnterpriseResource enterprise() {
        return enterprise;
    }

    /**
     * Get the Business Upgrade resource (entity-upgrade / fork-with-new-number).
     *
     * @return BusinessUpgrade resource
     */
    public BusinessUpgradeResource businessUpgrade() {
        return businessUpgrade;
    }

    /**
     * Get the Numbers resource (phone number discovery &amp; provisioning).
     *
     * @return Numbers resource
     */
    public NumbersResource numbers() {
        return numbers;
    }

    /**
     * Get the 10DLC resource (local-number texting registration).
     *
     * @return TenDlc resource
     */
    public TenDlcResource tenDlc() {
        return tenDlc;
    }

    /**
     * Get the Links resource (branded URL shortening).
     *
     * @return Links resource
     */
    public LinksResource links() {
        return links;
    }

    /**
     * Get the WhatsApp resource (connect senders, templates, 24h windows).
     *
     * @return WhatsApp resource
     */
    public WhatsAppResource whatsapp() {
        return whatsapp;
    }

    /**
     * Get the RCS resource (registration, agents, recipient capability).
     *
     * @return RCS resource
     */
    public RcsResource rcs() {
        return rcs;
    }

    /**
     * Get the Short Codes resource (apply for a US short code and track the
     * application).
     *
     * @return Short Codes resource
     */
    public ShortCodesResource shortCodes() {
        return shortCodes;
    }

    /**
     * Get the Calls resource (phone calls handled by your AI agents).
     *
     * <pre>{@code
     * Call call = client.calls().create(CreateCallRequest.builder()
     *     .to("+15555550123")
     *     .agentId("3c4d5e6f-7081-4293-a4b5-c6d7e8f90a1b")
     *     .build());
     * }</pre>
     *
     * @return Calls resource
     */
    public CallsResource calls() {
        return calls;
    }

    /**
     * Get the Voice resource (numbers, AI agents and voices for phone calls).
     *
     * <pre>{@code
     * VoiceAgent agent = client.voice().agents().create(CreateVoiceAgentRequest.builder()
     *     .name("Front desk")
     *     .greeting("Thanks for calling Acme, how can I help?")
     *     .build());
     * client.voice().numbers().update("+15555550188", UpdateVoiceNumberRequest.builder()
     *     .voiceEnabled(true)
     *     .voiceMode(VoiceMode.AGENT)
     *     .agentId(agent.getId())
     *     .build());
     * }</pre>
     *
     * @return Voice resource
     */
    public VoiceResource voice() {
        return voice;
    }

    /**
     * Get the Embed resource (Sendly components inside your own app).
     *
     * <pre>{@code
     * EmbedSession session = client.embed().createSession(CreateEmbedSessionRequest.builder()
     *     .component(EmbedSession.COMPONENT_INBOX)
     *     .allowedOrigin("https://crm.example.com")
     *     .build());
     * String iframeSrc = session.getUrls().get("inbox");
     * }</pre>
     *
     * @return Embed resource
     */
    public EmbedResource embed() {
        return embed;
    }

    /**
     * Make a typed request (generic method for resources).
     *
     * @param method HTTP method (GET, POST, PATCH, DELETE)
     * @param path   API endpoint path
     * @param body   Request body (can be null; a POST then sends {@code {}})
     * @param clazz  Response class type
     * @return Typed response object
     * @throws SendlyException if the request fails
     */
    public <T> T request(String method, String path, Object body, Class<T> clazz) throws SendlyException {
        JsonObject response;
        switch (method.toUpperCase()) {
            case "GET":
                response = get(path, null);
                break;
            case "POST":
                response = post(path, body);
                break;
            case "PUT":
                response = put(path, body);
                break;
            case "PATCH":
                response = patch(path, body);
                break;
            case "DELETE":
                response = delete(path);
                break;
            default:
                throw new SendlyException("Unsupported HTTP method: " + method);
        }
        if (clazz == Void.class) {
            return null;
        }
        return gson.fromJson(response, clazz);
    }

    /**
     * Make a GET request.
     * <p>
     * A response whose body is a JSON array is returned as
     * {@code {"data": [...]}}, and an empty body as an empty object.
     * </p>
     *
     * @param path   API endpoint path
     * @param params Query parameters
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject get(String path, Map<String, String> params) throws SendlyException {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(baseUrl + path).newBuilder();
        if (params != null) {
            params.forEach((key, value) -> {
                if (value != null) {
                    urlBuilder.addQueryParameter(key, value);
                }
            });
        }

        Request.Builder reqBuilder = new Request.Builder()
                .url(urlBuilder.build())
                .get()
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "sendly-java/" + VERSION);
        if (organizationId != null && !organizationId.isEmpty()) {
            reqBuilder.addHeader("X-Organization-Id", organizationId);
        }

        return executeWithRetry(reqBuilder.build());
    }

    /**
     * Make a POST request.
     * <p>
     * An idempotency key is generated automatically and reused across retry
     * attempts, so the server can recognize a retry of a request that already
     * reached it (see {@link #post(String, Object, String)}).
     * </p>
     *
     * @param path API endpoint path
     * @param body Request body
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject post(String path, Object body) throws SendlyException {
        return post(path, body, null);
    }

    /**
     * Make a POST request with an idempotency key.
     *
     * @param path           API endpoint path
     * @param body           Request body
     * @param idempotencyKey Idempotency key for this request (1-255 printable
     *                       ASCII characters). When null, a unique key is
     *                       generated automatically and reused across retry
     *                       attempts, so on endpoints with idempotency support
     *                       the server can recognize a retry of a request that
     *                       already reached it and return the original result
     *                       instead of executing again. Supply your own key to
     *                       extend that protection across process restarts.
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject post(String path, Object body, String idempotencyKey) throws SendlyException {
        return post(path, body, idempotencyKey, true);
    }

    /**
     * Make a POST request with an idempotency key and control over key
     * auto-generation.
     *
     * @param path               API endpoint path
     * @param body               Request body
     * @param idempotencyKey     Caller-supplied idempotency key (may be null)
     * @param autoIdempotencyKey Set to false to skip auto-generating an
     *                           idempotency key. Used for the batch endpoint,
     *                           where the server dedupes header-less retries by
     *                           request content and an auto key would bypass
     *                           that net. A caller-supplied idempotencyKey is
     *                           always sent regardless.
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject post(String path, Object body, String idempotencyKey, boolean autoIdempotencyKey) throws SendlyException {
        return post(path, body, idempotencyKey, autoIdempotencyKey, true);
    }

    /**
     * Make a POST request with control over key auto-generation and retries.
     *
     * @param path               API endpoint path
     * @param body               Request body
     * @param idempotencyKey     Caller-supplied idempotency key (may be null)
     * @param autoIdempotencyKey Set to false to skip auto-generating an
     *                           idempotency key
     * @param retryErrors        Set to false for a request that must not be
     *                           repeated automatically: only a 429 rate limit
     *                           is retried, and a 5xx, any other 4xx or a
     *                           network error is thrown on the first attempt
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject post(String path, Object body, String idempotencyKey, boolean autoIdempotencyKey,
                           boolean retryErrors) throws SendlyException {
        String callerKey = normalizeIdempotencyKey(idempotencyKey);
        String key = callerKey != null ? callerKey
                : autoIdempotencyKey ? generateIdempotencyKey() : null;

        String json = body == null ? "{}" : gson.toJson(body);
        RequestBody requestBody = RequestBody.create(json, MediaType.parse("application/json"));

        Request.Builder reqBuilder = new Request.Builder()
                .url(baseUrl + path)
                .post(retryErrors ? requestBody : oneShot(requestBody))
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "sendly-java/" + VERSION);
        if (key != null) {
            reqBuilder.addHeader("Idempotency-Key", key);
        }
        if (organizationId != null && !organizationId.isEmpty()) {
            reqBuilder.addHeader("X-Organization-Id", organizationId);
        }

        return executeWithRetry(reqBuilder.build(), retryErrors);
    }

    /**
     * Make a PUT request.
     *
     * @param path API endpoint path
     * @param body Request body
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject put(String path, Object body) throws SendlyException {
        return put(path, body, null);
    }

    /**
     * Make a PUT request with a caller-supplied idempotency key.
     * <p>
     * Unlike {@link #post(String, Object)}, no key is generated automatically
     * for PUT; the header is sent only when {@code idempotencyKey} is given.
     * </p>
     *
     * @param path           API endpoint path
     * @param body           Request body
     * @param idempotencyKey Idempotency key for this request (1-255 printable
     *                       ASCII characters), or null to send none
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject put(String path, Object body, String idempotencyKey) throws SendlyException {
        String key = normalizeIdempotencyKey(idempotencyKey);
        String json = gson.toJson(body);
        RequestBody requestBody = RequestBody.create(json, MediaType.parse("application/json"));

        Request.Builder reqBuilder = new Request.Builder()
                .url(baseUrl + path)
                .put(requestBody)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "sendly-java/" + VERSION);
        if (key != null) {
            reqBuilder.addHeader("Idempotency-Key", key);
        }
        if (organizationId != null && !organizationId.isEmpty()) {
            reqBuilder.addHeader("X-Organization-Id", organizationId);
        }

        return executeWithRetry(reqBuilder.build());
    }

    /**
     * Make a multipart POST request.
     *
     * @param path        API endpoint path
     * @param requestBody OkHttp RequestBody (multipart)
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject postMultipart(String path, RequestBody requestBody) throws SendlyException {
        return postMultipart(path, requestBody, true);
    }

    /**
     * Make a multipart POST request with control over retries.
     *
     * @param path        API endpoint path
     * @param requestBody OkHttp RequestBody (multipart)
     * @param retryErrors Set to false for a request that must not be repeated
     *                    automatically: only a 429 rate limit is retried, and
     *                    a 5xx, any other 4xx or a network error is thrown on
     *                    the first attempt
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject postMultipart(String path, RequestBody requestBody, boolean retryErrors) throws SendlyException {
        Request.Builder reqBuilder = new Request.Builder()
                .url(baseUrl + path)
                .post(retryErrors ? requestBody : oneShot(requestBody))
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "sendly-java/" + VERSION)
                .addHeader("Idempotency-Key", generateIdempotencyKey());
        if (organizationId != null && !organizationId.isEmpty()) {
            reqBuilder.addHeader("X-Organization-Id", organizationId);
        }

        return executeWithRetry(reqBuilder.build(), retryErrors);
    }

    /**
     * Make a PATCH request.
     *
     * @param path API endpoint path
     * @param body Request body
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject patch(String path, Object body) throws SendlyException {
        return patch(path, body, null);
    }

    /**
     * Make a PATCH request with a caller-supplied idempotency key.
     * <p>
     * Unlike {@link #post(String, Object)}, no key is generated automatically
     * for PATCH; the header is sent only when {@code idempotencyKey} is given.
     * </p>
     *
     * @param path           API endpoint path
     * @param body           Request body
     * @param idempotencyKey Idempotency key for this request (1-255 printable
     *                       ASCII characters), or null to send none
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject patch(String path, Object body, String idempotencyKey) throws SendlyException {
        String key = normalizeIdempotencyKey(idempotencyKey);
        String json = gson.toJson(body);
        RequestBody requestBody = RequestBody.create(json, MediaType.parse("application/json"));

        Request.Builder reqBuilder = new Request.Builder()
                .url(baseUrl + path)
                .patch(requestBody)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "sendly-java/" + VERSION);
        if (key != null) {
            reqBuilder.addHeader("Idempotency-Key", key);
        }
        if (organizationId != null && !organizationId.isEmpty()) {
            reqBuilder.addHeader("X-Organization-Id", organizationId);
        }

        return executeWithRetry(reqBuilder.build());
    }

    /**
     * Make a DELETE request.
     *
     * @param path API endpoint path
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject delete(String path) throws SendlyException {
        return delete(path, null);
    }

    /**
     * Make a DELETE request with a caller-supplied idempotency key.
     * <p>
     * Unlike {@link #post(String, Object)}, no key is generated automatically
     * for DELETE; the header is sent only when {@code idempotencyKey} is given.
     * </p>
     *
     * @param path           API endpoint path
     * @param idempotencyKey Idempotency key for this request (1-255 printable
     *                       ASCII characters), or null to send none
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject delete(String path, String idempotencyKey) throws SendlyException {
        String key = normalizeIdempotencyKey(idempotencyKey);
        Request.Builder reqBuilder = new Request.Builder()
                .url(baseUrl + path)
                .delete()
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "sendly-java/" + VERSION);
        if (key != null) {
            reqBuilder.addHeader("Idempotency-Key", key);
        }
        if (organizationId != null && !organizationId.isEmpty()) {
            reqBuilder.addHeader("X-Organization-Id", organizationId);
        }

        return executeWithRetry(reqBuilder.build());
    }

    /**
     * Resolve an unversioned path (e.g. {@code /api/links}) against the API
     * origin derived from the configured base URL. The base URL is the versioned
     * {@code /api/v1} base; some endpoints (URL shortening) hang off the bare
     * origin instead.
     */
    private HttpUrl unversionedUrl(String path) {
        HttpUrl base = HttpUrl.parse(baseUrl);
        HttpUrl resolved = base != null ? base.resolve(path) : HttpUrl.parse(baseUrl + path);
        if (resolved == null) {
            throw new IllegalArgumentException("Unable to resolve unversioned URL for path: " + path);
        }
        return resolved;
    }

    /**
     * Make a GET request to an unversioned endpoint at the API origin.
     *
     * @param path   Origin-relative path (e.g. "/api/links")
     * @param params Query parameters
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject getUnversioned(String path, Map<String, String> params) throws SendlyException {
        HttpUrl.Builder urlBuilder = unversionedUrl(path).newBuilder();
        if (params != null) {
            params.forEach((key, value) -> {
                if (value != null) {
                    urlBuilder.addQueryParameter(key, value);
                }
            });
        }

        Request.Builder reqBuilder = new Request.Builder()
                .url(urlBuilder.build())
                .get()
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "sendly-java/" + VERSION);
        if (organizationId != null && !organizationId.isEmpty()) {
            reqBuilder.addHeader("X-Organization-Id", organizationId);
        }

        return executeWithRetry(reqBuilder.build());
    }

    /**
     * Make a POST request to an unversioned endpoint at the API origin.
     *
     * @param path Origin-relative path (e.g. "/api/links")
     * @param body Request body
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject postUnversioned(String path, Object body) throws SendlyException {
        String json = body == null ? "{}" : gson.toJson(body);
        RequestBody requestBody = RequestBody.create(json, MediaType.parse("application/json"));

        Request.Builder reqBuilder = new Request.Builder()
                .url(unversionedUrl(path))
                .post(requestBody)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "sendly-java/" + VERSION)
                .addHeader("Idempotency-Key", generateIdempotencyKey());
        if (organizationId != null && !organizationId.isEmpty()) {
            reqBuilder.addHeader("X-Organization-Id", organizationId);
        }

        return executeWithRetry(reqBuilder.build());
    }

    /**
     * Make a PATCH request to an unversioned endpoint at the API origin.
     *
     * @param path Origin-relative path (e.g. "/api/links/{code}")
     * @param body Request body
     * @return Response as JsonObject
     * @throws SendlyException if the request fails
     */
    public JsonObject patchUnversioned(String path, Object body) throws SendlyException {
        String json = gson.toJson(body);
        RequestBody requestBody = RequestBody.create(json, MediaType.parse("application/json"));

        Request.Builder reqBuilder = new Request.Builder()
                .url(unversionedUrl(path))
                .patch(requestBody)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "sendly-java/" + VERSION);
        if (organizationId != null && !organizationId.isEmpty()) {
            reqBuilder.addHeader("X-Organization-Id", organizationId);
        }

        return executeWithRetry(reqBuilder.build());
    }

    /**
     * Execute request with retries.
     */
    private JsonObject executeWithRetry(Request request) throws SendlyException {
        return executeWithRetry(request, true);
    }

    private JsonObject executeWithRetry(Request request, boolean retryErrors) throws SendlyException {
        SendlyException lastException = null;
        boolean waitedOut = false;

        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            if (attempt > 0 && !waitedOut) {
                try {
                    long delay = (long) Math.pow(2, attempt - 1) * 1000;
                    Thread.sleep(delay);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new NetworkException("Request interrupted");
                }
            }
            waitedOut = false;

            try {
                return execute(request);
            } catch (AuthenticationException | ValidationException |
                     NotFoundException | InsufficientCreditsException e) {
                throw e; // Don't retry these
            } catch (RateLimitException e) {
                if (attempt == maxRetries || !isRetryable(e)) {
                    throw e;
                }
                if (e.getRetryAfter() > 0) {
                    try {
                        Thread.sleep(e.getRetryAfter() * 1000L);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new NetworkException("Request interrupted");
                    }
                    waitedOut = true;
                }
                lastException = e;
            } catch (SendlyException e) {
                int status = e.getStatusCode();
                if (!retryErrors
                        || status >= 200 && status < 300
                        || status >= 400 && status < 500 && (status != 408 || e.getResponseBody() == null)
                        || e.getApiErrorCode() != null && e.getApiErrorCode().endsWith("_send_unconfirmed")) {
                    throw e;
                }
                lastException = e;
            }
        }

        throw lastException != null ? lastException : new SendlyException("Request failed after retries");
    }

    /**
     * Generate an idempotency key for a logical request. Reused across retry
     * attempts so the server can recognize a retry of a timed-out POST that
     * actually reached it.
     */
    private static String generateIdempotencyKey() {
        return "sendly-java-retry-" + UUID.randomUUID();
    }

    private static RequestBody oneShot(RequestBody body) {
        return new RequestBody() {
            @Override
            public MediaType contentType() {
                return body.contentType();
            }

            @Override
            public long contentLength() throws IOException {
                return body.contentLength();
            }

            @Override
            public void writeTo(BufferedSink sink) throws IOException {
                body.writeTo(sink);
            }

            @Override
            public boolean isOneShot() {
                return true;
            }
        };
    }

    /**
     * Validate and normalize a caller-supplied idempotency key. Empty and
     * whitespace-only values are treated as absent (auto-generation still
     * applies); invalid values fail fast instead of surfacing later as a
     * retried network error.
     */
    private static String normalizeIdempotencyKey(String key) {
        if (key == null) {
            return null;
        }
        String trimmed = key.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > 255 || !PRINTABLE_ASCII_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Idempotency key must be 1-255 printable ASCII characters");
        }
        return trimmed;
    }

    /**
     * Execute a single request.
     */
    private JsonObject execute(Request request) throws SendlyException {
        try (Response response = httpClient.newCall(request).execute()) {
            String body = response.body() != null ? response.body().string() : "";

            if (response.isSuccessful()) {
                try {
                    return objectOf(JsonParser.parseString(body));
                } catch (JsonParseException | IllegalStateException e) {
                    throw new SendlyException("Invalid JSON response from API", response.code());
                }
            }

            JsonObject parsed = errorObjectOf(body);
            JsonObject error = parsed != null ? parsed : new JsonObject();
            String message = parsed == null
                    ? "HTTP " + response.code() + ": " + snippetOf(body)
                    : errorMessageOf(error, response.code());

            SendlyException mapped = switch (response.code()) {
                case 401 -> new AuthenticationException(message);
                case 402 -> new InsufficientCreditsException(message);
                case 404 -> new NotFoundException(message);
                case 429 -> new RateLimitException(message, retryAfterOf(response, error), apiErrorCodeOf(error));
                case 400, 422 -> new ValidationException(message, response.code());
                default -> new SendlyException(message, response.code());
            };
            throw mapped.withApiError(apiErrorCodeOf(error), fieldErrorsOf(error)).withResponseBody(parsed);
        } catch (IOException e) {
            throw new NetworkException("Request failed: " + e.getMessage());
        }
    }

    private static boolean isRetryable(RateLimitException e) {
        String code = e.getApiErrorCode();
        boolean transientCode = code == null || RETRYABLE_RATE_LIMIT_CODES.contains(code);
        return transientCode && e.getRetryAfter() <= MAX_RATE_LIMIT_WAIT_SECONDS;
    }

    private static int retryAfterOf(Response response, JsonObject error) {
        String header = response.header("Retry-After");
        if (header != null) {
            try {
                return Math.max(0, Integer.parseInt(header.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        JsonElement body = error.get("retryAfter");
        if (body != null && body.isJsonPrimitive()) {
            try {
                return Math.max(0, (int) Math.ceil(body.getAsDouble()));
            } catch (NumberFormatException ignored) {
            }
        }
        return 0;
    }

    private static JsonObject errorObjectOf(String body) {
        if (body.trim().isEmpty()) {
            return new JsonObject();
        }
        try {
            JsonElement element = JsonParser.parseString(body);
            return element.isJsonObject() ? element.getAsJsonObject() : null;
        } catch (JsonParseException e) {
            return null;
        }
    }

    private static String errorMessageOf(JsonObject error, int status) {
        for (String key : new String[] {"message", "error"}) {
            JsonElement value = error.get(key);
            if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
                    && !value.getAsString().isEmpty()) {
                return value.getAsString();
            }
        }
        return "HTTP " + status;
    }

    private static String snippetOf(String body) {
        String collapsed = body.replaceAll("\\s+", " ").trim();
        return collapsed.length() > 200 ? collapsed.substring(0, 200) + "..." : collapsed;
    }

    private static JsonObject objectOf(JsonElement element) {
        if (element.isJsonObject()) {
            return element.getAsJsonObject();
        }
        if (element.isJsonNull()) {
            return new JsonObject();
        }
        if (element.isJsonArray()) {
            JsonObject wrapped = new JsonObject();
            wrapped.add("data", element);
            return wrapped;
        }
        throw new JsonSyntaxException("Expected a JSON object or array but was " + element);
    }

    private static String apiErrorCodeOf(JsonObject error) {
        JsonElement code = error.get("error");
        return code != null && code.isJsonPrimitive() ? code.getAsString() : null;
    }

    private static List<SendlyException.FieldError> fieldErrorsOf(JsonObject error) {
        JsonElement errors = error.get("errors");
        if (errors == null || !errors.isJsonArray()) {
            return null;
        }
        List<SendlyException.FieldError> out = new ArrayList<>();
        for (JsonElement e : errors.getAsJsonArray()) {
            if (!e.isJsonObject()) {
                continue;
            }
            JsonObject o = e.getAsJsonObject();
            String path = o.has("path") && !o.get("path").isJsonNull() ? o.get("path").getAsString() : null;
            String msg = o.has("message") && !o.get("message").isJsonNull() ? o.get("message").getAsString() : null;
            out.add(new SendlyException.FieldError(path, msg));
        }
        return out;
    }

    /**
     * Get the Gson instance.
     */
    public void setOrganizationId(String id) {
        this.organizationId = id;
    }

    public Gson getGson() {
        return gson;
    }

    /**
     * Builder for Sendly client configuration.
     */
    public static class Builder {
        private String baseUrl = DEFAULT_BASE_URL;
        private Duration connectTimeout = Duration.ofSeconds(10);
        private Duration readTimeout = DEFAULT_TIMEOUT;
        private Duration writeTimeout = DEFAULT_TIMEOUT;
        private int maxRetries = 3;
        private String organizationId;

        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder connectTimeout(Duration timeout) {
            this.connectTimeout = timeout;
            return this;
        }

        public Builder readTimeout(Duration timeout) {
            this.readTimeout = timeout;
            return this;
        }

        public Builder writeTimeout(Duration timeout) {
            this.writeTimeout = timeout;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.readTimeout = timeout;
            this.writeTimeout = timeout;
            return this;
        }

        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        public Builder organizationId(String id) {
            this.organizationId = id;
            return this;
        }
    }
}
