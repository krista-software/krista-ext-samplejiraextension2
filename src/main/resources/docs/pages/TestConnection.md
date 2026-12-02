# Test Connection

## Overview
Verifies that the saved Jira Site URL, Account Email, and API Token actually work together by calling
Jira's "who am I" endpoint. Use this right after configuring the Setup tab, or whenever a later request
starts failing with an authentication error.

## Request Details
- **Area**: Setup
- **Type**: QUERY_SYSTEM
- **External API**: `GET /rest/api/3/myself`

## Input Parameters
_None._

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Success | Boolean | `true` if Jira accepted the credentials. |
| Message | Text | "Connected to Jira as `<display name>`." on success, or the specific failure reason. |

## Example
**Input**: _(none)_
**Output**: Success=`true`, Message=`Connected to Jira as Jane Doe.`

## Error Handling
- Returns Success=`false` with the underlying error message (e.g. a credentials/401 failure, a
  network timeout) rather than throwing — this request never errors out itself.
