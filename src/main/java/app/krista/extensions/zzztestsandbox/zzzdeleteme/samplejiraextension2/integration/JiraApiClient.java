package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.integration;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.SampleJiraextension2Attributes;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * HTTP client for the Jira Cloud REST API v3. One shared, pooled {@link OkHttpClient}; auth and retry
 * are interceptors; one {@code execute()} path maps non-2xx responses to a typed exception.
 *
 * DI: an HK2 {@code @Service} that injects the {@code @Service} attributes bean, so every Area shares
 * one client built from the current invoker's credentials.
 */
@Service
public class JiraApiClient {

    private static final Logger LOG = LoggerFactory.getLogger(JiraApiClient.class);

    private static final int CONNECT_TIMEOUT_SECONDS = 15;
    private static final int READ_TIMEOUT_SECONDS = 30;
    private static final int WRITE_TIMEOUT_SECONDS = 30;

    private final SampleJiraextension2Attributes attributes;
    private final OkHttpClient http;

    @Inject
    public JiraApiClient(SampleJiraextension2Attributes attributes) {
        this(attributes, defaultHttpClient(attributes));
    }

    /** Package-visible — lets tests inject an {@link OkHttpClient} pointed at a MockWebServer. */
    JiraApiClient(SampleJiraextension2Attributes attributes, OkHttpClient http) {
        this.attributes = attributes;
        this.http = http;
    }

    private static OkHttpClient defaultHttpClient(SampleJiraextension2Attributes attributes) {
        return new OkHttpClient.Builder()
                .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .addInterceptor(authInterceptor(attributes))
                .addInterceptor(new RetryInterceptor())
                .build();
    }

    private static Interceptor authInterceptor(SampleJiraextension2Attributes attributes) {
        return chain -> {
            Request request = chain.request().newBuilder()
                    .header("Authorization", attributes.getBasicAuthHeader())
                    .header("Accept", "application/json")
                    .build();
            LOG.debug("Jira API {} {}", request.method(), request.url());
            return chain.proceed(request);
        };
    }

    /** {@code GET /issue/{issueIdOrKey}} — optionally scoped by {@code fields}/{@code expand}. */
    public JsonObject getIssue(String issueIdOrKey, String fields, String expand) throws IOException {
        HttpUrl.Builder urlBuilder = HttpUrl.get(attributes.getBaseUrl() + "/issue/" + issueIdOrKey).newBuilder();
        if (fields != null && !fields.isBlank()) {
            urlBuilder.addQueryParameter("fields", fields);
        }
        if (expand != null && !expand.isBlank()) {
            urlBuilder.addQueryParameter("expand", expand);
        }
        Request request = new Request.Builder().url(urlBuilder.build()).get().build();
        return parseObject(execute(request));
    }

    /** {@code GET /myself} — the cheapest authenticated call; used by Test Connection / Health Check. */
    public JsonObject getMyself() throws IOException {
        Request request = new Request.Builder().url(attributes.getBaseUrl() + "/myself").get().build();
        return parseObject(execute(request));
    }

    // ---- the single execute + parse + error-mapping path ----
    private Response execute(Request request) throws IOException {
        Response response = http.newCall(request).execute();
        if (!response.isSuccessful()) {
            handleErrorResponse(response);
        }
        return response;
    }

    private JsonObject parseObject(Response response) throws IOException {
        try (Response r = response) {
            String body = r.body() != null ? r.body().string() : "{}";
            return JsonParser.parseString(body.isBlank() ? "{}" : body).getAsJsonObject();
        }
    }

    /** Single status -> typed exception mapping point. */
    private void handleErrorResponse(Response response) throws IOException {
        int code = response.code();
        String body = response.body() != null ? response.body().string() : "";
        String apiMessage = extractMessage(body);
        LOG.error("Jira API error: {} {} -> HTTP {} | message='{}'",
                response.request().method(), response.request().url(), code, apiMessage);
        response.close();
        switch (code) {
            case 401:
            case 403:
                throw new SecurityException(withDetail(
                        "Jira rejected the credentials. Verify the Account Email and API Token on the Setup tab.", apiMessage));
            case 404:
                throw new IllegalArgumentException(withDetail(
                        "No Jira issue was found for the given key/id.", apiMessage));
            case 400:
                throw new IllegalArgumentException(withDetail(
                        "Jira rejected the request. Check the Issue Key/Id and any Fields/Expand values.", apiMessage));
            case 429:
                throw new IOException("Jira rate-limited this request. Retry after a short delay.");
            default:
                throw new IOException("Jira API error (" + code + "): " + apiMessage);
        }
    }

    private static String withDetail(String friendly, String apiMessage) {
        return (apiMessage == null || apiMessage.isBlank()) ? friendly : friendly + " (" + apiMessage + ")";
    }

    private static String extractMessage(String body) {
        try {
            JsonObject o = JsonParser.parseString(body).getAsJsonObject();
            if (o.has("errorMessages") && o.get("errorMessages").isJsonArray() && !o.getAsJsonArray("errorMessages").isEmpty()) {
                return o.getAsJsonArray("errorMessages").get(0).getAsString();
            }
            if (o.has("message")) {
                return o.get("message").getAsString();
            }
        } catch (Exception ignored) {
            // vendor body wasn't JSON (or wasn't the expected shape) — fall through to the raw body below
        }
        return body.length() > 200 ? body.substring(0, 200) : body;
    }
}
