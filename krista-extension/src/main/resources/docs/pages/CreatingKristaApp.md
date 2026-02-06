# Creating Krista App

## Overview

This page explains how to prepare your Krista environment to use the **Krista Extensions** module. Unlike integrations with external services, there is no external SaaS app to create. You only need a Krista workspace and the deployed extension.

## Prerequisites

- Access to a Krista environment with permission to manage extensions and workspaces.
- The `krista-extension` JAR built or obtained from your distribution pipeline.
- At least one workspace created in Krista.

## Step-by-Step Instructions

1. Build or obtain the extension JAR.
   - From source, run your standard build process to produce the `krista-extension` JAR.
   - Or use the JAR provided by your release pipeline.

2. Deploy the JAR to Krista.
   - Copy the `krista-extension` JAR to the extensions deployment location used by your Krista environment.
   - Restart or reload the extensions container so Krista can discover the new extension.

3. Verify extension registration in Studio.
   - Sign in to Krista Studio.
   - Open the catalog configuration for the API domain and Krista ecosystem.
   - Confirm that the **Get Workspace Details** catalog request is available under the Workspace area.

4. Create or choose a workspace.
   - Ensure there is an active workspace where your flows will run.
   - Assign appropriate users and roles to the workspace.

5. Create a catalog flow that uses Get Workspace Details.
   - In Studio, create a new flow (or open an existing one).
   - Add the **Get Workspace Details** catalog request as a step.
   - Use the outputs `Workspace Details.Id` and `Workspace Details.Name` in downstream steps (for example, to label entities or display workspace metadata to the user).

## Screenshots

You can optionally add screenshots to help authors and administrators.

Recommended file names (following the `<MD_FILE_NAME>_<IMAGE_NAME>.png` convention):

- `CreatingKristaApp_ExtensionsList.png`  extensions list showing that `krista extensions` is deployed.
- `CreatingKristaApp_GetWorkspaceDetailsRequest.png`  catalog configuration showing the **Get Workspace Details** request in the Workspace area.

## Verification

To verify that everything is configured correctly:

1. Open the flow that uses **Get Workspace Details** in Krista Studio.
2. Run the flow in the target workspace.
3. Confirm that the step succeeds and that outputs `Workspace Details.Id` and `Workspace Details.Name` are populated.

## Next Steps

- Review [Extension Configuration](pages/ExtensionConfiguration.md).
- Review [Authentication](pages/Authentication.md).
- Review [Get Workspace Details](pages/GetWorkspaceDetails.md).

