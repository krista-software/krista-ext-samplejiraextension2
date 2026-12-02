# Overview

SampleJiraextension2 connects Krista to Jira Cloud via its REST API (v3). Use it to look up a single
Jira issue by its key or id directly from Krista workflows.

## Use cases

- **Look up an issue** — fetch an issue's summary, status, type, priority, assignee, reporter,
  project, and timestamps by its key (e.g. `PROJ-123`) or numeric id.

## What you can do

The extension exposes 3 requests across 2 areas — see [Supported Requests](pages/supported-requests.md)
for the full list, or the sidebar for each request's detailed page.

## Before you start

1. Obtain a Jira API token — see [Authentication](pages/Authentication.md).
2. Configure the Setup tab — see [Configuration](pages/ExtensionConfiguration.md).
3. Run **Test Connection** (Setup area) to verify connectivity.
