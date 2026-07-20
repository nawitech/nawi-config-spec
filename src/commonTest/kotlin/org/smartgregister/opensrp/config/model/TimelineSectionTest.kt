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

class TimelineSectionTest {

  @Test
  fun timelineSection_optional_fields_default_to_null() {
    val section =
      Section.TimelineSection(
        id = "history",
        state = "ObservationState",
        item = TimelineItem(date = FieldRef("date"), text = FieldRef("text")),
      )
    assertNull(section.title)
    assertNull(section.badge)
    assertNull(section.item.tone)
  }

  @Test
  fun timelineSection_round_trips_through_json() {
    val section =
      Section.TimelineSection(
        id = "history",
        title = "Community history",
        badge = "Shared record",
        state = "ObservationState",
        item =
          TimelineItem(
            date = FieldRef("recordedDate"),
            text = FieldRef("summary"),
            tone = FieldRef("severity"),
          ),
      )
    val json = ConfigJson.encodeToString(Section.serializer(), section)
    val decoded = ConfigJson.decodeFromString(Section.serializer(), json)

    assertEquals(section, decoded)
    assertEquals("Shared record", (decoded as Section.TimelineSection).badge)
    assertEquals("severity", decoded.item.tone?.field)
  }

  @Test
  fun timelineSection_deserializes_from_config_json() {
    val json =
      """
      {
        "type": "timeline",
        "id": "history",
        "title": "Community history",
        "badge": "Shared record",
        "state": "ObservationState",
        "item": {
          "date": { "field": "recordedDate" },
          "text": { "field": "summary" }
        }
      }
      """
        .trimIndent()

    val decoded = ConfigJson.decodeFromString(Section.serializer(), json)

    val section = decoded as Section.TimelineSection
    assertEquals("ObservationState", section.state)
    assertEquals("recordedDate", section.item.date.field)
    assertEquals("summary", section.item.text.field)
    assertNull(section.item.tone)
  }
}
