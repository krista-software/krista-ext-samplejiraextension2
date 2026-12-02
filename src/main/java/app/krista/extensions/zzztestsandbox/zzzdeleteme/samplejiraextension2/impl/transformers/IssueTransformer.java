package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.catalog.entities.Issue;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Stateless JSON-&gt;entity transformer for the Jira "Get issue" response. Reads the top-level
 * {@code id}/{@code key}/{@code self} plus the standard system fields nested under {@code fields}.
 */
public final class IssueTransformer {

    private IssueTransformer() {}

    /** null-in -&gt; null-out. */
    public static Issue transform(JsonObject json) {
        if (json == null) {
            return null;
        }
        Issue issue = new Issue();
        issue.id = getStringOrNull(json, "id");
        issue.key = getStringOrNull(json, "key");
        issue.self = getStringOrNull(json, "self");

        JsonObject fields = getObjectOrNull(json, "fields");
        issue.summary = getStringOrNull(fields, "summary");
        issue.description = extractPlainText(fields == null ? null : fields.get("description"));
        issue.issueType = getNestedString(fields, "issuetype", "name");
        issue.statusName = getNestedString(fields, "status", "name");
        issue.statusCategory = getDoublyNestedString(fields, "status", "statusCategory", "name");
        issue.priority = getNestedString(fields, "priority", "name");
        issue.assigneeDisplayName = getNestedString(fields, "assignee", "displayName");
        issue.assigneeEmail = getNestedString(fields, "assignee", "emailAddress");
        issue.reporterDisplayName = getNestedString(fields, "reporter", "displayName");
        issue.reporterEmail = getNestedString(fields, "reporter", "emailAddress");
        issue.projectKey = getNestedString(fields, "project", "key");
        issue.projectName = getNestedString(fields, "project", "name");
        issue.created = getEpochMillisOrNull(fields, "created");
        issue.updated = getEpochMillisOrNull(fields, "updated");
        issue.labels = getStringList(fields, "labels");
        return issue;
    }

    // ===== null-safe JSON accessors =====

    private static String getStringOrNull(JsonObject j, String key) {
        return (j == null || !j.has(key) || j.get(key).isJsonNull()) ? null : j.get(key).getAsString();
    }

    private static JsonObject getObjectOrNull(JsonObject j, String key) {
        return (j == null || !j.has(key) || j.get(key).isJsonNull() || !j.get(key).isJsonObject())
                ? null : j.getAsJsonObject(key);
    }

    private static String getNestedString(JsonObject j, String nested, String field) {
        return getStringOrNull(getObjectOrNull(j, nested), field);
    }

    private static String getDoublyNestedString(JsonObject j, String nested1, String nested2, String field) {
        return getNestedString(getObjectOrNull(j, nested1), nested2, field);
    }

    /** ISO-8601 (with offset, as Jira sends) -&gt; epoch millis for a Krista @Field.Date (Long). */
    private static Long getEpochMillisOrNull(JsonObject j, String key) {
        String raw = getStringOrNull(j, key);
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Instant.parse(normalizeOffset(raw)).toEpochMilli();
        } catch (Exception e) {
            return null;
        }
    }

    /** Jira sends offsets like "+0000"; java.time.Instant.parse wants "Z" or a colon in the offset. */
    private static String normalizeOffset(String raw) {
        if (raw.matches(".*[+-]\\d{4}$")) {
            return raw.substring(0, raw.length() - 2) + ":" + raw.substring(raw.length() - 2);
        }
        return raw;
    }

    private static List<String> getStringList(JsonObject j, String key) {
        List<String> out = new ArrayList<>();
        if (j == null || !j.has(key) || j.get(key).isJsonNull() || !j.get(key).isJsonArray()) {
            return out;
        }
        for (JsonElement el : j.getAsJsonArray(key)) {
            if (!el.isJsonNull()) {
                out.add(el.getAsString());
            }
        }
        return out;
    }

    /**
     * Jira's {@code description} field is either a plain string (REST API v2 style, or a custom field)
     * or an Atlassian Document Format object (REST API v3). Flatten ADF to plain text by joining every
     * leaf {@code text} node; unrecognized shapes fall back to {@code null} rather than throwing.
     */
    private static String extractPlainText(JsonElement description) {
        if (description == null || description.isJsonNull()) {
            return null;
        }
        if (description.isJsonPrimitive()) {
            return description.getAsString();
        }
        if (description.isJsonObject()) {
            StringBuilder sb = new StringBuilder();
            collectAdfText(description.getAsJsonObject(), sb);
            String text = sb.toString().trim();
            return text.isEmpty() ? null : text;
        }
        return null;
    }

    private static void collectAdfText(JsonObject node, StringBuilder sb) {
        if (node.has("text") && node.get("text").isJsonPrimitive()) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(node.get("text").getAsString());
        }
        if (node.has("content") && node.get("content").isJsonArray()) {
            for (JsonElement child : node.getAsJsonArray("content")) {
                if (child.isJsonObject()) {
                    collectAdfText(child.getAsJsonObject(), sb);
                }
            }
        }
    }
}
