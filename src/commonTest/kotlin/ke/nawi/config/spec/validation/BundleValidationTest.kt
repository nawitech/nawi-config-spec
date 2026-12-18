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
package ke.nawi.config.spec.validation

import ke.nawi.config.spec.dsl.action
import ke.nawi.config.spec.dsl.applicationSpec
import ke.nawi.config.spec.dsl.countOf
import ke.nawi.config.spec.dsl.field
import ke.nawi.config.spec.dsl.navigationSpec
import ke.nawi.config.spec.dsl.screen
import ke.nawi.config.spec.dsl.screenSpec
import ke.nawi.config.spec.model.ConfigBundle
import ke.nawi.config.spec.model.DashboardSpec
import ke.nawi.config.spec.model.HttpCreate
import ke.nawi.config.spec.model.KpiTile
import ke.nawi.config.spec.model.ScopeClass
import ke.nawi.config.spec.model.ScreenSpec
import ke.nawi.config.spec.model.SyncResource
import ke.nawi.config.spec.model.SyncSpec
import ke.nawi.config.spec.model.UploadMode
import ke.nawi.config.spec.model.UploadSpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class BundleValidationTest {
  private val catalog =
    Catalog(
      states = mapOf("HouseholdListItem" to setOf("name", "householdId")),
      viewTypes = setOf("VerticalList", "RegisterCard"),
      searchParams = mapOf("HouseholdListItem" to setOf("type")),
    )
  private val validator = ConfigValidator(catalog)

  private fun households() =
    screenSpec("households") {
      state = "HouseholdListItem"
      search { filter("type") { token("person") } }
      list {
        layout = "VerticalList"
        card("RegisterCard") { title = field("name") }
      }
    }

  @Test
  fun valid_bundle_has_no_issues() {
    val bundle =
      ConfigBundle(
        application =
          applicationSpec {
            appId = "demo"
            sync { intervalMinutes = 30 }
            navigation = "main"
            startDestination = screen("households")
          },
        navigation =
          listOf(
            navigationSpec("main") {
              group("registers", "Registers") {
                item(
                  "households",
                  "All households",
                  "home",
                  badge = countOf("households"),
                  destination = screen("households"),
                )
              }
            }
          ),
        screens = listOf(households()),
      )
    assertEquals(emptyList(), validator.validate(bundle))
  }

  @Test
  fun dangling_destination_badge_and_nav_ref_are_flagged() {
    val bundle =
      ConfigBundle(
        application =
          applicationSpec {
            appId = "demo"
            sync { intervalMinutes = 30 }
            navigation = "ghostNav"
            startDestination = screen("nowhere")
          },
        navigation =
          listOf(
            navigationSpec("main") {
              group("registers", "Registers") {
                item(
                  "sick",
                  "Sick",
                  "sick",
                  badge = countOf("missingScreen"),
                  destination = screen("missingScreen"),
                )
              }
              footer { item("x", "X", "x", onClick = action("noop")) }
            }
          ),
        screens = listOf(households()),
      )
    val messages = validator.validate(bundle).map { it.message }
    assertTrue(messages.any { it.contains("destination screen 'missingScreen'") })
    assertTrue(messages.any { it.contains("badge countOf 'missingScreen'") })
    assertTrue(messages.any { it.contains("application navigation 'ghostNav'") })
    assertTrue(messages.any { it.contains("start destination 'nowhere'") })
  }

  @Test
  fun duplicate_screen_ids_are_flagged() {
    val bundle = ConfigBundle(screens = listOf(households(), households()))
    assertTrue(
      validator.validate(bundle).any { it.message.contains("duplicate screen id 'households'") }
    )
  }

  @Test
  fun reportsNameKnownStatesOrRegistersAndDashboardsNameKnownReports() {
    val reports =
      listOf(
        buildJsonObject {
          put("name", "householdsTotal")
          put("source", "HouseholdListItem")
        },
        buildJsonObject {
          put("name", "householdsRegistered")
          put("source", "households")
        },
        buildJsonObject {
          put("name", "womenTotal")
          put("source", "WomenSummaryState")
        },
      )
    val dashboard =
      ScreenSpec(
        id = "reports",
        dashboard =
          DashboardSpec(
            kpis =
              listOf(
                KpiTile(report = "householdsTotal", measure = "count", label = "Households"),
                KpiTile(report = "ancTotal", measure = "count", label = "ANC"),
              )
          ),
      )
    val issues =
      validator.validateReports(
        ConfigBundle(
          screens = listOf(dashboard, ScreenSpec(id = "households", state = "HouseholdListItem")),
          reports = reports,
        )
      )
    assertEquals(
      listOf("unknown state or register 'WomenSummaryState'", "unknown report 'ancTotal'"),
      issues.map { it.message },
    )
  }

  @Test
  fun scopedSyncEntriesMustNameTheirParam() {
    val sync =
      SyncSpec(
        intervalMinutes = 30,
        resources =
          listOf(
            SyncResource("QuestionnaireResponse", ScopeClass.Compartment, "patient.organization"),
            SyncResource("QuestionnaireResponse", ScopeClass.OwnedReference, "author"),
            SyncResource("Observation", ScopeClass.Compartment),
            SyncResource("Practitioner", ScopeClass.Wholesale),
            SyncResource("QuestionnaireResponse", ScopeClass.OwnedReference, "author"),
          ),
      )

    assertEquals(
      listOf(
        "Observation (Compartment) names no scopeParam",
        "QuestionnaireResponse is declared twice with scopeParam 'author'",
      ),
      validator.validateSyncResources(sync, "sync").map { it.message },
    )
  }

  @Test
  fun individualUploadCannotCreateWithPut() {
    fun issues(upload: UploadSpec) =
      validator.validateSyncResources(SyncSpec(intervalMinutes = 30, upload = upload), "sync").map {
        it.message
      }

    assertEquals(emptyList(), issues(UploadSpec()))
    assertEquals(
      emptyList(),
      issues(UploadSpec(mode = UploadMode.Individual, createMethod = HttpCreate.POST)),
    )
    assertEquals(
      listOf("Individual upload cannot create with PUT; use POST"),
      issues(UploadSpec(mode = UploadMode.Individual)),
    )
  }
}
