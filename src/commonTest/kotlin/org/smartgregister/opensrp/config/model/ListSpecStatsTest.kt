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
import kotlin.test.assertNull
import org.smartgregister.opensrp.config.serialization.ConfigJson

class ListSpecStatsTest {

  @Test
  fun listSpec_stats_defaults_to_null() {
    val list = ListSpec(layout = "TableList", card = CardSpec(component = "TableRow"))
    assertNull(list.stats)
  }

  @Test
  fun listSpec_without_stats_still_parses() {
    val json =
      """
      {
        "layout": "TableList",
        "card": { "component": "TableRow" }
      }
      """
        .trimIndent()

    val decoded = ConfigJson.decodeFromString(ListSpec.serializer(), json)

    assertNull(decoded.stats)
  }

  @Test
  fun listSpec_stats_round_trips_through_json() {
    val list =
      ListSpec(
        layout = "TableList",
        card = CardSpec(component = "TableRow"),
        stats =
          listOf(
            StatTile(label = "Pending", countOf = "lab-queue", tone = "info"),
            StatTile(label = "Urgent", countOf = "lab-queue-urgent", tone = "critical"),
            StatTile(
              label = "Resulted today",
              countOf = "lab-queue-resulted-today",
              tone = "success",
            ),
          ),
      )

    val json = ConfigJson.encodeToString(ListSpec.serializer(), list)
    val decoded = ConfigJson.decodeFromString(ListSpec.serializer(), json)

    assertEquals(list, decoded)
    assertEquals(3, decoded.stats?.size)
    assertEquals("lab-queue-urgent", decoded.stats?.get(1)?.countOf)
  }
}
