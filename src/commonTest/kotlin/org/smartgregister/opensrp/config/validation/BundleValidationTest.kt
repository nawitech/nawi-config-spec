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
package org.smartgregister.opensrp.config.validation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.smartgregister.opensrp.config.dsl.action
import org.smartgregister.opensrp.config.dsl.applicationSpec
import org.smartgregister.opensrp.config.dsl.countOf
import org.smartgregister.opensrp.config.dsl.field
import org.smartgregister.opensrp.config.dsl.navigationSpec
import org.smartgregister.opensrp.config.dsl.screen
import org.smartgregister.opensrp.config.dsl.screenSpec
import org.smartgregister.opensrp.config.dsl.themeRef
import org.smartgregister.opensrp.config.model.ConfigBundle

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
            title = "OpenSRP"
            theme = themeRef("t")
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
            title = "OpenSRP"
            theme = themeRef("t")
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
}
