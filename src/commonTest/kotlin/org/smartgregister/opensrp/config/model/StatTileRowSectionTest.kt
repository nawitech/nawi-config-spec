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

class StatTileRowSectionTest {

  @Test
  fun statTile_tone_defaults_to_null() {
    assertNull(StatTile(label = "Pending results", countOf = "labPending").tone)
  }

  @Test
  fun statTileRowSection_round_trips_through_json() {
    val section =
      Section.StatTileRowSection(
        id = "stats",
        tiles =
          listOf(
            StatTile(label = "Pending results", countOf = "labPending", tone = "info"),
            StatTile(label = "Urgent", countOf = "labUrgent", tone = "critical"),
            StatTile(label = "Resulted today", countOf = "labResultedToday", tone = "success"),
          ),
      )
    val json = ConfigJson.encodeToString(Section.serializer(), section)
    val decoded = ConfigJson.decodeFromString(Section.serializer(), json)

    assertEquals(section, decoded)
    assertEquals(3, (decoded as Section.StatTileRowSection).tiles.size)
    assertEquals("labUrgent", decoded.tiles[1].countOf)
  }

  @Test
  fun statTileRowSection_deserializes_from_config_json() {
    val json =
      """
      {
        "type": "statTiles",
        "id": "stats",
        "tiles": [
          { "label": "Waiting", "countOf": "arrivalsWaiting", "tone": "warning" },
          { "label": "In consult", "countOf": "arrivalsInConsult" }
        ]
      }
      """
        .trimIndent()

    val decoded = ConfigJson.decodeFromString(Section.serializer(), json)

    val section = decoded as Section.StatTileRowSection
    assertEquals("stats", section.id)
    assertEquals(2, section.tiles.size)
    assertEquals("warning", section.tiles[0].tone)
    assertNull(section.tiles[1].tone)
  }
}
