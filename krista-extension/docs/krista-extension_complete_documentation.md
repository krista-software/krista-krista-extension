# Krista Extensions – Complete Technical Documentation

## 1. Extension Overview

The **krista extensions** module is a lightweight Krista extension that exposes core **Workspace metadata** to the Krista catalog layer. It is designed as a foundational utility extension that other flows and extensions can depend on when they need to know **which workspace** they are running in and what its **name** is.

Key characteristics:
- **Extension name**: `krista extensions`
- **Extension version**: `3.5.7` (from `@Extension` on `KristaExtension`)
- **Implementation model**: `Krista:3.0` (from `extension.json`)
- **Primary domain**: `API` (Krista ecosystem `Krista`)
- **Java version**: 21 (from `@Java(version = JAVA_21)` and `javaConfig.version`)
- **Container spec**: non‑scalable (single instance, no horizontal scaling required)

The extension focuses on a single catalog capability:
- **Get Workspace Details** – returns the current workspace identifier and display name as a catalog‑friendly `MultiField` output.

This makes it safe, idempotent, and ideal for use in any flow that needs to:
- Stamp records with the current workspace id.
- Display workspace metadata to users.
- Route behavior conditionally based on the workspace.

---

## 2. Architecture (5-Layer Breakdown)

This extension follows a simple 5‑layer logical architecture:

1. **Presentation & Catalog Layer**  
   - **Classes**: `WorkspaceArea`  
   - **Responsibility**: Defines catalog‑facing APIs using Krista `@CatalogRequest` annotations. Exposes a stable contract to Krista Studio and catalog flows.

2. **Application / Domain Layer**  
   - **Classes**: `WorkspaceArea` (domain annotations), `KristaExtension`  
   - **Responsibility**: Binds the extension into the `API` domain of the Krista ecosystem and orchestrates domain concepts (here: workspace identity) into catalog outputs.

3. **Service Layer**  
   - **Classes**: `Workspace` (from `app.krista.ksdk.workspace.Workspace`) injected into `WorkspaceArea`.  
   - **Responsibility**: Provides business‑level operations and data about the current workspace (id and name). `WorkspaceArea` delegates to this service.

4. **Integration Layer**  
   - **Classes / Services**:  
     - `app.krista.extension.util.EntityStoreProvider` (listed under `services` in `extension.json`).  
     - `app.krista.extension.util.RoutingEntityStore` (entity request handler for persistence operations, referenced by `entityRequests` in `extension.json`).  
   - **Responsibility**: Abstracts storage and entity access via Krista’s entity store APIs. While this extension does not directly expose entity catalog requests of its own, it participates in Krista’s entity lifecycle via these providers.

5. **Infrastructure Layer**  
   - **Configuration**: `krista-extension/build.gradle`, `extension.json`, container spec.  
   - **Responsibility**: Build, packaging, and runtime configuration. Defines Java version, annotation processing, jar structure, Sonar and Jacoco settings, and container non‑scalability.

---

## 3. Catalog Request Reference (by Area)

### Area: Workspace

#### 3.1 Get Workspace Details

- **Request Name**: `Get Workspace Details`
- **Catalog Request ID**: `localDomainRequest_80a90def-3106-4d79-bcd5-30a407d059d0`
- **Area**: `Workspace`
- **Domain**: `API` (`catEntryDomain_6ac9706d-97ad-4f48-99b4-8d4137714ee6`)
- **Ecosystem**: `Krista` (`catEntryEcosystem_d3b05047-07b0-4b06-95a3-9fb8f7f608d9`)
- **Type**: `QUERY_SYSTEM`
- **Origin**: `catalog`
- **Implementation**: `app.krista.extensions.krista.api.catalog.WorkspaceArea#getWorkspaceDetails`
- **Retry Support**: ✅ **Yes** – safe, idempotent, read‑only.

##### 3.1.1 Inputs

This catalog request defines **no inputs** in `extension.json`:

- `inputs`: `{}`

The current workspace is determined implicitly from the Krista runtime context and the injected `Workspace` instance.

##### 3.1.2 Outputs

From `extension.json`:

- Output field name: `Workspace Details`
- Output type: `MultiField`
- Output attributes:
  - `fields`:  
    - `Id` – `Text`  
    - `Name` – `Text`
- Options:
  - `required = true`

Shape (pseudo‑JSON):

- `Workspace Details.Id`: Text – unique workspace identifier.  
- `Workspace Details.Name`: Text – human‑friendly workspace name.

##### 3.1.3 Java Implementation Details

