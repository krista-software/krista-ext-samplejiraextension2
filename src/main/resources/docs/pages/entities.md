# Entities

Data structures returned by the requests. Request output tables link here instead of repeating the
full field list.

## Issue
A single Jira issue, returned by [Get Issue by Key](pages/GetIssueByKey.md). Primary key: **Key**.

| Field | Type | Description |
|---|---|---|
| Id | Text | Jira's internal numeric issue id, as a string. |
| Key | Text | The issue key, e.g. `PROJ-123`. |
| Self | Text | The Jira REST API URL of this issue. |
| Summary | Text | The issue's one-line summary. |
| Description | RichText | The issue's description, flattened to plain text. |
| Issue Type | Text | e.g. Bug, Task, Story. |
| Status | Text | The issue's current workflow status name. |
| Status Category | Text | e.g. To Do, In Progress, Done. |
| Priority | Text | e.g. Highest, High, Medium, Low. |
| Assignee Display Name | Text | Blank if unassigned. |
| Assignee Email | Text | Blank if unassigned. |
| Reporter Display Name | Text | |
| Reporter Email | Text | |
| Project Key | Text | |
| Project Name | Text | |
| Created | Date | When the issue was created. |
| Updated | Date | When the issue was last updated. |
| Labels | [ Text ] | The issue's labels. |
