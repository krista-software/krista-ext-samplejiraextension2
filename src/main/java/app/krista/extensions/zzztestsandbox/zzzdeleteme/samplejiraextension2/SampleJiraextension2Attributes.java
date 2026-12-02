package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2;

import app.krista.extension.executor.Invoker;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/**
 * Connection configuration for Jira Cloud API-token (Basic) authentication.
 *
 * HK2 {@code @Service} so it can be injected into the HTTP client and the Areas. The three key
 * constants are referenced by the class-level {@code @Field.Text(value = ...)} declarations on
 * {@link SampleJiraextension2Extension}. Keep the key strings stable — they are the saved-
 * configuration contract.
 */
@Service
public class SampleJiraextension2Attributes {

    private static final Logger LOGGER = LoggerFactory.getLogger(SampleJiraextension2Attributes.class);

    public static final String HOST_URL = "Jira Site URL";
    public static final String EMAIL = "Account Email";
    public static final String API_TOKEN = "API Token";

    private String hostUrl;
    private String email;
    private String apiToken;

    @Inject
    public SampleJiraextension2Attributes(Invoker invoker) {
        this(invoker.getAttributes());
    }

    public SampleJiraextension2Attributes(Map<String, Object> attributes) {
        update(attributes);
    }

    public static SampleJiraextension2Attributes create(Invoker invoker, Map<String, Object> attributes) {
        SampleJiraextension2Attributes result = new SampleJiraextension2Attributes(invoker);
        result.update(attributes);
        return result;
    }

    public void update(Map<String, Object> attributes) {
        this.hostUrl = normalizeHostUrl(getString(attributes, HOST_URL, ""));
        this.email = getString(attributes, EMAIL, "").trim();
        this.apiToken = getString(attributes, API_TOKEN, "").trim();
        LOGGER.info("SampleJiraextension2 attributes updated - Jira Site URL: {}", hostUrl);
    }

    /** Fail-fast validation: field + reason + example, per the business-logic validation convention. */
    public void validate() {
        if (hostUrl == null || hostUrl.isBlank()) {
            throw new IllegalArgumentException(
                    HOST_URL + " is required. Enter your Jira site address, e.g. https://your-domain.atlassian.net.");
        }
        if (!hostUrl.startsWith("https://")) {
            throw new IllegalArgumentException(
                    HOST_URL + " must start with https://. Example: https://your-domain.atlassian.net.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    EMAIL + " is required. Enter the email address of the Atlassian account the API token belongs to.");
        }
        if (apiToken == null || apiToken.isBlank()) {
            throw new IllegalArgumentException(
                    API_TOKEN + " is required. Generate one at https://id.atlassian.com/manage-profile/security/api-tokens.");
        }
    }

    /** {@code https://your-domain.atlassian.net/rest/api/3} — the Jira REST v3 base URL for this site. */
    public String getBaseUrl() {
        return hostUrl + "/rest/api/3";
    }

    /** {@code Basic base64(email:apiToken)} — ready to use as the Authorization header value. */
    public String getBasicAuthHeader() {
        String credentials = email + ":" + apiToken;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    public String getHostUrl() { return hostUrl; }
    public String getEmail() { return email; }
    public String getApiToken() { return apiToken; }

    private static String normalizeHostUrl(String raw) {
        String trimmed = raw == null ? "" : raw.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static String getString(Map<String, Object> attributes, String key, String defaultValue) {
        Object value = attributes == null ? null : attributes.get(key);
        return value != null ? value.toString() : defaultValue;
    }
}
