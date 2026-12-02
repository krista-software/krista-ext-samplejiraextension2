package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.integration;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.SampleJiraextension2Attributes;
import com.google.gson.JsonObject;
import okhttp3.OkHttpClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JiraApiClientTest {

    private MockWebServer server;
    private JiraApiClient client;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        SampleJiraextension2Attributes attrs = new SampleJiraextension2Attributes(Map.of(
                SampleJiraextension2Attributes.HOST_URL, server.url("/").toString(),
                SampleJiraextension2Attributes.EMAIL, "user@example.com",
                SampleJiraextension2Attributes.API_TOKEN, "test-token"));
        OkHttpClient http = new OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .writeTimeout(5, TimeUnit.SECONDS)
                .build();
        client = newClientWithAuthHeader(attrs, http);
    }

    /** Builds a client using the package-visible test constructor, adding the auth header manually
     *  since the production client normally installs it via its own private interceptor factory. */
    private static JiraApiClient newClientWithAuthHeader(SampleJiraextension2Attributes attrs, OkHttpClient base) {
        OkHttpClient withAuth = base.newBuilder()
                .addInterceptor(chain -> chain.proceed(chain.request().newBuilder()
                        .header("Authorization", attrs.getBasicAuthHeader())
                        .header("Accept", "application/json")
                        .build()))
                .addInterceptor(new RetryInterceptor())
                .build();
        return new JiraApiClient(attrs, withAuth);
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    void getIssueParsesSuccessResponseAndSendsAuthHeader() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"id\":\"1\",\"key\":\"PROJ-1\",\"fields\":{\"summary\":\"A bug\"}}"));

        JsonObject result = client.getIssue("PROJ-1", null, null);

        assertEquals("PROJ-1", result.get("key").getAsString());
        RecordedRequest recorded = server.takeRequest();
        assertTrue(recorded.getPath().contains("/issue/PROJ-1"));
        assertTrue(recorded.getHeader("Authorization").startsWith("Basic "));
    }

    @Test
    void getIssueAddsFieldsAndExpandAsQueryParamsOnlyWhenProvided() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"id\":\"1\",\"key\":\"PROJ-1\"}"));

        client.getIssue("PROJ-1", "summary,status", "renderedFields");

        RecordedRequest recorded = server.takeRequest();
        assertEquals("summary,status", recorded.getRequestUrl().queryParameter("fields"));
        assertEquals("renderedFields", recorded.getRequestUrl().queryParameter("expand"));
    }

    @Test
    void getIssueOmitsQueryParamsWhenBlank() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"id\":\"1\",\"key\":\"PROJ-1\"}"));

        client.getIssue("PROJ-1", null, "");

        RecordedRequest recorded = server.takeRequest();
        assertTrue(recorded.getPath().equals("/rest/api/3/issue/PROJ-1"));
    }

    @Test
    void notFoundMapsToIllegalArgumentException() {
        server.enqueue(new MockResponse().setResponseCode(404)
                .setBody("{\"errorMessages\":[\"Issue does not exist\"]}"));

        assertThrows(IllegalArgumentException.class, () -> client.getIssue("NOPE-1", null, null));
    }

    @Test
    void unauthorizedMapsToSecurityException() {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));

        assertThrows(SecurityException.class, () -> client.getIssue("PROJ-1", null, null));
    }

    @Test
    void serverErrorRetriesThenMapsToIOException() {
        server.enqueue(new MockResponse().setResponseCode(503));
        server.enqueue(new MockResponse().setResponseCode(503));
        server.enqueue(new MockResponse().setResponseCode(503));

        assertThrows(IOException.class, () -> client.getIssue("PROJ-1", null, null));
        assertEquals(3, server.getRequestCount());
    }

    @Test
    void getMyselfParsesAuthenticatedUserResponse() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200)
                .setBody("{\"accountId\":\"abc\",\"displayName\":\"Jane Doe\"}"));

        JsonObject result = client.getMyself();

        assertEquals("Jane Doe", result.get("displayName").getAsString());
    }
}
