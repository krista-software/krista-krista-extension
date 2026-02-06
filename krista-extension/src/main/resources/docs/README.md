# Krista Extensions

## Overview

The **Krista Extensions** module exposes Workspace metadata (workspace Id and Name) to Krista catalog flows. It is a lightweight, read-only extension used by other flows and extensions that need to understand which workspace they are running in.

Key capabilities:
- Provides a single catalog request: **Get Workspace Details** (area: `Workspace`, type: `QUERY_SYSTEM`).
- Returns the current workspace identifier and display name as a `MultiField` output.
- Integrates with shared entity-store utilities for future extensibility.

## Key Features

- **Simple workspace discovery**: One call to fetch workspace Id and Name.
- **Safe to use anywhere**: Read-only, idempotent, retry-safe.
- **Krista-native integration**: Uses standard Krista annotations and entity-store utilities.

## Quick Start Guide

1. **Deploy the extension JAR** into your Krista environment.
2. Open Krista Studio and locate the **Get Workspace Details** request in the `Workspace` area.
3. Add it to your flow and execute it without inputs.
4. Use the `Workspace Details.Id` and `Workspace Details.Name` outputs in downstream steps.

## Documentation Structure

All documentation for this extension lives under `src/main/resources/docs/`:

- **Core docs**
  - `README.md` (this file)
  - `_sidebar.md` (navigation)
- **Pages** (`src/main/resources/docs/pages/`)
  - `pages/ExtensionConfiguration.md`
  - `pages/Authentication.md`
  - `pages/CreatingKristaApp.md`
  - `pages/GetWorkspaceDetails.md` (catalog request)

## Support & Resources

- **Extension name**: `krista extensions`
- **Version**: `3.5.7`
- **Domain/Ecosystem**: `API` domain in `Krista` ecosystem
- **Java version**: 21

## Related Pages

- [Extension Configuration](pages/ExtensionConfiguration.md)
- [Authentication](pages/Authentication.md)
- [Creating Krista App](pages/CreatingKristaApp.md)
- [Get Workspace Details](pages/GetWorkspaceDetails.md)

