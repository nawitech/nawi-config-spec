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
package dev.ohs.opensrp.config

import dev.ohs.opensrp.config.dsl.applicationSpec
import dev.ohs.opensrp.config.dsl.screen
import dev.ohs.opensrp.config.dsl.themeRef
import dev.ohs.opensrp.config.model.ApplicationSpec
import dev.ohs.opensrp.config.model.Destination
import dev.ohs.opensrp.config.serialization.ConfigJson
import kotlin.test.Test
import kotlin.test.assertEquals

class ApplicationTest {
  private val app = applicationSpec {
    appId = "opensrp-v3-demo"
    title = "OpenSRP"
    theme = themeRef("opensrp-default")
    languages = listOf("en", "sw")
    sync {
      intervalMinutes = 30
      strategy = listOf("Location", "Organization")
    }
    navigation = "main"
    startDestination = screen("households")
    profileSource(name = "user.name", role = "user.role")
  }

  @Test
  fun dsl_builds_application() {
    assertEquals("opensrp-v3-demo", app.appId)
    assertEquals(Destination.Screen("households"), app.startDestination)
    assertEquals(30, app.sync.intervalMinutes)
    assertEquals("user.name", app.profileSource?.name)
  }

  @Test
  fun application_round_trips_through_json() {
    val json = ConfigJson.encodeToString(ApplicationSpec.serializer(), app)
    assertEquals(app, ConfigJson.decodeFromString(ApplicationSpec.serializer(), json))
  }
}
