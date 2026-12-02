# Get Issue by Key

## Overview
Looks up a single Jira issue by its key or numeric id and returns it as a structured **Issue** record.
Use this when a workflow already knows which issue it needs (e.g. from a ticket reference) and wants
its current summary, status, assignee, and other details.

## Request Details
- **Area**: Issues
- **Type**: QUERY_SYSTEM
- **External API**: `GET /rest/api/3/issue/{issueIdOrKey}`

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Issue Key/Id | Text | Yes | The Jira issue key (e.g. `PROJ-123`) or numeric id (e.g. `10001`). |
| Fields | Text | No | Optional comma-separated list of fields to return (Jira's `fields` query parameter). Leave blank for Jira's default field set. |
| Expand | Text | No | Optional comma-separated list of extra data to expand (Jira's `expand` query parameter), e.g. `renderedFields`. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Issue | Entity(Issue) | The matched issue. See [Entities](pages/entities.md) for the full field list. |

## Example
**Input**: Issue Key/Id=`PROJ-123`
**Output**: `Issue` populated with Key=`PROJ-123`, Summary=`Fix the login bug`, Status=`In Progress`,
Assignee Display Name=`Jane Doe`, Project Key=`PROJ`, and so on.

## Error Handling
- **Issue not found** — Jira returns 404 when the key/id doesn't exist or the account can't see it;
  the request fails with "No Jira issue was found for the given key/id."
- **401/403 Unauthorized** — the saved Account Email / API Token is wrong or has been revoked; fails
  with "Jira rejected the credentials. Verify the Account Email and API Token on the Setup tab."
- **429 / 5xx** — Jira rate-limiting or a transient outage; the client retries automatically before
  failing with a rate-limit or API-error message.