- **Location**: `krista-extension/src/main/java/app/krista/extensions/krista/api/catalog/WorkspaceArea.java`
- **Key Annotations**:
  - `@Domain` – binds the class to the `API` domain in the `Krista` ecosystem.
  - `@CatalogRequest` – declares the catalog request metadata.
  - `@Field.Desc` – describes the outgoing `MultiField` shape.

Implementation summary:
- `WorkspaceArea` has a single constructor‑injected dependency: `Workspace`.
- `getWorkspaceDetails()` builds an immutable `Map<String, Object>` with keys `Id` and `Name` using `Map.of(...)`.
- The Krista extension annotation processor converts this to a `MultiField` output in `extension.json`.

##### 3.1.4 Validation Rules

Because there are no inputs, validation is limited to runtime guarantees around the `Workspace` dependency:

- `Workspace` **must be injected** by the Krista runtime DI container.  
  - If dependency injection fails, request execution will fail before or at method invocation.
- `Workspace#getWorkspaceId()` and `Workspace#getWorkspaceName()` are expected to return non‑null, non‑empty strings for a valid workspace.  
  - If these values are null or empty, the catalog response will contain null/empty `Id`/`Name`, but no additional validation is performed by `WorkspaceArea`.

There are **no explicit field‑level validations** in this method.

##### 3.1.5 Error Scenarios and Solutions

Although `getWorkspaceDetails()` has no explicit `throw` statements, several error conditions may arise from the underlying runtime:

1. **Dependency Injection Failure**  
   - **Symptom**: The request fails at startup or invocation with errors such as `Unsatisfied dependency` or `NullPointerException` when accessing `workspace`.
   - **Cause**: DI container cannot provide a `Workspace` bean for this extension.
   - **Resolution**:
     - Verify that the Krista runtime is started with workspace support enabled.
     - Confirm that `app.krista.ksdk.workspace.Workspace` is available on the classpath and correctly registered.
     - Check that there are no conflicting versions of `krista-apis` in the container.

2. **Workspace Not Initialized**  
   - **Symptom**: `workspace.getWorkspaceId()` or `workspace.getWorkspaceName()` returns `null` or an empty string.
   - **Cause**: Workspace bootstrap or configuration is incomplete in the host environment.
   - **Resolution**:
     - Confirm that the workspace has been created and activated in the Krista environment.
     - Ensure environment variables or configuration files required by the workspace manager are present.

3. **Unexpected Runtime Exceptions**  
   - **Symptom**: Generic 5xx errors when calling the catalog request.
   - **Cause**: Lower‑level errors in the workspace service or extension runtime.
   - **Resolution**:
     - Inspect the extension logs for stack traces around the time of the call.
     - Validate that the extension jar and all dependencies are compatible with the running Krista platform version.

##### 3.1.6 Performance Characteristics

- **Complexity**: O(1) – a constant number of method calls and map constructions.
- **External I/O**: None inside this method. All workspace data is assumed to be memory‑resident or already cached by the Krista runtime.
- **Latency**: Typically negligible (microseconds to low milliseconds), dominated by DI and platform call overhead rather than method logic.
- **Throughput**: Safe to call at high frequency; no locking or contention is introduced by the method itself.

Performance recommendations:
- This request can be safely used in flows and loops where workspace metadata is needed frequently.
- If multiple steps in a flow need workspace information, prefer calling `Get Workspace Details` once and reusing its output via Studio variables.

---

## 4. Entity Requests and Supporting Services

Although `krista extensions` does not expose catalog entity operations itself, `extension.json` shows that it participates in entity management through the following contracts:

### 4.1 Entity Requests

Configured in `extension.json` under `entityRequests`:

- `create`: `app.krista.extension.util.RoutingEntityStore:create`
- `contains`: `app.krista.extension.util.RoutingEntityStore:contains`
- `get`: `app.krista.extension.util.RoutingEntityStore:get`
- `search`: `app.krista.extension.util.RoutingEntityStore:search`
- `count`: `app.krista.extension.util.RoutingEntityStore:count`
- `update`: `app.krista.extension.util.RoutingEntityStore:update`
- `delete`: `app.krista.extension.util.RoutingEntityStore:delete`
- `lookup`: `app.krista.extension.util.RoutingEntityStore:lookup`

These methods belong to the `RoutingEntityStore` class in the `app.krista.extension.util` package (shared utility library). They provide the standard CRUD and search interface expected by the Krista entity store.

