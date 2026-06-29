/*
 * Copyright 2024-2026 Open Health Stack Foundation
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
package org.smartgregister.opensrp.config.dsl

import kotlin.test.Test
import kotlin.test.assertEquals
import org.smartgregister.opensrp.config.model.Action
import org.smartgregister.opensrp.config.model.BoolOp
import org.smartgregister.opensrp.config.model.Criterion
import org.smartgregister.opensrp.config.model.FieldRef
import org.smartgregister.opensrp.config.model.Leading
import org.smartgregister.opensrp.config.model.ScreenSpec
import org.smartgregister.opensrp.config.model.SortOrder
import org.smartgregister.opensrp.config.model.Status
import org.smartgregister.opensrp.config.serialization.ConfigJson

class ScreenSpecDslTest {
  @Test
  fun dsl_builds_the_expected_model() {
    val spec =
      screenSpec("households") {
        title = "All households"
        state = "HouseholdListItem"
        search {
          filter("type") { token("person") }
          sort("_lastUpdated", SortOrder.DESC)
          page(size = 20)
          text("name", "identifier")
        }
        list {
          layout = "VerticalList"
          card("RegisterCard") {
            leading = icon("home")
            title = field("name")
            subtitle = fields("village", "identifier")
            status = statusDot("taskStatus")
            onClick = navigate("householdProfile", id = field("householdId"))
          }
        }
      }

    assertEquals("households", spec.id)
    assertEquals("HouseholdListItem", spec.state)
    assertEquals("RegisterCard", spec.list?.card?.component)
    assertEquals(Leading.Icon("home"), spec.list?.card?.leading)
    assertEquals(listOf(FieldRef("village"), FieldRef("identifier")), spec.list?.card?.subtitle)
    assertEquals(Status.Dot("taskStatus"), spec.list?.card?.status)
    assertEquals(
      Action.Navigate("householdProfile", FieldRef("householdId")),
      spec.list?.card?.onClick,
    )
    assertEquals(20, spec.search.pageSize)
    assertEquals(SortOrder.DESC, spec.search.sort?.order)
    assertEquals(BoolOp.OR, spec.search.filters.first().operation)
    assertEquals(listOf(Criterion.Token("person")), spec.search.filters.first().criteria)
  }

  @Test
  fun dsl_output_round_trips_through_json() {
    val spec =
      screenSpec("households") {
        state = "HouseholdListItem"
        list {
          layout = "VerticalList"
          card("RegisterCard") { title = field("name") }
        }
      }
    val json = ConfigJson.encodeToString(ScreenSpec.serializer(), spec)
    val decoded = ConfigJson.decodeFromString(ScreenSpec.serializer(), json)
    assertEquals(spec, decoded)
  }
}
