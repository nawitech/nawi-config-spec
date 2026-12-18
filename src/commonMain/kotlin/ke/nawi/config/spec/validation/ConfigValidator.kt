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
package ke.nawi.config.spec.validation

import ke.nawi.config.spec.model.Action
import ke.nawi.config.spec.model.ApplicationSpec
import ke.nawi.config.spec.model.Badge
import ke.nawi.config.spec.model.CardSpec
import ke.nawi.config.spec.model.ColumnKind
import ke.nawi.config.spec.model.ConfigBundle
import ke.nawi.config.spec.model.Destination
import ke.nawi.config.spec.model.HttpCreate
import ke.nawi.config.spec.model.Leading
import ke.nawi.config.spec.model.NavItem
import ke.nawi.config.spec.model.NavigationSpec
import ke.nawi.config.spec.model.ScopeClass
import ke.nawi.config.spec.model.ScreenSpec
import ke.nawi.config.spec.model.SearchSpec
import ke.nawi.config.spec.model.Section
import ke.nawi.config.spec.model.Status
import ke.nawi.config.spec.model.SyncSpec
import ke.nawi.config.spec.model.UploadMode
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

class ConfigValidator(private val catalog: Catalog) {

  fun validateScreen(screen: ScreenSpec, screenIds: Set<String>): List<ValidationIssue> {
    val issues = mutableListOf<ValidationIssue>()
    val path = "screen[${screen.id}]"

    screen.list?.let { list ->
      val state = screen.state
      val source = screen.source
      if (source != null) {
        checkComponent(list.layout, "$path.list.layout", issues)
        checkComponent(list.card.component, "$path.list.card", issues)
        checkCard(list.card, source.fields, screenIds, "$path.list.card", issues)
        screen.search.text
          ?.on
          ?.filterNot { it in source.fields }
          ?.forEach { issues += ValidationIssue("$path.search.text", "unknown field '$it'") }
      } else if (state == null) {
        issues += ValidationIssue(path, "list screen has no 'state'")
      } else {
        if (state !in catalog.states) issues += ValidationIssue(path, "unknown state '$state'")
        val stateFields = catalog.states[state].orEmpty()
        checkComponent(list.layout, "$path.list.layout", issues)
        checkComponent(list.card.component, "$path.list.card", issues)
        checkCard(list.card, stateFields, screenIds, "$path.list.card", issues)
        list.sortOptions.forEach {
          checkParam(it.param, state, "$path.list.sortOption[${it.label}]", issues)
        }
        list.stats?.forEach {
          if (it.countOf !in screenIds) {
            issues +=
              ValidationIssue(
                "$path.list.stats.tile[${it.label}]",
                "countOf '${it.countOf}' is not a known screen",
              )
          }
        }
        checkSearch(screen.search, state, "$path.search", issues)
      }
    }

    screen.detail?.let { detail ->
      val pivot = screen.pivot
      val source = screen.source
      if (pivot == null && source != null) {
        if (source.key == null)
          issues += ValidationIssue(path, "source '${source.name}' cannot back a detail screen")
        checkSections(detail.sections, source.fields, screenIds, "$path.detail", issues)
      } else if (pivot == null) {
        issues += ValidationIssue(path, "detail screen has no 'pivot'")
      } else {
        if (pivot !in catalog.states)
          issues += ValidationIssue(path, "unknown pivot state '$pivot'")
        checkSearch(screen.search, pivot, "$path.search", issues)
        val pivotFields = catalog.states[pivot].orEmpty()
        checkSections(detail.sections, pivotFields, screenIds, "$path.detail", issues)
        screen.supporting?.let { supporting ->
          checkSections(supporting.sections, pivotFields, screenIds, "$path.supporting", issues)
        }
      }
    }
    return issues
  }

  private fun checkSections(
    sections: List<Section>,
    pivotFields: Set<String>,
    screenIds: Set<String>,
    path: String,
    issues: MutableList<ValidationIssue>,
  ) {
    sections.forEach { checkSection(it, pivotFields, screenIds, "$path[${it.id}]", issues) }
  }

  fun validate(bundle: ConfigBundle): List<ValidationIssue> {
    val issues = mutableListOf<ValidationIssue>()

    val seen = mutableSetOf<String>()
    bundle.screens.forEach { screen ->
      if (!seen.add(screen.id))
        issues += ValidationIssue("bundle", "duplicate screen id '${screen.id}'")
    }
    val screenIds = seen.toSet()
    val navIds = bundle.navigation.map { it.id }.toSet()

    bundle.screens.forEach { issues += validateScreen(it, screenIds) }
    bundle.navigation.forEach { issues += validateNavigation(it, screenIds) }
    bundle.application?.let { issues += validateApplication(it, navIds, screenIds) }
    issues += validateReports(bundle)
    return issues
  }

