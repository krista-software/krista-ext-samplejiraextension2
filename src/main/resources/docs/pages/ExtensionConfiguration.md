# Configuration

The extension is configured through the **Setup** tab in Krista. Configuration is stored per-invoker —
each invoker keeps its own independent connection and settings.

## Setup tab fields

| Field | Required | Default | Description |
|-------|----------|---------|-------------|
| Jira Site URL | Yes | -- | Your Jira Cloud site address, e.g. `https://your-domain.atlassian.net`. Must start with `https://`. |
| Account Email | Yes | -- | The email address of the Atlassian account the API token belongs to. |
| API Token | Yes | -- | A Jira API token (secured/masked in the UI). Generate one at `id.atlassian.com/manage-profile/security/api-tokens`. |

## Required vs optional

The extension validates these fields on save:

1. **Jira Site URL** — required, and must start with `https://`.
2. **Account Email** — required, non-empty.
3. **API Token** — required, non-empty.

There are no optional fields or defaults — all three are needed to authenticate against Jira.

## Notes

- Every request is sent as `Authorization: Basic base64(email:apiToken)` against
  `<Jira Site URL>/rest/api/3`.
- No OAuth flow, redirect, or Authentication tab is involved — this is a static credential pair, so
  **Test Connection** on the Setup tab is the way to verify the saved configuration.
