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
package ke.nawi.config.spec.model

import kotlinx.serialization.Serializable

/**
 * Deployment sync configuration. Tag-free: scope derives from real references (organization,
 * location hierarchy, patient compartment), never `meta.tag`. All fields past [intervalMinutes]
 * default so legacy `{intervalMinutes, strategy}` blocks still deserialize.
 *
 * [intervalMinutes] is the background cadence (community slow, facility fast). [modes] are the
 * allowed sync modes, chosen per cycle from watermark state. [exportWhenStalerThanMinutes] switches
 * a watermark older than it to a bulk incremental `$export?_since` instead of a `_lastUpdated`
 * crawl; null exports only when no watermark exists. [resources] is the ordered allow-list of types
 * to sync (empty syncs nothing); [strategy] is its legacy predecessor. [liveIntervalMinutes] is the
 * cadence of a browser tab while it is open and visible.
 */
@Serializable
data class SyncSpec(
  val intervalMinutes: Int,
  val strategy: List<String> = emptyList(),
  val modes: List<SyncMode> = listOf(SyncMode.BulkExport, SyncMode.Reference),
  val exportWhenStalerThanMinutes: Int? = null,
  val scope: SyncScope = SyncScope(),
  val resources: List<SyncResource> = emptyList(),
  val upload: UploadSpec = UploadSpec(),
  val download: DownloadSpec = DownloadSpec(),
  val deletes: DeleteSpec = DeleteSpec(),
  val conflicts: ConflictSpec = ConflictSpec(),
  val liveIntervalMinutes: Int = 2,
)

/**
 * Sync modes: [BulkExport] (`$export`, full without a watermark, incremental with one) and
 * [Reference] (`_lastUpdated` deltas).
 */
@Serializable
enum class SyncMode {
  BulkExport,
  Reference,
}

/**
 * How the catchment scope key is derived at runtime. [groupId] applies only to
 * [ScopeSource.ExplicitGroup]; [exportLevel] sets the bulk `$export` level (Patient =
 * checker-scoped, Group = a maintained roster); [hierarchyMode] and [expansionChunkSize] apply only
 * to [ScopeSource.PractitionerLocationHierarchy].
 */
@Serializable
data class SyncScope(
  val source: ScopeSource = ScopeSource.PractitionerOrganization,
  val groupId: String? = null,
  val exportLevel: ExportLevel = ExportLevel.Patient,
  val hierarchyMode: HierarchyMode = HierarchyMode.MaterializedAncestor,
  val expansionChunkSize: Int = 100,
)

@Serializable
enum class ScopeSource {
  PractitionerOrganization,
  PractitionerOrganizationHierarchy,
  PractitionerLocation,
  PractitionerLocationHierarchy,
  ExplicitGroup,
}

@Serializable
enum class ExportLevel {
  System,
  Patient,
  Group,
}

@Serializable
enum class HierarchyMode {
  MaterializedAncestor,
  DescendantExpansion,
}

/**
 * One synced resource type and its scoping, in sync order. [scopeParam] is the scoping search param
 * (chained `patient.organization` for Compartment, the own param for OwnedReference). [export]
 * includes the type in the Group `$export` `_type` set (Compartment types only). [count] is the
 * delta page size. [query] is a raw FHIR template with `{scope}`/`{since}`, for the Custom class.
 */
@Serializable
data class SyncResource(
  val type: String,
  val scopeClass: ScopeClass,
  val scopeParam: String = "",
  val dimension: ScopeDimension? = null,
  val direction: SyncDirection = SyncDirection.Bidirectional,
  val export: Boolean = true,
  val count: Int = 500,
  val query: String? = null,
)

@Serializable
enum class ScopeClass {
  Compartment,
  OwnedReference,
  IdSet,
  Wholesale,
  Custom,
  Excluded,
}

/**
 * The catchment dimension a resource's scope value is drawn from. Usually inferred from
 * [SyncResource.scopeParam] (a param containing `location`/`practitioner`/`care-team` picks that
 * dimension, else organization); set explicitly only when the param name doesn't reveal it, e.g. a
 * `List` scoped by `subject` over locations.
 */
@Serializable
enum class ScopeDimension {
  Organization,
  Location,
  Practitioner,
  CareTeam,
}

@Serializable
enum class SyncDirection {
  Bidirectional,
  DownloadOnly,
  UploadOnly,
}

/**
 * System of the tag a locally created resource carries its own local id under, unless overridden.
 */
const val DEFAULT_CLIENT_ID_SYSTEM = "urn:opensrp:client-id"

/**
 * @param mode [UploadMode.Bundle] sends transaction bundles (opensrp/HAPI); [UploadMode.Individual]
 *   sends one request per change (Medplum): a conditional POST create on [clientIdSystem], matched
 *   through a `meta.tag` the store stamps with the local id, and a PATCH update with `If-Match`.
 * @param bundleSize resources per transaction; applies to [UploadMode.Bundle] only.
 * @param createMethod PUT addresses the resource's own id and so cannot duplicate on a replayed
 *   upload; POST needs [clientIdSystem] to match a replay against. Applies to [UploadMode.Bundle]
 *   only; an [UploadMode.Individual] spec must use POST.
 * @param clientIdSystem system of the tag carrying a locally created resource's id, which POST
 *   creates are sent conditionally on.
 */
@Serializable
data class UploadSpec(
  val mode: UploadMode = UploadMode.Bundle,
  val bundleSize: Int = 500,
  val createMethod: HttpCreate = HttpCreate.PUT,
  val clientIdSystem: String = DEFAULT_CLIENT_ID_SYSTEM,
)

@Serializable
enum class UploadMode {
  Bundle,
  Individual,
}

@Serializable
enum class HttpCreate {
  PUT,
  POST,
}

@Serializable
data class DownloadSpec(
  val pageSize: Int = 200,
  val maxPagesPerType: Int = 0,
  /** Seconds behind the server clock a watermark may reach; covers late-visible commits. */
  val stabilityLagSeconds: Int = 60,
)

@Serializable
data class DeleteSpec(
  val propagate: Boolean = true,
  val via: DeleteChannel = DeleteChannel.History,
  /**
   * Opt-in backstop: after a FULL export, purge locally-held ids of that type absent from the
   * snapshot.
   */
  val reconcileFullSnapshot: Boolean = false,
  /** History pages one cycle may walk per type; a capped walk resumes next cycle. */
  val maxPagesPerCycle: Int = 50,
)

@Serializable
enum class DeleteChannel {
  History,
  Export,
}

@Serializable data class ConflictSpec(val emitDetectedIssue: Boolean = true)