  /**
   * A report reading an unknown state or register, or a dashboard naming an unknown report, renders
   * an empty tile rather than failing, so both are caught here.
   */
  fun validateReports(bundle: ConfigBundle): List<ValidationIssue> {
    val issues = mutableListOf<ValidationIssue>()
    val registers = bundle.screens.filter { it.state != null }.map { it.id }.toSet()
    val names =
      bundle.reports.mapNotNull { report ->
        val name = report["name"]?.jsonPrimitive?.contentOrNull
        val source = report["source"]?.jsonPrimitive?.contentOrNull
        if (source != null && source !in catalog.states && source !in registers)
          issues += ValidationIssue("reports/$name", "unknown state or register '$source'")
        name
      }
    bundle.screens.forEach { screen ->
      val dashboard = screen.dashboard ?: return@forEach
      (dashboard.kpis.map { it.report } + dashboard.tiles.map { it.report })
        .filter { it !in names }
        .forEach { issues += ValidationIssue("screens/${screen.id}", "unknown report '$it'") }
    }
    return issues
  }

  fun validateNavigation(nav: NavigationSpec, screenIds: Set<String>): List<ValidationIssue> {
    val issues = mutableListOf<ValidationIssue>()
    val path = "navigation[${nav.id}]"
    nav.primaryAction?.let {
      checkAction(it.onClick, emptySet(), screenIds, "$path.primaryAction", issues)
    }
    nav.groups.forEach { group ->
      group.items.forEach {
        checkNavItem(it, screenIds, "$path.group[${group.id}].item[${it.id}]", issues)
      }
    }
    nav.footer.forEach { checkNavItem(it, screenIds, "$path.footer.item[${it.id}]", issues) }
    return issues
  }

  fun validateApplication(
    app: ApplicationSpec,
    navIds: Set<String>,
    screenIds: Set<String>,
  ): List<ValidationIssue> {
    val issues = mutableListOf<ValidationIssue>()
    val path = "application[${app.appId}]"
    if (app.navigation != null && app.navigation !in navIds)
      issues +=
        ValidationIssue(
          path,
          "application navigation '${app.navigation}' is not a known navigation spec",
        )
    val dest = app.startDestination
    if (dest is Destination.Screen && dest.id !in screenIds) {
      issues += ValidationIssue(path, "start destination '${dest.id}' is not a known screen")
    }
    issues += validateSyncResources(app.sync, "$path.sync")
    return issues
  }

  /**
   * A scoped sync entry must name the param it is scoped by: with none, the delta query carries no
   * scope and the gateway silently narrows it to the type's primary param, so records reachable
   * only by another param (a report with no patient, found by its author) never download.
   * Individual uploads create by conditional POST, so a PUT create is refused.
   */
  fun validateSyncResources(sync: SyncSpec, path: String): List<ValidationIssue> {
    val issues = mutableListOf<ValidationIssue>()
    val seen = mutableSetOf<String>()
    if (sync.upload.mode == UploadMode.Individual && sync.upload.createMethod == HttpCreate.PUT)
      issues += ValidationIssue(path, "Individual upload cannot create with PUT; use POST")
    sync.resources.forEach { res ->
      val scoped =
        res.scopeClass == ScopeClass.Compartment || res.scopeClass == ScopeClass.OwnedReference
      if (scoped && res.scopeParam.isBlank())
        issues += ValidationIssue(path, "${res.type} (${res.scopeClass}) names no scopeParam")
      if (scoped && !seen.add("${res.type}|${res.scopeParam}"))
        issues +=
          ValidationIssue(path, "${res.type} is declared twice with scopeParam '${res.scopeParam}'")
    }
    return issues
  }

  private fun checkNavItem(
    item: NavItem,
    screenIds: Set<String>,
    path: String,
    issues: MutableList<ValidationIssue>,
  ) {
    val dest = item.destination
    if (dest is Destination.Screen && dest.id !in screenIds) {
      issues +=
        ValidationIssue(
          "$path.destination",
          "destination screen '${dest.id}' is not a known screen",
        )
    }
    checkBadge(item.badge, screenIds, "$path.badge", issues)
    checkAction(item.onClick, emptySet(), screenIds, "$path.onClick", issues)
  }

  private fun checkBadge(
    badge: Badge?,
    screenIds: Set<String>,
    path: String,
    issues: MutableList<ValidationIssue>,
  ) {
    if (badge != null && badge.countOf !in screenIds) {
      issues += ValidationIssue(path, "badge countOf '${badge.countOf}' is not a known screen")
    }
  }

  private fun checkComponent(name: String, path: String, issues: MutableList<ValidationIssue>) {
    if (name !in catalog.viewTypes) issues += ValidationIssue(path, "unknown ViewType '$name'")
  }

