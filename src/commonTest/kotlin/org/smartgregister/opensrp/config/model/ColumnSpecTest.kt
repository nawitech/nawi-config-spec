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

class ColumnSpecTest {

  @Test
  fun cardSpec_columns_default_to_null() {
    assertNull(CardSpec(component = "TableRow").columns)
  }

  @Test
  fun columnSpec_kind_defaults_to_text() {
    assertEquals(ColumnKind.Text, ColumnSpec(header = "Test", field = "test").kind)
  }

  @Test
  fun tableList_spec_holds_its_columns() {
    val spec =
      ListSpec(
        layout = "TableList",
        card =
          CardSpec(
            component = "TableRow",
            columns =
              listOf(
                ColumnSpec(header = "Patient", field = "name", width = 250f),
                ColumnSpec(header = "Priority", field = "priority", kind = ColumnKind.Chip),
                ColumnSpec(
                  header = "Action",
                  field = "id",
                  kind = ColumnKind.Action,
                  onClick =
                    Action.LaunchQuestionnaire(params = mapOf("questionnaireId" to "lab-result")),
                ),
              ),
          ),
      )

    assertEquals("TableList", spec.layout)
    assertEquals(3, spec.card.columns?.size)
    assertEquals(ColumnKind.Chip, spec.card.columns?.get(1)?.kind)
    assertEquals(ColumnKind.Action, spec.card.columns?.get(2)?.kind)
    assertEquals(250f, spec.card.columns?.get(0)?.width)
  }

  @Test
  fun columnSpec_round_trips_through_json() {
    val column =
      ColumnSpec(
        header = "Priority",
        field = "priority",
        width = 120f,
        kind = ColumnKind.Chip,
        onClick = Action.Invoke("recordResult", FieldRef("id")),
      )
    val json = ConfigJson.encodeToString(ColumnSpec.serializer(), column)
    val decoded = ConfigJson.decodeFromString(ColumnSpec.serializer(), json)
    assertEquals(column, decoded)
  }
}
