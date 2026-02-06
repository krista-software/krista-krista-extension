# Extension Configuration

## Overview

This page describes configuration considerations for the **Krista Extensions** module. The extension is intentionally simple and has no custom, user-facing configuration parameters; it relies entirely on the Krista platform workspace configuration.

## Configuration Parameters

| Parameter | Type | Required | Description | Example |
|----------|------|----------|-------------|---------|
| Workspace Context | System | Yes | Workspace in which the extension runs. Determined by the Krista runtime, not by this extension. | "CustomerSupportWorkspace" |

## Step-by-Step Setup

1. Ensure a valid workspace exists and is active in your Krista environment.
2. Deploy the `krista-extension` JAR into the appropriate extensions directory.
3. Restart or reload the extensions container.
4. Open Krista Studio and verify that **Get Workspace Details** appears in the `Workspace` area.

## Authentication Type Selection

This extension does not define its own external authentication. It relies only on the Krista runtime context and workspace configuration. No OAuth client or service-account configuration is required.

## Redirect URI Configuration

Not applicable. The extension does not perform browser-based OAuth flows or redirect handling.

## Allow Retry Flag

`Get Workspace Details` is a read-only, idempotent operation and is safe to retry from flows. There is no explicit Allow Retry flag in configuration; retry behavior is controlled at the flow or platform level.

## Security Considerations

- Ensure that only authorized users can access catalog flows that use this extension.
- Workspace metadata may still be considered sensitive in some environments (for example, multi-tenant setups).

## Troubleshooting

- If **Get Workspace Details** does not appear in Studio, confirm that the JAR is deployed and the extension is enabled.
- If the request appears but returns empty or incorrect data, verify that the workspace itself is correctly configured in the environment.

