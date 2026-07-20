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

class SummaryVitalsSectionTest {

  @Test
  fun summaryCardSection_optional_fields_default_to_empty() {
    val section = Section.SummaryCardSection(id = "summary")
    assertNull(section.title)
    assertNull(section.name)
    assertEquals(emptyList(), section.subtitle)
    assertEquals(emptyList(), section.chips)
    assertEquals(emptyList(), section.facts)
  }

  @Test
  fun summaryCardSection_round_trips_through_json() {
    val section =
      Section.SummaryCardSection(
        id = "summary",
        title = "Patient summary",
        name = FieldRef("patientName"),
        subtitle = listOf(FieldRef("age"), FieldRef("gender"), FieldRef("patientId")),
        chips = listOf(FieldRef("referredBy")),
        facts =
          listOf(
            GridField(label = "Village", field = "village"),
            GridField(
              label = "CHW",
              field = "chwName",
              link = Action.Navigate(screen = "chwDetail", id = FieldRef("chwId")),
            ),
          ),
      )
    val json = ConfigJson.encodeToString(Section.serializer(), section)
    val decoded = ConfigJson.decodeFromString(Section.serializer(), json)

    assertEquals(section, decoded)
    assertEquals(2, (decoded as Section.SummaryCardSection).facts.size)
    assertEquals("chwId", (decoded.facts[1].link as Action.Navigate).id?.field)
  }

  @Test
  fun summaryCardSection_deserializes_from_config_json() {
    val json =
      """
      {
        "type": "summaryCard",
        "id": "summary",
        "name": { "field": "patientName" },
        "chips": [ { "field": "referredBy" } ],
        "facts": [
          { "label": "Village", "field": "village" },
          { "label": "Reason", "field": "reasonForVisit" }
        ]
      }
      """
        .trimIndent()

    val decoded = ConfigJson.decodeFromString(Section.serializer(), json)

    val section = decoded as Section.SummaryCardSection
    assertEquals("patientName", section.name?.field)
    assertEquals(1, section.chips.size)
    assertEquals(2, section.facts.size)
    assertNull(section.title)
  }

  @Test
  fun vitalMetric_abnormalWhen_defaults_to_null() {
    assertNull(VitalMetric(label = "Pulse", value = FieldRef("pulse")).abnormalWhen)
  }

  @Test
  fun vitalsGridSection_round_trips_through_json() {
    val section =
      Section.VitalsGridSection(
        id = "vitals",
        title = "Vitals",
        columns = 5,
        metrics =
          listOf(
            VitalMetric(label = "Temp", value = FieldRef("temp"), abnormalWhen = ">38"),
            VitalMetric(label = "Resp", value = FieldRef("resp")),
          ),
      )
    val json = ConfigJson.encodeToString(Section.serializer(), section)
    val decoded = ConfigJson.decodeFromString(Section.serializer(), json)

    assertEquals(section, decoded)
    assertEquals(5, (decoded as Section.VitalsGridSection).columns)
    assertEquals(">38", decoded.metrics[0].abnormalWhen)
    assertNull(decoded.metrics[1].abnormalWhen)
  }

  @Test
  fun vitalsGridSection_deserializes_from_config_json_with_default_columns() {
    val json =
      """
      {
        "type": "vitalsGrid",
        "id": "vitals",
        "metrics": [
          { "label": "Temp", "value": { "field": "temp" }, "abnormalWhen": ">38" },
          { "label": "SpO2", "value": { "field": "spo2" }, "abnormalWhen": "<95" }
        ]
      }
      """
        .trimIndent()

    val decoded = ConfigJson.decodeFromString(Section.serializer(), json)

    val section = decoded as Section.VitalsGridSection
    assertEquals(2, section.columns)
    assertEquals(2, section.metrics.size)
    assertEquals("<95", section.metrics[1].abnormalWhen)
  }
}
