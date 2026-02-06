# Get Workspace Details

## Overview

The **Get Workspace Details** catalog request returns basic metadata about the current workspace so that flows can make workspace-aware decisions.

It provides:
- The workspace identifier (Id).
- The workspace display name (Name).

## Request Details

| Property | Value |
|----------|-------|
| Area | Workspace |
| Type | QUERY_SYSTEM |
| Retry Support | Yes  read-only, idempotent operation that can be safely retried. |

Note: The internal catalog request identifier is intentionally omitted because it is an implementation detail.

## Input Parameters

This request does not define any input parameters. It always uses the current workspace context from the Krista runtime.

| Parameter | Type | Required | Description | Example |
|----------|------|----------|-------------|---------|
| (none) | - | - | This request does not accept explicit inputs. | - |

## Output Parameters

The request returns a single MultiField output named Workspace Details.

| Parameter | Type | Description | Example |
|----------|------|-------------|---------|
| Workspace Details.Id | Text | Unique identifier of the current workspace. | "123e4567-e89b-12d3-a456-426614174000" |
| Workspace Details.Name | Text | Human-readable name of the current workspace. | "Customer Support Workspace" |

### Detailed Field Descriptions

- Workspace Details.Id
  - Maps to the workspace identifier provided by the Krista platform.
  - Typically used for logging, correlation, or tagging downstream entities.

- Workspace Details.Name
  - Maps to the workspace display name.
  - Suitable for displaying in messages, UI elements or logs.

## Validation Rules

The implementation does not perform explicit input validation because there are no inputs. However, the following environment-level assumptions apply.

| Validation | Error Type | Error Message (example) | Resolution |
|-----------|-----------|-------------------------|-----------|
| Active workspace must exist | SYSTEM_ERROR | "Workspace context is not available" (platform message) | Ensure that the flow is executed within a valid, active workspace. |
| Workspace Id is available | SYSTEM_ERROR | "Workspace Id is missing" (platform message) | Verify workspace configuration and that the environment correctly supplies workspace identifiers. |
| Workspace Name is available | SYSTEM_ERROR | "Workspace name is missing" (platform message) | Verify that the workspace has a configured display name. |

## Error Handling

### Input Errors (INPUT_ERROR)

- Not applicable. The request has no explicit inputs, so there are no input validation failures.

### Logic Errors (LOGIC_ERROR)

- The business logic is minimal and read-only. Logic errors are unlikely and typically indicate environment misconfiguration rather than request logic defects.

### System Errors (SYSTEM_ERROR)

Possible scenarios include:

- The Workspace service cannot be injected or initialized.
- The runtime cannot determine the current workspace context.

In these cases, the request may fail with a system-level error surfaced by the platform. Check extension or container logs for detailed stack traces.

### Authorization Errors

Authorization is enforced by Krista at the flow and workspace level.

- Users without permission to run a flow that calls Get Workspace Details will be blocked before the request executes.
- Workspace-level access policies may prevent execution in certain environments.

## Usage Examples

### Example 1: Display workspace name in a message

1. Add Get Workspace Details as a step in your flow.
2. In a subsequent step, reference Workspace Details.Name to display the current workspace name to the user.

### Example 2: Tag entities with workspace Id

1. Call Get Workspace Details at the beginning of the flow.
2. When creating or updating entities, include Workspace Details.Id as a metadata field so downstream systems know which workspace produced the data.

## Related Pages

- [Extension Configuration](pages/ExtensionConfiguration.md)
- [Authentication](pages/Authentication.md)
- [Creating Krista App](pages/CreatingKristaApp.md)

