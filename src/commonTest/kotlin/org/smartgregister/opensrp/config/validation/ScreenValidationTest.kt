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
package org.smartgregister.opensrp.config.validation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.smartgregister.opensrp.config.dsl.field
import org.smartgregister.opensrp.config.dsl.fields
import org.smartgregister.opensrp.config.dsl.icon
import org.smartgregister.opensrp.config.dsl.navigate
import org.smartgregister.opensrp.config.dsl.screenSpec
import org.smartgregister.opensrp.config.dsl.statusDot
import org.smartgregister.opensrp.config.model.Action
import org.smartgregister.opensrp.config.model.CardSpec
import org.smartgregister.opensrp.config.model.ColumnKind
import org.smartgregister.opensrp.config.model.ColumnSpec
import org.smartgregister.opensrp.config.model.DetailSpec
import org.smartgregister.opensrp.config.model.GridField
import org.smartgregister.opensrp.config.model.ListSpec
import org.smartgregister.opensrp.config.model.ScreenSource
import org.smartgregister.opensrp.config.model.ScreenSpec
import org.smartgregister.opensrp.config.model.Section

class ScreenValidationTest {
  private val catalog =
    Catalog(
      states =
        mapOf(
          "HouseholdListItem" to
            setOf("name", "village", "identifier", "memberCount", "taskStatus", "householdId"),
          "LabWorklistState" to
            setOf(
              "patientName",
              "test",
              "orderedOn",
              "orderId",
              "orderRef",
              "patientRef",
              "patientId",
            ),
        ),
      viewTypes = setOf("VerticalList", "RegisterCard", "TableList", "TableRow"),
      searchParams =
        mapOf("HouseholdListItem" to setOf("type", "_lastUpdated", "name", "identifier")),
    )
  private val validator = ConfigValidator(catalog)

  private fun labQueue(columns: List<ColumnSpec>) =
    ScreenSpec(
      id = "lab-queue",
      state = "LabWorklistState",
      list =
        ListSpec(
          layout = "TableList",
          card =
            CardSpec(
              component = "TableRow",
              onClick = navigate("lab-queue", id = field("patientRef")),
              columns = columns,
            ),
        ),
    )

  private fun recordResultColumn(params: Map<String, String>) =
    ColumnSpec(
      header = "Record result",
      field = "orderId",
      kind = ColumnKind.Action,
      onClick = Action.LaunchQuestionnaire(params = params),
    )

  private fun households() =
    screenSpec("households") {
      state = "HouseholdListItem"
      search {
        filter("type") { token("person") }
        sort("_lastUpdated")
        text("name", "identifier")
      }
      list {
        layout = "VerticalList"
        card("RegisterCard") {
          leading = icon("home")
          title = field("name")
          subtitle = fields("village", "identifier", "memberCount")
          status = statusDot("taskStatus")
          onClick = navigate("householdProfile", id = field("householdId"))
        }
      }
    }

  @Test
  fun valid_screen_has_no_issues() {
    val issues =
      validator.validateScreen(households(), screenIds = setOf("households", "householdProfile"))
    assertEquals(emptyList(), issues)
  }

  @Test
  fun a_screen_with_a_source_binds_that_source_s_fields_instead_of_a_state() {
    fun tasks(title: String) =
      ScreenSpec(
        id = "tasks",
        source = ScreenSource.VisitTasks,
        list =
          ListSpec(
            layout = "VerticalList",
            card =
              CardSpec(
                component = "RegisterCard",
                title = field(title),
                onClick = navigate("tasks", id = field("personId")),
              ),
          ),
      )

    assertEquals(emptyList(), validator.validateScreen(tasks("task"), screenIds = setOf("tasks")))
    assertEquals(
      listOf("unknown field 'orderedOn'"),
      validator.validateScreen(tasks("orderedOn"), screenIds = setOf("tasks")).map { it.message },
    )
  }

  @Test
  fun a_detail_screen_backed_by_a_keyed_source_binds_its_fields() {
    fun profile(source: ScreenSource, field: String) =
      ScreenSpec(
        id = "profile",
        source = source,
        detail =
          DetailSpec(
            listOf(
              Section.FieldGridSection("stock", "Stock", 1, listOf(GridField("Balance", field)))
            )
          ),
      )

    assertEquals(
      emptyList(),
      validator.validateScreen(profile(ScreenSource.StockBalances, "balance"), setOf("profile")),
    )
    assertEquals(
      listOf("unknown field 'dose'"),
      validator.validateScreen(profile(ScreenSource.StockBalances, "dose"), setOf("profile")).map {
        it.message
      },
    )
    assertEquals(
      listOf("source 'VisitTasks' cannot back a detail screen"),
      validator.validateScreen(profile(ScreenSource.VisitTasks, "task"), setOf("profile")).map {
        it.message
      },
    )
  }

