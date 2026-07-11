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
import kotlin.test.assertIs
import org.smartgregister.opensrp.config.serialization.ConfigJson

class VisitsTasksSectionTest {

  @Test
  fun visits_tasks_section_decodes_with_default_title() {
    val json = """{"type":"visitsTasks","id":"vt"}"""
    val decoded = ConfigJson.decodeFromString(Section.serializer(), json)
    assertIs<Section.VisitsTasksSection>(decoded)
    assertEquals("vt", decoded.id)
    assertEquals("Visits & tasks", decoded.title)
  }

  @Test
  fun visits_tasks_section_round_trips_through_json() {
    val section = Section.VisitsTasksSection(id = "vt", title = "Upcoming visits")
    val json = ConfigJson.encodeToString(Section.serializer(), section)
    val decoded = ConfigJson.decodeFromString(Section.serializer(), json)
    assertEquals(section, decoded)
  }
}
