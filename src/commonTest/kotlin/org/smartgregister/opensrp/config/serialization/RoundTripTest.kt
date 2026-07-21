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
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.smartgregister.opensrp.config.model.Action
import org.smartgregister.opensrp.config.model.CardSpec
import org.smartgregister.opensrp.config.model.Criterion
import org.smartgregister.opensrp.config.model.DetailSpec
import org.smartgregister.opensrp.config.model.FieldRef
import org.smartgregister.opensrp.config.model.Filter
import org.smartgregister.opensrp.config.model.Leading
import org.smartgregister.opensrp.config.model.ListSpec
import org.smartgregister.opensrp.config.model.ScreenSpec
import org.smartgregister.opensrp.config.model.SearchSpec
import org.smartgregister.opensrp.config.model.Section
import org.smartgregister.opensrp.config.model.Status
import org.smartgregister.opensrp.config.model.TimelineItem

class RoundTripTest {
  private val spec =
    ScreenSpec(
      id = "households",
      title = "All households",
      state = "HouseholdListItem",
      search = SearchSpec(filters = listOf(Filter("type", listOf(Criterion.Token("person"))))),
      list =
        ListSpec(
          layout = "VerticalList",
          card =
            CardSpec(
              component = "RegisterCard",
              leading = Leading.Icon("home"),
              title = FieldRef("name"),
              subtitle = listOf(FieldRef("village"), FieldRef("identifier")),
              status = Status.Dot("taskStatus"),
              onClick = Action.Navigate("householdProfile", FieldRef("householdId")),
            ),
        ),
    )

  @Test
  fun model_round_trips_through_json() {
    val json = ConfigJson.encodeToString(ScreenSpec.serializer(), spec)
    val decoded = ConfigJson.decodeFromString(ScreenSpec.serializer(), json)
    assertEquals(spec, decoded)
  }

  @Test
  fun polymorphic_types_use_the_type_discriminator() {
    val json = ConfigJson.encodeToString(ScreenSpec.serializer(), spec)
    assertContains(json, "\"type\": \"icon\"")
    assertContains(json, "\"type\": \"dot\"")
    assertContains(json, "\"type\": \"navigate\"")
  }

  @Test
  fun screen_spec_without_supporting_parses_unchanged() {
    val json = ConfigJson.encodeToString(ScreenSpec.serializer(), spec)
    val decoded = ConfigJson.decodeFromString(ScreenSpec.serializer(), json)
    assertNull(decoded.supporting)
    assertEquals(spec, decoded)
  }

  @Test
  fun supporting_detail_spec_round_trips_through_json() {
    val withSupporting =
      spec.copy(
        detail =
          DetailSpec(
            sections =
              listOf(
                Section.SummaryCardSection(id = "summary", title = "Patient summary"),
                Section.TimelineSection(
                  id = "history",
                  state = "CommunityHistory",
                  item = TimelineItem(date = FieldRef("date"), text = FieldRef("text")),
                ),
              )
          ),
        supporting =
          DetailSpec(
            sections =
              listOf(
                Section.VitalsGridSection(id = "vitals", metrics = emptyList()),
                Section.OrdersCardSection(id = "orders"),
              )
          ),
      )
    val json = ConfigJson.encodeToString(ScreenSpec.serializer(), withSupporting)
    val decoded = ConfigJson.decodeFromString(ScreenSpec.serializer(), json)
    assertEquals(withSupporting, decoded)
    assertEquals(2, decoded.supporting?.sections?.size)
  }
}