  private fun checkField(
    name: String,
    fields: Set<String>,
    path: String,
    issues: MutableList<ValidationIssue>,
  ) {
    if (name !in fields) issues += ValidationIssue(path, "unknown field '$name'")
  }

  /**
   * A search filter/sort/text param must resolve either as a DB pushdown search param or (for
   * states that filter in-memory over their projected rows, e.g. the reception triage residual
   * matcher) as a projected column of [state]. A state absent from both catalogs is already flagged
   * by the caller as an unknown state, so params are left unchecked rather than piling on redundant
   * noise. Catching the case where a param is in neither set closes the footgun where a field gets
   * renamed and the filter silently starts matching nothing instead of failing loudly.
   */
  private fun checkParam(
    param: String,
    state: String?,
    path: String,
    issues: MutableList<ValidationIssue>,
  ) {
    if (state == null || (state !in catalog.searchParams && state !in catalog.states)) return
    val known = catalog.searchParams[state].orEmpty()
    val projected = catalog.states[state].orEmpty()
    if (param !in known && param !in projected) {
      issues +=
        ValidationIssue(
          path,
          "search param '$param' is neither a known search param nor a projected column for state '$state'",
        )
    }
  }

  private fun checkLeading(
    leading: Leading?,
    fields: Set<String>,
    path: String,
    issues: MutableList<ValidationIssue>,
  ) {
    if (leading is Leading.Avatar)
      checkField(leading.initialsOf.field, fields, "$path.leading", issues)
  }

  private fun checkStatus(
    status: Status?,
    fields: Set<String>,
    path: String,
    issues: MutableList<ValidationIssue>,
  ) {
    when (status) {
      is Status.Dot -> checkField(status.field, fields, "$path.status", issues)
      is Status.CountBadge -> checkField(status.field, fields, "$path.status", issues)
      is Status.Label -> {
        checkField(status.field, fields, "$path.status", issues)
        status.toneField?.let { checkField(it, fields, "$path.status.toneField", issues) }
      }
      is Status.Tag -> checkField(status.field, fields, "$path.status", issues)
      is Status.DueLabel -> {
        checkField(status.start, fields, "$path.status.start", issues)
        status.end?.let { checkField(it, fields, "$path.status.end", issues) }
      }
      null -> Unit
    }
  }

  internal fun checkAction(
    action: Action?,
    fields: Set<String>,
    screenIds: Set<String>,
    path: String,
    issues: MutableList<ValidationIssue>,
  ) {
    when (action) {
      is Action.Navigate -> {
        if (action.screen !in screenIds) {
          issues +=
            ValidationIssue(path, "navigate target '${action.screen}' is not a known screen")
        }
        action.id?.let { checkField(it.field, fields, "$path.id", issues) }
      }
      is Action.Invoke -> action.arg?.let { checkField(it.field, fields, "$path.arg", issues) }
      is Action.LaunchQuestionnaire -> {
        action.subjectId?.let { checkField(it, fields, "$path.subjectId", issues) }
        // basedOn names the row/detail field carrying the order reference the fulfilment event
        // links
        // back to. A typo here does not fail loudly at runtime — the event just persists with no
        // order link and the order never completes — so it must be caught at the config gate.
        action.basedOn?.let { checkField(it, fields, "$path.basedOn", issues) }
        action.responseId?.let { checkField(it, fields, "$path.responseId", issues) }
      }
      null -> Unit
    }
  }

  private fun checkCard(
    card: CardSpec,
    fields: Set<String>,
    screenIds: Set<String>,
    path: String,
    issues: MutableList<ValidationIssue>,
  ) {
    checkLeading(card.leading, fields, path, issues)
    card.title?.let { checkField(it.field, fields, "$path.title", issues) }
    card.subtitle.forEach { checkField(it.field, fields, "$path.subtitle", issues) }
    checkStatus(card.status, fields, path, issues)
    checkAction(card.onClick, fields, screenIds, "$path.onClick", issues)
    card.columns?.forEach { column ->
      val columnPath = "$path.column[${column.header}]"
      // An Action column renders a button, not a bound cell, so its `field` is ignored (see
      // ColumnSpec); Text/Chip columns read `field` and must resolve to a projected row column.
      if (column.kind != ColumnKind.Action) checkField(column.field, fields, columnPath, issues)
      column.onClick?.let { onClick ->
        checkAction(onClick, fields, screenIds, "$columnPath.onClick", issues)
        // A list-row action inherits its subject from the tapped row; an explicit subjectId is left
        // unresolved on a list screen and blocks that inheritance, breaking the launch. Recording
        // it
        // here turns that silent runtime failure into a boot-time error.
        if (onClick is Action.LaunchQuestionnaire && onClick.subjectId != null) {
          issues +=
            ValidationIssue(
              "$columnPath.onClick",
              "subjectId is not resolved on a list-row action; remove it so the tapped row's subject is used",
            )
        }
      }
    }
  }