**Key points for LLM usage**:
- These methods are **not invoked directly** via catalog requests in the `krista extensions` module.
- They are used by the platform when entity operations are required, e.g., by other catalog requests that may be added in future versions.

### 4.2 Services

The extension registers the following service in `extension.json`:

- `app.krista.extension.util.EntityStoreProvider`

This provider is responsible for wiring the shared entity store utilities (`RoutingEntityStore`, configuration, underlying persistence) into the extension’s DI context.

**Behavioral considerations**:
- Misconfiguration of `EntityStoreProvider` can result in errors when entity requests are invoked, but **does not** affect the `Get Workspace Details` catalog request directly.
- When troubleshooting entity‑related failures, check both `EntityStoreProvider` and `RoutingEntityStore` configuration and logs.

---

## 5. Error Handling Strategy

The `krista extensions` module is designed to be:
- **Simple**: minimal surface area.
- **Low‑risk**: the core catalog request is read‑only and side‑effect‑free.

### 5.1 Catalog-Level Errors

For `Get Workspace Details`, potential errors include:

1. **Extension Not Deployed or Disabled**  
   - Calls to `Get Workspace Details` fail with a catalog lookup or routing error.  
   - **Action**: Verify that the extension jar is deployed and enabled in the Krista environment.

2. **Method Resolution Error**  
   - Error messages like `NoSuchMethodException: getWorkspaceDetails` or signature mismatches.  
   - **Action**: Ensure the extension jar corresponds to the compiled `extension.json` and that no incompatible code changes were deployed without re‑building the jar.

3. **Dependency or Classpath Issues**  
   - Errors involving `NoClassDefFoundError` or similar for `Workspace` or `app.krista.extension.*` utilities.  
   - **Action**: Confirm that `krista-apis` and extension utility jars are present and on the classpath of the extension container.

### 5.2 Infrastructure-Level Errors

Infrastructure or build misconfigurations (e.g., Gradle, annotation processors) can prevent correct generation of `extension.json` or a valid jar:

- Missing or outdated `annotationProcessor 'app.krista:extension-impl-anno-processors'`.
- Incorrect `archiveBaseName` or `version` causing confusion over which jar is active.

**Resolution steps**:
1. Clean and rebuild the module (`./gradlew :krista-extension:clean :krista-extension:build`).
2. Inspect the generated `extension.json` under `build/classes/java/main/META-INF/krista/` for consistency with the source annotations.
3. Redeploy the new jar and restart the extension container if necessary.

---

## 6. Performance Guidelines and Limitations

Because the extension’s functional surface area is intentionally small, performance considerations are straightforward.

### 6.1 Guidelines

- **High‑frequency usage**: `Get Workspace Details` can be invoked frequently without risk of contention or heavy load.
- **Caching in flows**: While the call is cheap, flows that need workspace information multiple times should capture `Workspace Details` once and reuse it.
- **Scalability**: The container spec marks this extension as **not scalable**. This is acceptable because the logic is light; horizontal scaling is typically unnecessary.

### 6.2 Known Limitations

- The extension currently exposes only **one** catalog request; additional workspace‑related APIs must be implemented in future versions if needed.
- Entity requests (`RoutingEntityStore`) are available to the platform but **not directly documented** as catalog requests in this version.

---

## 7. Technical Implementation Details

### 7.1 Krista Extension Annotations

The extension uses standard Krista Java annotations:

- `@Java(version = Java.Version.JAVA_21)`  
  - Declares the Java runtime compatibility.

- `@Extension(name = "krista extensions", version = "3.5.7")`  
  - Registers the extension, its name, and its version for discovery and deployment.

- `@Domain(...)` on `WorkspaceArea`  
  - Associates the class with the `API` domain and the `Krista` ecosystem.

- `@CatalogRequest(...)` on `getWorkspaceDetails()`  
  - Exposes the method as a catalog request and drives generation of `extension.json` entries.

- `@Field.Desc(...)` on the method  
  - Describes the outgoing `MultiField` output type.

### 7.2 Build and Packaging

Key points from `krista-extension/build.gradle`:

- **Plugins**:
  - `java-library`, `jacoco`, `org.sonarqube`.

- **Dependencies**:
  - Annotation processor: `app.krista:extension-impl-anno-processors:1.0.118`.
  - Compile‑only: `app.krista:krista-apis:1.0.118`.

- **Release Properties Generation**:
  - A `generateReleaseProperties` task inspects the extension Java source to populate `release.properties` (extension name, version, domain, ecosystem).  
  - A `setReleaseProperties` task reads `release.properties` to configure the final jar name and version.

