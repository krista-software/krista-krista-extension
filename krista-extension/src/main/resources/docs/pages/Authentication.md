# Authentication

## Overview

The **Krista Extensions** module does not connect to any external SaaS or API that requires OAuth-based authentication. All catalog requests run entirely inside the Krista platform under the already authenticated workspace context.

This page explains what this means for your solution and clarifies which parts of the generic OAuth template are **not applicable** to this extension.

## Authentication Modes

### Krista Platform Authentication

- Requests execute under the signed-in Krista user and active workspace.
- No additional credentials, client IDs, or secrets are required by this extension.
- Access is controlled by Krista roles, permissions, and flow-level access control.

### Unsupported / Not Applicable Modes

The following authentication modes from the generic guidelines are **not used** by this extension:

- Service Account Authentication against an external provider.
- User Account Authentication against an external provider.

## OAuth 2.0 Scopes and Permissions

This extension **does not** call an external OAuth 2.0 protected API.

- No OAuth scopes are requested.
- No external permissions are granted or revoked by this extension.
- All authorization decisions are made by the Krista platform itself.

## OAuth 2.0 Grant Types

Because no external OAuth provider is used, the standard grant types are **not applicable**:

- **Authorization Code Grant** – Not used.
- **Refresh Token Grant** – Not used.

There are no authorization-code exchanges, token endpoints, or refresh flows managed by this extension.

## Authentication Flow

The runtime flow for **Get Workspace Details** is:

1. A user with access to a catalog flow signs in to Krista.
2. The user starts or continues a flow that calls **Get Workspace Details**.
3. Krista executes the request within the current workspace context.
4. The response is returned to the flow without any external authentication calls.

There is no browser redirect, consent screen, or external login involved.

## Token Management

- No external access or refresh tokens are created, stored, or refreshed.
- Session management is handled entirely by Krista (user login/session cookies or tokens).
- Revocation or expiration of Krista user sessions is governed by platform configuration, not by this extension.

## Token Expiration Scenarios

Because no external OAuth tokens are used:

- There is no provider-specific access token lifetime.
- There is no provider-specific refresh token lifetime.
- Re-authentication scenarios are simply **Krista user re-login** when the platform session expires.

## Security Best Practices

- Restrict access to flows that use **Get Workspace Details** to appropriate roles.
- Avoid exposing raw workspace identifiers outside trusted systems.
- Follow your organizations Krista user/role management policies.

## Troubleshooting Authentication

| Symptom | Possible Cause | Resolution |
|---------|----------------|-----------|
| User cannot see flows that use **Get Workspace Details** | User lacks permissions or role assignments in Krista | Update the users roles/permissions so they can access the flow. |
| Flow execution is blocked before reaching **Get Workspace Details** | Environment or workspace-level restrictions | Verify that the workspace is active and that the user is allowed to run flows in that workspace. |
| Extension not available in Studio | Extension JAR not deployed or failed to load | Confirm deployment, check logs, and redeploy the extension if necessary. |

