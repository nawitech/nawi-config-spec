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
package org.smartgregister.opensrp.config

import kotlin.test.Test
import kotlin.test.assertEquals
import org.smartgregister.opensrp.config.dsl.action
import org.smartgregister.opensrp.config.dsl.countOf
import org.smartgregister.opensrp.config.dsl.navigationSpec
import org.smartgregister.opensrp.config.dsl.screen
import org.smartgregister.opensrp.config.model.Destination
import org.smartgregister.opensrp.config.model.NavigationSpec
import org.smartgregister.opensrp.config.serialization.ConfigJson

class NavigationTest {
  private val nav =
    navigationSpec("main") {
      primaryAction("Register household", "add", action("register-household"))
      group("registers", "Registers") {
        item(
          "households",
          "All households",
          "home",
          badge = countOf("households"),
          destination = screen("households"),
        )
        item(
          "ancClients",
          "ANC clients",
          "pregnant",
          badge = countOf("ancClients"),
          destination = screen("ancClients"),
        )
      }
      footer {
        item("settings", "Settings", "settings", destination = screen("settings"))
        item("transferData", "Transfer data", "sync", onClick = action("transfer-data"))
      }
    }

  @Test
  fun dsl_builds_navigation() {
    assertEquals("main", nav.id)
    assertEquals(1, nav.groups.size)
    assertEquals(2, nav.groups.first().items.size)
    assertEquals(Destination.Screen("households"), nav.groups.first().items.first().destination)
    assertEquals("households", nav.groups.first().items.first().badge?.countOf)
    assertEquals(true, nav.showSyncStatus)
  }

  @Test
  fun navigation_round_trips_through_json() {
    val json = ConfigJson.encodeToString(NavigationSpec.serializer(), nav)
    assertEquals(nav, ConfigJson.decodeFromString(NavigationSpec.serializer(), json))
  }
}
