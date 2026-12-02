# Authentication

SampleJiraextension2 authenticates with Jira Cloud's **API token** scheme — HTTP Basic Authentication
using your account email and a personal API token in place of a password. There is no OAuth sign-in
flow and no separate Authentication tab; credentials are entered on the Setup tab (see
[Configuration](pages/ExtensionConfiguration.md)).

## Obtaining credentials

1. Sign in to `https://id.atlassian.com/manage-profile/security/api-tokens` with the Atlassian account
   you want the extension to act as.
2. Select **Create API token**, give it a label (e.g. "Krista SampleJiraextension2"), and create it.
3. Copy the generated token into the **API Token** field on the Setup tab, and enter that same
   account's email address into **Account Email**. Enter your Jira site address (e.g.
   `https://your-domain.atlassian.net`) into **Jira Site URL**.

## Required scopes / permissions

| Scope / Permission | Why it's needed |
|---|---|
| The account's own Jira permissions (no separate OAuth scope to grant) | A Jira API token carries the same permissions as the account it belongs to. The account must have **Browse Projects** permission on any project whose issues you want to look up. |

## Verifying

Run **Test Connection** in the Setup area. It calls Jira's `/myself` endpoint — a successful result
confirms the email/token pair is valid and shows the authenticated account's display name; a failure
returns an actionable message (e.g. "Jira rejected the credentials...").
