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
package org.smartgregister.opensrp.config.serialization

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.smartgregister.opensrp.config.model.ConfigBundle

class ConfigBundleLoaderTest {

  @Test
  fun loads_minimal_json_into_config_bundle() {
    val json = """{"screens":[]}"""
    val bundle = loadConfigBundle(json)
    assertNotNull(bundle)
    assertEquals(emptyList(), bundle.screens)
    assertEquals(emptyList(), bundle.navigation)
  }

  @Test
  fun loads_bundle_with_screen_and_navigation() {
    val json =
      """
      {
        "screens": [{"id":"households","title":"All households"}],
        "navigation": [{"id":"main","groups":[]}]
      }
      """
        .trimIndent()
    val bundle = loadConfigBundle(json)
    assertEquals(1, bundle.screens.size)
    assertEquals("households", bundle.screens.first().id)
    assertEquals(1, bundle.navigation.size)
    assertEquals("main", bundle.navigation.first().id)
  }

  @Test
  fun round_trips_config_bundle() {
    val original = ConfigBundle(screens = emptyList(), navigation = emptyList(), application = null)
    val json = ConfigJson.encodeToString(ConfigBundle.serializer(), original)
    val loaded = loadConfigBundle(json)
    assertEquals(original, loaded)
  }
}
