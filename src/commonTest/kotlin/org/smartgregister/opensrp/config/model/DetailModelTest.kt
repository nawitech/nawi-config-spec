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
import kotlin.test.assertTrue

class DetailModelTest {
  @Test
  fun detail_holds_ordered_sections() {
    val detail =
      DetailSpec(
        sections =
          listOf(
            Section.HeaderSection(
              id = "header",
              component = "EntityHeader",
              leading = Leading.Icon("home"),
              title = FieldRef("name"),
              subtitle = listOf(FieldRef("village"), FieldRef("identifier")),
              status = Status.Dot("status"),
            ),
            Section.ActionRowSection(
              id = "actions",
              actions =
                listOf(ActionItem("Record visit", "calendar", Action.Invoke("record-visit"))),
              overflow = listOf(MenuEntry.Item("Archive", onClick = Action.Invoke("archive"))),
            ),
            Section.StatRowSection(
              id = "stats",
              stats = listOf(Stat("Members", FieldRef("memberCount"))),
            ),
            Section.ListSection(
              id = "members",
              title = "Members",
              component = "Row",
              state = "HouseholdMember",
              item =
                ItemSpec(
                  title = FieldRef("name"),
                  onClick = Action.Navigate("clientProfile", FieldRef("clientId")),
                ),
              viewAll = Action.Navigate("householdMembers", FieldRef("householdId")),
            ),
            Section.FieldGridSection(
              id = "details",
              title = "Household details",
              columns = 3,
              fields =
                listOf(
                  GridField("Village", "village"),
                  GridField(
                    "Household",
                    "householdName",
                    link = Action.Navigate("householdProfile", FieldRef("householdId")),
                  ),
                ),
            ),
          )
      )
    val screen = ScreenSpec(id = "householdProfile", pivot = "HouseholdProfile", detail = detail)

    assertEquals("HouseholdProfile", screen.pivot)
    val sections = checkNotNull(screen.detail).sections
    assertEquals(5, sections.size)
    assertTrue(sections.first() is Section.HeaderSection)
  }
}
