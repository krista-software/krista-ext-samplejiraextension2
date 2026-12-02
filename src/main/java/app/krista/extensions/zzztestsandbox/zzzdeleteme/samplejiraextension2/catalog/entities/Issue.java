package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.catalog.entities;

import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Entity;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.Searchable;
import app.krista.extension.impl.anno.ToString;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A single Jira issue, as returned by {@code GET /rest/api/3/issue/{issueIdOrKey}}. Fields below are
 * the standard system fields under the response's top-level {@code fields} object, plus
 * {@code id}/{@code key}/{@code self}; custom fields are out of scope for this build.
 */
@Searchable
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "50d95e1e-1d1a-402e-8354-f6ee5b292977")
@Entity(name = "Issue",
        id = "localDomainEntity_3f5a7c9e-1b2d-4e6f-8a9c-d1e2f3a4b5c6",
        primaryKey = "Key",
        supportStore = false,
        description = "A Jira issue returned by Get Issue by Key.")
public class Issue {

    @Searchable
    @Field.Text(name = "Id", required = false, description = "Jira's internal numeric issue id, as a string.")
    public String id;

    @Searchable
    @ToString
    @Field.Text(name = "Key", required = false, description = "The issue key, e.g. PROJ-123.")
    public String key;

    @Field.Text(name = "Self", required = false, description = "The Jira REST API URL of this issue.")
    public String self;

    @Searchable
    @Field.Text(name = "Summary", required = false, description = "The issue's one-line summary.")
    public String summary;

    @Field(name = "Description", type = "RichText", required = false,
            description = "The issue's description, flattened to plain text.")
    public String description;

    @Searchable
    @Field.Text(name = "Issue Type", required = false, description = "e.g. Bug, Task, Story.")
    public String issueType;

    @Searchable
    @Field.Text(name = "Status", required = false, description = "The issue's current workflow status name.")
    public String statusName;

    @Field.Text(name = "Status Category", required = false, description = "e.g. To Do, In Progress, Done.")
    public String statusCategory;

    @Searchable
    @Field.Text(name = "Priority", required = false, description = "e.g. Highest, High, Medium, Low.")
    public String priority;

    @Searchable
    @Field.Text(name = "Assignee Display Name", required = false, description = "Blank if unassigned.")
    public String assigneeDisplayName;

    @Field.Text(name = "Assignee Email", required = false, description = "Blank if unassigned.")
    public String assigneeEmail;

    @Field.Text(name = "Reporter Display Name", required = false, description = "")
    public String reporterDisplayName;

    @Field.Text(name = "Reporter Email", required = false, description = "")
    public String reporterEmail;

    @Searchable
    @Field.Text(name = "Project Key", required = false, description = "")
    public String projectKey;

    @Field.Text(name = "Project Name", required = false, description = "")
    public String projectName;

    @Searchable
    @Field.Date(name = "Created", required = false, includeTimeOfDay = true,
            allowPast = true, allowToday = true, allowFuture = false,
            description = "When the issue was created.")
    public Long created;

    @Searchable
    @Field.Date(name = "Updated", required = false, includeTimeOfDay = true,
            allowPast = true, allowToday = true, allowFuture = false,
            description = "When the issue was last updated.")
    public Long updated;

    @Field.Desc(name = "Labels", type = "[ Text ]", required = false)
    public List<String> labels;

    /** Insertion-ordered field map, keyed by the @Field display names. */
    public Map<String, Object> toFields() {
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fieldMap.put("Id", id);
        fieldMap.put("Key", key);
        fieldMap.put("Self", self);
        fieldMap.put("Summary", summary);
        fieldMap.put("Description", description);
        fieldMap.put("Issue Type", issueType);
        fieldMap.put("Status", statusName);
        fieldMap.put("Status Category", statusCategory);
        fieldMap.put("Priority", priority);
        fieldMap.put("Assignee Display Name", assigneeDisplayName);
        fieldMap.put("Assignee Email", assigneeEmail);
        fieldMap.put("Reporter Display Name", reporterDisplayName);
        fieldMap.put("Reporter Email", reporterEmail);
        fieldMap.put("Project Key", projectKey);
        fieldMap.put("Project Name", projectName);
        fieldMap.put("Created", created);
        fieldMap.put("Updated", updated);
        fieldMap.put("Labels", labels);
        return fieldMap;
    }
}
