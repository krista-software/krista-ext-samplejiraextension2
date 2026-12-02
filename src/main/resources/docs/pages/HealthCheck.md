# Health Check

## Overview
Reports the extension's JVM health (heap usage) together with a live Jira connectivity probe. Use this
for periodic monitoring of the deployed extension, separately from an admin's one-off Test Connection.

## Request Details
- **Area**: Setup
- **Type**: CHANGE_SYSTEM
- **External API**: `GET /rest/api/3/myself`

## Input Parameters
_None._

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Is Healthy | Boolean | `true` if the JVM is running and Jira is reachable/authenticated. |
| Heap Used MB | Number | Current JVM heap usage in megabytes. |
| Details | Text | A short human-readable status line. |

## Example
**Input**: _(none)_
**Output**: Is Healthy=`true`, Heap Used MB=`128`, Details=`OK — JVM running, Jira reachable and authenticated.`

## Error Handling
- If the Jira connectivity probe fails, Is Healthy is `false` and Details carries the failure reason —
  the request still succeeds (it reports health, it doesn't throw).
