package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SampleJiraextension2AttributesTest {

    @Test
    void normalizesTrailingSlashOnHostUrlAndBuildsBaseUrl() {
        SampleJiraextension2Attributes attrs = new SampleJiraextension2Attributes(Map.of(
                SampleJiraextension2Attributes.HOST_URL, "https://example.atlassian.net/",
                SampleJiraextension2Attributes.EMAIL, "user@example.com",
                SampleJiraextension2Attributes.API_TOKEN, "test-token"));

        assertEquals("https://example.atlassian.net", attrs.getHostUrl());
        assertEquals("https://example.atlassian.net/rest/api/3", attrs.getBaseUrl());
    }

    @Test
    void buildsBasicAuthHeaderFromEmailAndToken() {
        SampleJiraextension2Attributes attrs = new SampleJiraextension2Attributes(Map.of(
                SampleJiraextension2Attributes.HOST_URL, "https://example.atlassian.net",
                SampleJiraextension2Attributes.EMAIL, "user@example.com",
                SampleJiraextension2Attributes.API_TOKEN, "test-token"));

        String expected = "Basic " + java.util.Base64.getEncoder()
                .encodeToString("user@example.com:test-token".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        assertEquals(expected, attrs.getBasicAuthHeader());
    }

    @Test
    void validateThrowsOnBlankHostUrl() {
        SampleJiraextension2Attributes attrs = new SampleJiraextension2Attributes(Map.of(
                SampleJiraextension2Attributes.EMAIL, "user@example.com",
                SampleJiraextension2Attributes.API_TOKEN, "test-token"));

        assertThrows(IllegalArgumentException.class, attrs::validate);
    }

    @Test
    void validateThrowsWhenHostUrlIsNotHttps() {
        SampleJiraextension2Attributes attrs = new SampleJiraextension2Attributes(Map.of(
                SampleJiraextension2Attributes.HOST_URL, "http://example.atlassian.net",
                SampleJiraextension2Attributes.EMAIL, "user@example.com",
                SampleJiraextension2Attributes.API_TOKEN, "test-token"));

        assertThrows(IllegalArgumentException.class, attrs::validate);
    }

    @Test
    void validateThrowsOnBlankApiToken() {
        SampleJiraextension2Attributes attrs = new SampleJiraextension2Attributes(Map.of(
                SampleJiraextension2Attributes.HOST_URL, "https://example.atlassian.net",
                SampleJiraextension2Attributes.EMAIL, "user@example.com"));

        assertThrows(IllegalArgumentException.class, attrs::validate);
    }

    @Test
    void validatePassesWithAllFieldsPresent() {
        SampleJiraextension2Attributes attrs = new SampleJiraextension2Attributes(Map.of(
                SampleJiraextension2Attributes.HOST_URL, "https://example.atlassian.net",
                SampleJiraextension2Attributes.EMAIL, "user@example.com",
                SampleJiraextension2Attributes.API_TOKEN, "test-token"));

        attrs.validate(); // must not throw
    }
}
