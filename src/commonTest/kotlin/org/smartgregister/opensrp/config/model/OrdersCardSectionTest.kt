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

class OrdersCardSectionTest {

  @Test
  fun ordersCardSection_optional_fields_default_to_null_or_empty() {
    val section = Section.OrdersCardSection(id = "orders")

    assertNull(section.title)
    assertEquals(emptyList(), section.actions)
    assertNull(section.ordersState)
    assertNull(section.ordersItem)
  }

  @Test
  fun ordersCardSection_round_trips_through_json() {
    val section =
      Section.OrdersCardSection(
        id = "orders",
        title = "Place orders",
        actions =
          listOf(
            ActionItem(
              label = "Order lab test",
              icon = "add",
              onClick =
                Action.LaunchQuestionnaire(
                  params = mapOf("questionnaireId" to "place-lab-order", "subjectId" to "id")
                ),
            ),
            ActionItem(
              label = "Prescribe medication",
              icon = "add",
              onClick =
                Action.LaunchQuestionnaire(
                  params = mapOf("questionnaireId" to "place-medication-order", "subjectId" to "id")
                ),
            ),
            ActionItem(
              label = "Refer",
              icon = "add",
              onClick =
                Action.LaunchQuestionnaire(
                  params = mapOf("questionnaireId" to "referral", "subjectId" to "id")
                ),
            ),
          ),
        ordersState = "OrderState",
        ordersItem =
          OrderRowItem(
            title = FieldRef("orderTitle"),
            subtitle = FieldRef("orderSubtitle"),
            status = FieldRef("orderStatus"),
          ),
      )

    val json = ConfigJson.encodeToString(Section.serializer(), section)
    val decoded = ConfigJson.decodeFromString(Section.serializer(), json)

    assertEquals(section, decoded)
    assertEquals("Place orders", (decoded as Section.OrdersCardSection).title)
    assertEquals(3, decoded.actions.size)
    assertEquals("OrderState", decoded.ordersState)
    assertEquals("orderStatus", decoded.ordersItem?.status?.field)
  }

  @Test
  fun ordersCardSection_deserializes_from_config_json() {
    val json =
      """
      {
        "type": "ordersCard",
        "id": "orders",
        "title": "Place orders",
        "actions": [
          {
            "label": "Order lab test",
            "icon": "add",
            "onClick": {
              "type": "launchQuestionnaire",
              "params": { "questionnaireId": "place-lab-order", "subjectId": "id" }
            }
          }
        ],
        "ordersState": "OrderState",
        "ordersItem": {
          "title": { "field": "orderTitle" },
          "status": { "field": "orderStatus" }
        }
      }
      """
        .trimIndent()

    val decoded = ConfigJson.decodeFromString(Section.serializer(), json)

    val section = decoded as Section.OrdersCardSection
    assertEquals("OrderState", section.ordersState)
    assertEquals("orderTitle", section.ordersItem?.title?.field)
    assertNull(section.ordersItem?.subtitle)
    assertEquals(1, section.actions.size)
    assertEquals(
      "place-lab-order",
      (section.actions.single().onClick as Action.LaunchQuestionnaire).questionnaireId,
    )
  }
}
