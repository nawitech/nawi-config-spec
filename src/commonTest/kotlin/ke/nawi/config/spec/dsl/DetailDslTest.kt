/*
 * Copyright 2024-2026 Open Health Stack Foundation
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
package ke.nawi.config.spec.dsl

import ke.nawi.config.spec.model.MenuEntry
import ke.nawi.config.spec.model.ScreenSpec
import ke.nawi.config.spec.model.Section
import ke.nawi.config.spec.serialization.ConfigJson
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DetailDslTest {
  private val spec =
    screenSpec("householdProfile") {
      pivot = "HouseholdProfile"
      detail {
        header("header", "EntityHeader") {
          leading = icon("home")
          title = field("name")
          subtitle = fields("village", "identifier")
          status = statusDot("status")
        }
        actionRow("actions") {
          action("Record visit", "calendar", invoke("record-visit"))
          overflow = listOf(MenuEntry.Item("Archive", onClick = invoke("archive")))
        }
        statRow("stats") { stat("Members", field("memberCount")) }
        section("members", "Members", "Row", "HouseholdMember") {
          item {
            title = field("name")
            onClick = navigate("clientProfile", id = field("clientId"))
          }
          viewAll = navigate("householdMembers", id = field("householdId"))
        }
        fieldGrid("details", "Household details", columns = 3) {
          field("Village", "village")
          field(
            "Household",
            "householdName",
            link = navigate("householdProfile", id = field("householdId")),
          )
        }
      }
    }

  @Test
  fun dsl_builds_ordered_sections() {
    val sections = checkNotNull(spec.detail).sections
    assertEquals(5, sections.size)
    assertTrue(sections[0] is Section.HeaderSection)
    assertTrue(sections[3] is Section.ListSection)
  }

  @Test
  fun detail_round_trips_through_json() {
    val json = ConfigJson.encodeToString(ScreenSpec.serializer(), spec)
    assertEquals(spec, ConfigJson.decodeFromString(ScreenSpec.serializer(), json))
  }
}