  @Test
  fun unknown_state_viewtype_field_and_navigate_are_flagged() {
    val broken =
      screenSpec("households") {
        state = "NopeState"
        search { filter("madeUpParam") { token("x") } }
        list {
          layout = "VerticalList"
          card("MysteryCard") {
            title = field("ghostField")
            onClick = navigate("noSuchScreen")
          }
        }
      }
    val issues = validator.validateScreen(broken, screenIds = setOf("households"))
    val messages = issues.map { it.message }
    assertTrue(messages.any { it.contains("unknown state 'NopeState'") })
    assertTrue(messages.any { it.contains("unknown ViewType 'MysteryCard'") })
    assertTrue(messages.any { it.contains("unknown field 'ghostField'") })
    assertTrue(messages.none { it.contains("unknown search param") })
    assertTrue(messages.any { it.contains("navigate target 'noSuchScreen'") })
  }

  private fun householdProfileWithSupporting(
    supportingField: String,
    detailField: String = "name",
  ) =
    screenSpec("householdProfile") {
      pivot = "HouseholdListItem"
      detail { fieldGrid("info", "Info", columns = 2) { field("Name", detailField) } }
      supporting { fieldGrid("vitals", "Vitals", columns = 2) { field("Name", supportingField) } }
    }

  @Test
  fun invalid_field_in_supporting_section_is_flagged() {
    val broken = householdProfileWithSupporting(supportingField = "ghostField")
    val issues =
      validator.validateScreen(broken, screenIds = setOf("households", "householdProfile"))
    val messages = issues.map { it.message }
    assertTrue(messages.any { it.contains("unknown field 'ghostField'") })
  }

  @Test
  fun valid_supporting_section_has_no_issues() {
    val valid = householdProfileWithSupporting(supportingField = "village")
    val issues =
      validator.validateScreen(valid, screenIds = setOf("households", "householdProfile"))
    assertEquals(emptyList(), issues)
  }

  @Test
  fun invalid_field_in_detail_section_is_still_flagged() {
    val broken =
      householdProfileWithSupporting(supportingField = "village", detailField = "ghostField")
    val issues =
      validator.validateScreen(broken, screenIds = setOf("households", "householdProfile"))
    val messages = issues.map { it.message }
    assertTrue(messages.any { it.contains("unknown field 'ghostField'") })
  }

  @Test
  fun search_filter_param_absent_from_both_search_params_and_projected_columns_is_flagged() {
    val broken =
      screenSpec("households") {
        state = "HouseholdListItem"
        search { filter("phoneNumber") { token("x") } }
        list {
          layout = "VerticalList"
          card("RegisterCard") { title = field("name") }
        }
      }
    val issues = validator.validateScreen(broken, screenIds = setOf("households"))
    val messages = issues.map { it.message }
    assertTrue(
      messages.any {
        it.contains(
          "search param 'phoneNumber' is neither a known search param nor a projected column for state 'HouseholdListItem'"
        )
      }
    )
  }

  @Test
  fun valid_table_list_columns_have_no_issues() {
    val screen =
      labQueue(
        listOf(
          ColumnSpec(header = "Patient", field = "patientName"),
          ColumnSpec(header = "Test", field = "test"),
          recordResultColumn(
            mapOf("questionnaireId" to "record-lab-result", "basedOn" to "orderRef")
          ),
        )
      )
    val issues = validator.validateScreen(screen, screenIds = setOf("lab-queue"))
    assertEquals(emptyList(), issues)
  }

  @Test
  fun table_list_text_column_with_unknown_field_is_flagged() {
    val screen = labQueue(listOf(ColumnSpec(header = "Patient", field = "ghostField")))
    val issues = validator.validateScreen(screen, screenIds = setOf("lab-queue"))
    val messages = issues.map { it.message }
    assertTrue(messages.any { it.contains("unknown field 'ghostField'") }, messages.toString())
  }

  @Test
  fun table_list_action_column_basedOn_typo_is_flagged() {
    val screen =
      labQueue(
        listOf(
          recordResultColumn(
            mapOf("questionnaireId" to "record-lab-result", "basedOn" to "orderReff")
          )
        )
      )
    val issues = validator.validateScreen(screen, screenIds = setOf("lab-queue"))
    assertTrue(
      issues.any {
        it.path.contains("basedOn") && it.message.contains("unknown field 'orderReff'")
      },
      issues.toString(),
    )
  }

  @Test
  fun table_list_action_column_subjectId_is_flagged_as_unresolved() {
    val screen =
      labQueue(
        listOf(
          recordResultColumn(
            mapOf(
              "questionnaireId" to "record-lab-result",
              "subjectId" to "patientId",
              "basedOn" to "orderRef",
            )
          )
        )
      )
    val issues = validator.validateScreen(screen, screenIds = setOf("lab-queue"))
    val messages = issues.map { it.message }
    assertTrue(
      messages.any { it.contains("subjectId is not resolved on a list-row action") },
      messages.toString(),
    )
    // patientId is itself a projected column, so checkField accepts it; the guard is what catches
    // it.
    assertTrue(messages.none { it.contains("unknown field 'patientId'") }, messages.toString())
  }

  @Test
  fun search_filter_param_that_is_a_projected_column_but_not_a_search_param_is_not_flagged() {
    val valid =
      screenSpec("households") {
        state = "HouseholdListItem"
        search { filter("memberCount") { token("x") } }
        list {
          layout = "VerticalList"
          card("RegisterCard") { title = field("name") }
        }
      }
    val issues = validator.validateScreen(valid, screenIds = setOf("households"))
    val messages = issues.map { it.message }
    assertTrue(messages.none { it.contains("neither a known search param") })
  }
}
