package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.catalog.entities.Issue;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IssueTransformerTest {

    @Test
    void nullInputProducesNullOutput() {
        assertNull(IssueTransformer.transform(null));
    }

    @Test
    void mapsFullJiraV3ResponseToEveryEntityField() {
        String json = "{"
                + "\"id\":\"10001\",\"key\":\"PROJ-123\",\"self\":\"https://example.atlassian.net/rest/api/3/issue/10001\","
                + "\"fields\":{"
                + "  \"summary\":\"Fix the login bug\","
                + "  \"description\":{\"type\":\"doc\",\"content\":[{\"type\":\"paragraph\",\"content\":["
                + "       {\"type\":\"text\",\"text\":\"Users\"},{\"type\":\"text\",\"text\":\"can't log in.\"}]}]},"
                + "  \"issuetype\":{\"name\":\"Bug\"},"
                + "  \"status\":{\"name\":\"In Progress\",\"statusCategory\":{\"name\":\"In Progress\"}},"
                + "  \"priority\":{\"name\":\"High\"},"
                + "  \"assignee\":{\"displayName\":\"Jane Doe\",\"emailAddress\":\"jane@example.com\"},"
                + "  \"reporter\":{\"displayName\":\"John Roe\",\"emailAddress\":\"john@example.com\"},"
                + "  \"project\":{\"key\":\"PROJ\",\"name\":\"Project Phoenix\"},"
                + "  \"created\":\"2024-01-15T09:30:00.000+0000\","
                + "  \"updated\":\"2024-02-20T14:45:00.000+0000\","
                + "  \"labels\":[\"backend\",\"urgent\"]"
                + "}}";
        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();

        Issue issue = IssueTransformer.transform(obj);

        assertEquals("10001", issue.id);
        assertEquals("PROJ-123", issue.key);
        assertEquals("https://example.atlassian.net/rest/api/3/issue/10001", issue.self);
        assertEquals("Fix the login bug", issue.summary);
        assertEquals("Users can't log in.", issue.description);
        assertEquals("Bug", issue.issueType);
        assertEquals("In Progress", issue.statusName);
        assertEquals("In Progress", issue.statusCategory);
        assertEquals("High", issue.priority);
        assertEquals("Jane Doe", issue.assigneeDisplayName);
        assertEquals("jane@example.com", issue.assigneeEmail);
        assertEquals("John Roe", issue.reporterDisplayName);
        assertEquals("john@example.com", issue.reporterEmail);
        assertEquals("PROJ", issue.projectKey);
        assertEquals("Project Phoenix", issue.projectName);
        assertEquals(Instant.parse("2024-01-15T09:30:00.000Z").toEpochMilli(), issue.created);
        assertEquals(Instant.parse("2024-02-20T14:45:00.000Z").toEpochMilli(), issue.updated);
        assertEquals(List.of("backend", "urgent"), issue.labels);
    }

    @Test
    void plainStringDescriptionIsUsedAsIs() {
        JsonObject obj = JsonParser.parseString(
                "{\"id\":\"1\",\"key\":\"X-1\",\"fields\":{\"description\":\"Plain text description.\"}}")
                .getAsJsonObject();

        Issue issue = IssueTransformer.transform(obj);

        assertEquals("Plain text description.", issue.description);
    }

    @Test
    void missingOptionalFieldsAreNullOrEmptyNotThrown() {
        JsonObject obj = JsonParser.parseString("{\"id\":\"1\",\"key\":\"X-1\",\"fields\":{}}").getAsJsonObject();

        Issue issue = IssueTransformer.transform(obj);

        assertEquals("1", issue.id);
        assertEquals("X-1", issue.key);
        assertNull(issue.summary);
        assertNull(issue.assigneeDisplayName);
        assertNull(issue.created);
        assertTrue(issue.labels.isEmpty());
    }

    @Test
    void missingFieldsObjectDoesNotThrow() {
        JsonObject obj = JsonParser.parseString("{\"id\":\"1\",\"key\":\"X-1\"}").getAsJsonObject();

        Issue issue = IssueTransformer.transform(obj);

        assertEquals("1", issue.id);
        assertNull(issue.summary);
        assertTrue(issue.labels.isEmpty());
    }
}
