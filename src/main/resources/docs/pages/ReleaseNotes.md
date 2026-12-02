# Release Notes

- **Krista Service APIs Java** : 1.0.126
- **Global Catalog Version** : Not Available

## Version 1.0.0

Initial release.

### New Features
* **Get Issue by Key** — look up a single Jira Cloud issue by its key or numeric id and get back its
  summary, status, type, priority, assignee, reporter, project, timestamps, and labels as a structured
  Issue record.
* **Test Connection / Health Check** — verify the saved Jira Site URL / Account Email / API Token
  against Jira's `/myself` endpoint.
* Jira Cloud API-token (Basic) authentication on the Setup tab.

### Resolved Bugs
* Not Available

### Dependency Updates
* Not Available

### Known Issues
* Not Available

### Limitations and Caveats
* Only the Jira Cloud REST API v3 "Get issue" operation is implemented — no other Jira endpoints
  (create/update/search/comments/attachments) are in scope for this extension.
* Only Jira Cloud (API-token / Basic auth) is supported — not Jira Server/Data Center.
* Custom fields are not mapped onto the Issue entity; only the standard system fields are returned.