- **Jar Packaging**:
  - Jar is assembled with base name `krista-extension` and includes runtime classpath contents, with standard `META-INF` signature files excluded.
  - Duplicates strategy is `EXCLUDE` to avoid conflicts.

### 7.3 Java Version and Container Spec

- `javaConfig.version = 21` in `extension.json` ensures the runtime uses a compatible Java version.
- `containerSpec.scalable = false` indicates the extension is not horizontally scalable by default.

---

## 8. Configuration and Setup Instructions

### 8.1 Prerequisites

- Krista platform environment capable of loading extension jars.
- Java 21 or a compatible runtime as required by the container.
- Access to build and deploy the `krista-extension` module.

### 8.2 Building the Extension

1. From the repository root, run:
   - `./gradlew :krista-extension:clean :krista-extension:build`
2. Verify that the build completes successfully and that the jar (e.g., `krista-extension-<version>.jar`) is generated in the expected `build/libs` directory.
3. Confirm that `build/classes/java/main/META-INF/krista/extension.json` exists and contains the `Get Workspace Details` catalog metadata.

### 8.3 Deploying the Extension

Deployment is environment‑specific but generally involves:

1. Copying the built jar into the extension deployment directory used by your Krista environment.
2. Restarting or reloading the extension container / Krista service responsible for catalog extensions.
3. Verifying that the extension is registered and enabled via your environment’s administration tools.

### 8.4 Verifying Setup via Catalog

After deployment:

1. Open Krista Studio or your catalog tooling.
2. Locate the `krista extensions` extension and the `Get Workspace Details` request in the `Workspace` area.
3. Execute the request with no inputs.
4. Confirm that the output contains:
   - `Workspace Details.Id` – populated with a non‑empty workspace identifier.
   - `Workspace Details.Name` – populated with the human‑friendly workspace name.

---

## 9. Troubleshooting Guide

### 9.1 Request Not Found in Catalog

**Symptom**: `Get Workspace Details` does not appear in Studio or catalog listings.

**Possible Causes & Actions**:
- Extension jar not deployed or not loaded.  
  → Deploy the jar to the appropriate directory and restart the extension container.
- Build artifacts are outdated.  
  → Rebuild the module, redeploy, and verify that `extension.json` matches the source annotations.

### 9.2 Runtime Error When Calling Get Workspace Details

**Symptom**: Calling the request returns a 5xx error.

**Steps**:
1. Inspect extension logs for stack traces.
2. Check for `NoClassDefFoundError`, `NullPointerException`, or DI errors referencing `Workspace` or `WorkspaceArea`.
3. Validate that `krista-apis` dependency versions match the platform.

### 9.3 Workspace Details Are Empty or Incorrect

**Symptom**: Request succeeds but `Id` or `Name` are null/empty or not what you expect.

**Causes & Resolutions**:
- Workspace not correctly configured in the environment.  
  → Ensure the workspace is fully set up and active in Krista.
- Misconfigured multi‑tenant or multiple workspace environment.  
  → Verify which workspace context the extension container is running under.

### 9.4 Entity Store Errors (RoutingEntityStore / EntityStoreProvider)

**Symptom**: Errors referring to `RoutingEntityStore` or `EntityStoreProvider` while performing entity operations.

**Actions**:
1. Confirm that the shared `app.krista.extension.util` utilities are present and compatible.
2. Inspect configuration for entity store connectivity (database or underlying persistence, if applicable).
3. Note that such errors **do not impact** the `Get Workspace Details` catalog request directly, but may affect other extension functionality in the same runtime.

---

## 10. Summary for LLM Consumption

When answering questions about the **krista extensions** module, keep these key facts in mind:

- It is a **small, focused extension** whose primary catalog feature is `Get Workspace Details` in the `Workspace` area.
- The catalog request is **read‑only (QUERY_SYSTEM)**, **idempotent**, and has **no inputs**.
- Output is a required `MultiField` named `Workspace Details` with fields:
  - `Id` (Text) – workspace identifier.  
  - `Name` (Text) – workspace display name.
- Implementation is in `WorkspaceArea#getWorkspaceDetails`, which delegates to the injected `Workspace` service.
- The extension uses Krista’s standard annotation model and is built with Java 21, Jacoco, and Sonar integration.
- Internal entity utilities (`RoutingEntityStore`, `EntityStoreProvider`) support entity operations but are not directly exposed as catalog requests in this module version.
- The main operational risks relate to **deployment**, **dependency injection**, and **environment configuration**, not to the business logic of `Get Workspace Details` itself.

