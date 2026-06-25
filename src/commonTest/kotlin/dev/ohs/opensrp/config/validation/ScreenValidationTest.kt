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
package dev.ohs.opensrp.config.validation

import dev.ohs.opensrp.config.dsl.field
import dev.ohs.opensrp.config.dsl.fields
import dev.ohs.opensrp.config.dsl.icon
import dev.ohs.opensrp.config.dsl.navigate
import dev.ohs.opensrp.config.dsl.screenSpec
import dev.ohs.opensrp.config.dsl.statusDot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ScreenValidationTest {
  private val catalog =
    Catalog(
      states =
        mapOf(
          "HouseholdListItem" to
            setOf("name", "village", "identifier", "memberCount", "taskStatus", "householdId")
        ),
      viewTypes = setOf("VerticalList", "RegisterCard"),
      searchParams =
        mapOf("HouseholdListItem" to setOf("type", "_lastUpdated", "name", "identifier")),
    )
  private val validator = ConfigValidator(catalog)

  private fun households() =
    screenSpec("households") {
      state = "HouseholdListItem"
      search {
        filter("type") { token("person") }
        sort("_lastUpdated")
        text("name", "identifier")
      }
      list {
        layout = "VerticalList"
        card("RegisterCard") {
          leading = icon("home")
          title = field("name")
          subtitle = fields("village", "identifier", "memberCount")
          status = statusDot("taskStatus")
          onClick = navigate("householdProfile", id = field("householdId"))
        }
      }
    }

  @Test
  fun valid_screen_has_no_issues() {
    val issues =
      validator.validateScreen(households(), screenIds = setOf("households", "householdProfile"))
    assertEquals(emptyList(), issues)
  }

  @Test
  fun unknown_state_field_viewtype_param_and_navigate_are_flagged() {
    val broken =
      screenSpec("households") {
        state = "NopeState"
        search { filter("madeUpParam") { token("x") } }
        list {
          layout = "VerticalList"
          card("MysteryCard") {
            title = field("ghostField")
            onClick = navigate("noSuchScreen")
          }
        }
      }
    val issues = validator.validateScreen(broken, screenIds = setOf("households"))
    val messages = issues.map { it.message }
    assertTrue(messages.any { it.contains("unknown state 'NopeState'") })
    assertTrue(messages.any { it.contains("unknown ViewType 'MysteryCard'") })
    assertTrue(messages.any { it.contains("unknown field 'ghostField'") })
    assertTrue(messages.any { it.contains("unknown search param 'madeUpParam'") })
    assertTrue(messages.any { it.contains("navigate target 'noSuchScreen'") })
  }
}
