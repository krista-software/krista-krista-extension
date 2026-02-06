# Krista Extensions 3 Architecture

## 1. Overview

The **krista extensions** module is a small, focused Krista extension whose primary purpose is to expose **Workspace metadata** (id and name) to catalog flows. It also wires shared entity-store utilities into the runtime so other components can use standard CRUD operations.

Key facts:
- **Extension name**: `krista extensions`
- **Version**: `3.5.7`
- **Domain / Ecosystem**: `API` in the `Krista` ecosystem
- **Primary catalog request**: `Get Workspace Details` (area: `Workspace`, type: `QUERY_SYSTEM`)
- **Java version**: 21

---

## 2. Layered Architecture

The module follows a simple 5-layer logical architecture.

```mermaid
flowchart TD
  UI[Krista Catalog / Studio] --> CAT[Catalog Layer<br/>WorkspaceArea]
  CAT --> APP[Application / Domain Layer]
  APP --> SRV[Service Layer<br/>Workspace]
  SRV --> INT[Integration Layer<br/>EntityStoreProvider / RoutingEntityStore]
  INT --> INF[Infrastructure Layer<br/>Gradle, extension.json, Container]
```

### 2.1 Presentation & Catalog Layer

- **Main class**: `WorkspaceArea`
- **Responsibilities**:
  - Declares catalog requests using `@CatalogRequest` and `@Field.Desc`.
  - Defines the catalog contract for `Get Workspace Details`.
  - Maps Java return values to catalog `MultiField` output.

### 2.2 Application / Domain Layer

- **Classes**: `WorkspaceArea`, `KristaExtension`
- **Responsibilities**:
  - Binds the extension to the `API` domain via `@Domain`.
  - Encapsulates the concept of *current workspace* for the catalog.
  - Adapts low-level workspace APIs into simple catalog responses.

### 2.3 Service Layer

- **Service**: `app.krista.ksdk.workspace.Workspace`
- **Responsibilities**:
  - Provides `getWorkspaceId()` and `getWorkspaceName()` for the current runtime workspace.
  - Is injected into `WorkspaceArea` via DI.

### 2.4 Integration Layer

- **Services** (from `extension.json`):
  - `app.krista.extension.util.EntityStoreProvider`
- **Entity handlers**:
  - `app.krista.extension.util.RoutingEntityStore` (create / contains / get / search / count / update / delete / lookup)
- **Responsibilities**:
  - Abstract entity-store operations and persistence details.
  - Provide reusable CRUD/search primitives for other catalog features.

### 2.5 Infrastructure Layer

- **Artifacts**: `build.gradle`, `extension.json`, container spec
- **Responsibilities**:
  - Build and package the jar (including annotation processing).
  - Configure Java 21 and Sonar/Jacoco tools.
  - Define non-scalable container behavior (single instance).

---

## 3. Component Architecture

```mermaid
flowchart LR
  STUDIO[Krista Studio / Catalog] --> REQ[Get Workspace Details]
  REQ --> WA[WorkspaceArea]
  WA --> WS[Workspace Service]
  WS --> PLATFORM[Krista Platform / Workspace Store]

  subgraph Extension
    WA
    subgraph Shared Util
      ESP[EntityStoreProvider]
      RES[RoutingEntityStore]
    end
  end
```

**Flow**:
1. Catalog invokes **Get Workspace Details**.
2. `WorkspaceArea.getWorkspaceDetails()` calls `Workspace`.
3. `Workspace` reads workspace metadata from the platform.
4. Result is returned as a `MultiField` (`Id`, `Name`).
5. Entity-store utilities are available for future catalog requests but not used by this method.

---

## 4. Performance Characteristics & Limitations

### 4.1 Characteristics

- **Operation type**: pure read (`QUERY_SYSTEM`), no side effects.
- **Complexity**: O(1)  fixed number of method calls and map allocations.
- **External I/O**: none in `WorkspaceArea`; any I/O is handled internally by the platforms `Workspace` service.
- **Latency**: typically microseconds to low milliseconds; dominated by platform dispatch overhead.

### 4.2 Limitations

- **Non-scalable container**: `containerSpec.scalable = false`  horizontal scaling is not configured for this module.
- **Single catalog request**: only `Get Workspace Details` is exposed; other workspace operations require additional extensions or future versions.
- **Dependency sensitivity**: behavior depends on the correct availability and version of `krista-apis` and workspace services.

---

## 5. Error Scenarios

### 5.1 Catalog-Level Errors

| Scenario | Symptom | Root Cause | Mitigation |
|---------|---------|-----------|-----------|
| Request not found | `Get Workspace Details` missing in Studio | Extension jar not deployed or extension disabled | Redeploy jar, restart extension container, ensure extension is enabled |
| Signature/metadata mismatch | Method resolution or reflection errors | `extension.json` out of sync with compiled code | Rebuild module, redeploy jar, verify `extension.json` under `build/classes` |

### 5.2 Runtime / DI Errors

| Scenario | Symptom | Root Cause | Mitigation |
|---------|---------|-----------|-----------|
| DI failure for `Workspace` | 5xx error or NPE accessing `workspace` | DI container cannot supply `Workspace` bean | Verify `Workspace` is available, check platform version and classpath |
| Uninitialized workspace | `Id` or `Name` null/empty | Workspace not properly configured/bootstrapped | Verify workspace configuration in Krista, ensure workspace is active |

### 5.3 Integration / Entity Store Errors

| Scenario | Symptom | Root Cause | Mitigation |
|---------|---------|-----------|-----------|
| Entity-store init failure | Errors referencing `EntityStoreProvider` or `RoutingEntityStore` | Misconfigured shared util jar or persistence | Verify util jars on classpath, check entity-store configuration |

> Note: Entity-store failures do **not** directly affect `Get Workspace Details`, but may impact other functionality sharing the same runtime.

---

## 6. Usage & Operational Notes

- `Get Workspace Details` is **safe to retry** and can be used in high-frequency flows.
- In Studio, call it without inputs and cache `Workspace Details` in variables if used multiple times in a flow.
- When troubleshooting, always check:
  1. Extension deployment and `extension.json` contents.
  2. DI and classpath for `Workspace` and utility classes.
  3. Workspace configuration in the target environment.

