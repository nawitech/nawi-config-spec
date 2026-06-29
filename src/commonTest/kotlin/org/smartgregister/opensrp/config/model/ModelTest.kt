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

class ModelTest {
  @Test
  fun households_list_spec_holds_its_parts() {
    val spec =
      ScreenSpec(
        id = "households",
        title = "All households",
        state = "HouseholdListItem",
        search =
          SearchSpec(
            filters = listOf(Filter("type", listOf(Criterion.Token("person")))),
            sort = Sort("_lastUpdated", SortOrder.DESC),
            pageSize = 20,
            text = TextSearch(on = listOf("name", "identifier")),
          ),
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

    assertEquals("RegisterCard", spec.list?.card?.component)
    assertEquals(BoolOp.OR, spec.search.filters.first().operation)
    assertEquals(SearchMode.COLLECTION, spec.search.mode)
  }
}
