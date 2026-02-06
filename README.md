# Krista Extension Extension for Krista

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



## License

This project is licensed under the **GNU General Public License v3.0**.

```
Krista Extension Extension for Krista
Copyright (C) 2025 Krista Software

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
```

For the full license text, see the [LICENSE](LICENSE) file or visit https://www.gnu.org/licenses/gpl-3.0.html.
