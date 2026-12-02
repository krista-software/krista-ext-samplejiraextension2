package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.impl.validation;

/** Fail-fast validation for the "Get Issue by Key" request's required input. */
public final class IssueKeyValidator {

    private IssueKeyValidator() {}

    /** Throws {@link IllegalArgumentException} (field + reason + example) if blank; else returns it trimmed. */
    public static String validate(String issueIdOrKey) {
        if (issueIdOrKey == null || issueIdOrKey.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Issue Key/Id is required. Provide a Jira issue key (e.g. 'PROJ-123') or numeric id (e.g. '10001').");
        }
        return issueIdOrKey.trim();
    }
}
