/*
 * Copyright 2026 Open Health Stack Foundation
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.smartgregister.opensrp.config.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.encodeToString
import org.smartgregister.opensrp.config.serialization.ConfigJson

class SyncSpecSerializationTest {
  @Test
  fun legacyBlockDeserializesWithDefaults() {
    // Legacy sync block: intervalMinutes + strategy only, before the scoped resource list.
    val json = """{"intervalMinutes":30,"strategy":["Location"]}"""
    val spec = ConfigJson.decodeFromString<SyncSpec>(json)
    assertEquals(30, spec.intervalMinutes)
    assertEquals(listOf("Location"), spec.strategy)
    // new fields default sensibly
    assertEquals(listOf(SyncMode.BulkExport, SyncMode.Reference), spec.modes)
    assertEquals(ScopeSource.PractitionerOrganization, spec.scope.source)
    assertEquals(ExportLevel.Patient, spec.scope.exportLevel)
    assertEquals(HierarchyMode.MaterializedAncestor, spec.scope.hierarchyMode)
    assertEquals(100, spec.scope.expansionChunkSize)
    assertTrue(spec.resources.isEmpty())
    assertEquals(500, spec.upload.bundleSize)
    assertEquals(HttpCreate.PUT, spec.upload.createMethod)
    assertEquals(DEFAULT_CLIENT_ID_SYSTEM, spec.upload.clientIdSystem)
    assertEquals(DeleteChannel.History, spec.deletes.via)
    assertTrue(spec.deletes.propagate)
    assertTrue(spec.conflicts.emitDetectedIssue)
    assertEquals(null, spec.exportWhenStalerThanMinutes)
  }

  @Test
  fun bareMinimumOnlyIntervalDeserializes() {
    val spec = ConfigJson.decodeFromString<SyncSpec>("""{"intervalMinutes":15}""")
    assertEquals(15, spec.intervalMinutes)
    assertTrue(spec.strategy.isEmpty())
  }

  @Test
  fun unknownKeysAreIgnored() {
    val spec =
      ConfigJson.decodeFromString<SyncSpec>(
        """{"intervalMinutes":30,"legacyGarbage":true,"whatever":[1,2]}"""
      )
    assertEquals(30, spec.intervalMinutes)
  }

  @Test
  fun fullSpecRoundTrips() {
    val original =
      SyncSpec(
        intervalMinutes = 720,
        modes = listOf(SyncMode.BulkExport, SyncMode.Reference),
        exportWhenStalerThanMinutes = 1440,
        scope =
          SyncScope(
            source = ScopeSource.PractitionerLocationHierarchy,
            hierarchyMode = HierarchyMode.DescendantExpansion,
            exportLevel = ExportLevel.Group,
            groupId = "kibera",
            expansionChunkSize = 50,
          ),
        resources =
          listOf(
            SyncResource(
              "Questionnaire",
              ScopeClass.Wholesale,
              direction = SyncDirection.DownloadOnly,
            ),
            SyncResource("Patient", ScopeClass.OwnedReference, scopeParam = "organization"),
            SyncResource("Group", ScopeClass.OwnedReference, scopeParam = "member.organization"),
            SyncResource(
              "Observation",
              ScopeClass.Compartment,
              scopeParam = "patient.organization",
            ),
            SyncResource(
              "Device",
              ScopeClass.Custom,
              query = "Device?organization={scope}&_lastUpdated=gt{since}",
            ),
            SyncResource(
              "Location",
              ScopeClass.IdSet,
              direction = SyncDirection.DownloadOnly,
              export = false,
            ),
          ),
        upload =
          UploadSpec(
            bundleSize = 250,
            createMethod = HttpCreate.POST,
            clientIdSystem = "urn:example:client-id",
          ),
        download = DownloadSpec(pageSize = 100, maxPagesPerType = 10),
        deletes =
          DeleteSpec(propagate = true, via = DeleteChannel.Export, reconcileFullSnapshot = true),
        conflicts = ConflictSpec(emitDetectedIssue = false),
      )
    val restored = ConfigJson.decodeFromString<SyncSpec>(ConfigJson.encodeToString(original))
    assertEquals(original, restored)
  }

  @Test
  fun enumsSerializeByName() {
    val json = ConfigJson.encodeToString(SyncResource("Observation", ScopeClass.Compartment))
    assertTrue(json.contains("\"Compartment\""), json) // by name, not ordinal
  }
}
