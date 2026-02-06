/*
 * Krista Extension Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>. 
 */

package app.krista.extensions.krista.api.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.krista.ksdk.workspace.Workspace;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/**
 * Unit and integration-style tests for {@link WorkspaceArea}.
 */
class WorkspaceAreaTest {

  @Test
  @DisplayName("getWorkspaceDetails returns id and name from Workspace (Mockito unit test)")
  void getWorkspaceDetailsReturnsWorkspaceIdAndName() {
    // Arrange
    Workspace workspace = Mockito.mock(Workspace.class);
    Mockito.when(workspace.getWorkspaceId()).thenReturn("ws-123");
    Mockito.when(workspace.getWorkspaceName()).thenReturn("Krista Workspace");

    WorkspaceArea workspaceArea = new WorkspaceArea(workspace);

    // Act
    Map<String, Object> result = workspaceArea.getWorkspaceDetails();

    // Assert
    assertNotNull(result, "Result map must not be null");
    assertEquals("ws-123", result.get("Id"));
    assertEquals("Krista Workspace", result.get("Name"));

    Mockito.verify(workspace, Mockito.times(1)).getWorkspaceId();
    Mockito.verify(workspace, Mockito.times(1)).getWorkspaceName();
  }

  @Test
  @DisplayName("getWorkspaceDetails maps arbitrary workspace id and name (realistic example)")
  void getWorkspaceDetailsMapsArbitraryWorkspaceIdAndName() {
    // Arrange
    Workspace workspace = Mockito.mock(Workspace.class);
    Mockito.when(workspace.getWorkspaceId()).thenReturn("ws-prod-999");
    Mockito.when(workspace.getWorkspaceName()).thenReturn("Production Workspace");

    WorkspaceArea workspaceArea = new WorkspaceArea(workspace);

    // Act
    Map<String, Object> result = workspaceArea.getWorkspaceDetails();

    // Assert
    assertNotNull(result, "Result map must not be null");
    assertEquals("ws-prod-999", result.get("Id"));
    assertEquals("Production Workspace", result.get("Name"));
  }

  @Test
  @DisplayName("getWorkspaceDetails allows empty workspace id and name without throwing")
  void getWorkspaceDetailsAllowsEmptyWorkspaceIdAndName() {
    // Arrange
    Workspace workspace = Mockito.mock(Workspace.class);
    Mockito.when(workspace.getWorkspaceId()).thenReturn("");
    Mockito.when(workspace.getWorkspaceName()).thenReturn("");

    WorkspaceArea workspaceArea = new WorkspaceArea(workspace);

    // Act
    Map<String, Object> result = workspaceArea.getWorkspaceDetails();

    // Assert
    assertNotNull(result, "Result map must not be null");
    assertEquals("", result.get("Id"));
    assertEquals("", result.get("Name"));
  }

  @Test
  @DisplayName("getWorkspaceDetails throws NPE when Workspace dependency is null")
  void getWorkspaceDetailsThrowsWhenWorkspaceIsNull() {
    // Arrange
    WorkspaceArea workspaceArea = new WorkspaceArea(null);

    // Act & Assert
    assertThrows(NullPointerException.class, workspaceArea::getWorkspaceDetails);
  }

  @Test
  @DisplayName("getWorkspaceDetails throws NPE when workspace id is null")
  void getWorkspaceDetailsThrowsWhenWorkspaceIdIsNull() {
    // Arrange
    Workspace workspace = Mockito.mock(Workspace.class);
    Mockito.when(workspace.getWorkspaceId()).thenReturn(null);
    Mockito.when(workspace.getWorkspaceName()).thenReturn("Some Name");

    WorkspaceArea workspaceArea = new WorkspaceArea(workspace);

    // Act & Assert
    assertThrows(NullPointerException.class, workspaceArea::getWorkspaceDetails);
  }

  @Test
  @DisplayName("getWorkspaceDetails throws NPE when workspace name is null")
  void getWorkspaceDetailsThrowsWhenWorkspaceNameIsNull() {
    // Arrange
    Workspace workspace = Mockito.mock(Workspace.class);
    Mockito.when(workspace.getWorkspaceId()).thenReturn("ws-xyz");
    Mockito.when(workspace.getWorkspaceName()).thenReturn(null);

    WorkspaceArea workspaceArea = new WorkspaceArea(workspace);

    // Act & Assert
    assertThrows(NullPointerException.class, workspaceArea::getWorkspaceDetails);
  }

  @Test
  @DisplayName("extension.json exposes Get Workspace Details catalog request (integration-style)")
  void extensionJsonContainsGetWorkspaceDetailsCatalogRequest() throws Exception {
    // Arrange
    try (InputStream in = WorkspaceAreaTest.class
        .getClassLoader()
        .getResourceAsStream("META-INF/krista/extension.json")) {

      // Act
      assertNotNull(in, "extension.json must be present on the test classpath");
      String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);

      // Assert - basic real-world metadata checks
      assertTrue(json.contains("\"Get Workspace Details\""),
          "extension.json must contain the catalog request name");
      assertTrue(json.contains("\"Workspace\""),
          "extension.json must contain the Workspace area");
      assertTrue(json.contains("\"Workspace Details\""),
          "extension.json must contain the Workspace Details output field");
      assertTrue(json.contains("\"fields\": \"[{ \\\"name\\\": \\\"Id\\\""),
          "extension.json must declare Id field in Workspace Details");
      assertTrue(json.contains("\\\"name\\\": \\\"Name\\\""),
          "extension.json must declare Name field in Workspace Details");
    }
  }
}