  private fun checkSearch(
    search: SearchSpec,
    state: String?,
    path: String,
    issues: MutableList<ValidationIssue>,
  ) {
    search.filters.forEach { checkParam(it.param, state, "$path.filter[${it.param}]", issues) }
    search.sort?.let { checkParam(it.param, state, "$path.sort", issues) }
    search.text?.on?.forEach { checkParam(it, state, "$path.text", issues) }
  }

  private fun checkSection(
    section: Section,
    pivotFields: Set<String>,
    screenIds: Set<String>,
    path: String,
    issues: MutableList<ValidationIssue>,
  ) {
    when (section) {
      is Section.HeaderSection -> {
        checkComponent(section.component, "$path.component", issues)
        checkLeading(section.leading, pivotFields, path, issues)
        section.title?.let { checkField(it.field, pivotFields, "$path.title", issues) }
        section.subtitle.forEach { checkField(it.field, pivotFields, "$path.subtitle", issues) }
        checkStatus(section.status, pivotFields, path, issues)
      }
      is Section.ActionRowSection ->
        section.actions.forEach {
          checkAction(it.onClick, pivotFields, screenIds, "$path.action[${it.label}]", issues)
        }
      is Section.StatRowSection ->
        section.stats.forEach {
          checkField(it.value.field, pivotFields, "$path.stat[${it.label}]", issues)
        }
      is Section.StatTileRowSection ->
        section.tiles.forEach {
          if (it.countOf !in screenIds) {
            issues +=
              ValidationIssue(
                "$path.tile[${it.label}]",
                "countOf '${it.countOf}' is not a known screen",
              )
          }
        }
      is Section.FieldGridSection ->
        section.fields.forEach {
          checkField(it.field, pivotFields, "$path.field[${it.label}]", issues)
          checkAction(it.link, pivotFields, screenIds, "$path.field[${it.label}].link", issues)
        }
      is Section.SummaryCardSection -> {
        section.name?.let { checkField(it.field, pivotFields, "$path.name", issues) }
        section.subtitle.forEach { checkField(it.field, pivotFields, "$path.subtitle", issues) }
        section.chips.forEach { checkField(it.field, pivotFields, "$path.chip", issues) }
        section.facts.forEach {
          checkField(it.field, pivotFields, "$path.fact[${it.label}]", issues)
          checkAction(it.link, pivotFields, screenIds, "$path.fact[${it.label}].link", issues)
        }
      }
      is Section.VitalsGridSection ->
        section.metrics.forEach {
          checkField(it.value.field, pivotFields, "$path.metric[${it.label}]", issues)
        }
      is Section.TimelineSection -> {
        if (section.state !in catalog.states)
          issues += ValidationIssue(path, "unknown section state '${section.state}'")
        val sectionFields = catalog.states[section.state].orEmpty()
        checkField(section.item.date.field, sectionFields, "$path.item.date", issues)
        checkField(section.item.text.field, sectionFields, "$path.item.text", issues)
        section.item.tone?.let { checkField(it.field, sectionFields, "$path.item.tone", issues) }
      }
      is Section.OrdersCardSection -> {
        section.actions.forEach {
          checkAction(it.onClick, pivotFields, screenIds, "$path.action[${it.label}]", issues)
        }
        section.ordersState?.let { st ->
          if (st !in catalog.states) issues += ValidationIssue(path, "unknown section state '$st'")
          val sectionFields = catalog.states[st].orEmpty()
          section.ordersItem?.let { item ->
            checkField(item.title.field, sectionFields, "$path.ordersItem.title", issues)
            item.subtitle?.let {
              checkField(it.field, sectionFields, "$path.ordersItem.subtitle", issues)
            }
            item.status?.let {
              checkField(it.field, sectionFields, "$path.ordersItem.status", issues)
            }
          }
        }
      }
      is Section.ListSection -> {
        checkComponent(section.component, "$path.component", issues)
        if (section.state !in catalog.states)
          issues += ValidationIssue(path, "unknown section state '${section.state}'")
        val sectionFields = catalog.states[section.state].orEmpty()
        val item = section.item
        checkLeading(item.leading, sectionFields, "$path.item", issues)
        item.title?.let { checkField(it.field, sectionFields, "$path.item.title", issues) }
        item.subtitle.forEach { checkField(it.field, sectionFields, "$path.item.subtitle", issues) }
        checkStatus(item.status, sectionFields, "$path.item", issues)
        checkAction(item.onClick, sectionFields, screenIds, "$path.item.onClick", issues)
        checkAction(section.viewAll, pivotFields, screenIds, "$path.viewAll", issues)
        section.trailingLink?.let {
          checkAction(it.action, pivotFields, screenIds, "$path.trailingLink", issues)
        }
      }
      is Section.VisitsTasksSection -> Unit
    }
  }
}
