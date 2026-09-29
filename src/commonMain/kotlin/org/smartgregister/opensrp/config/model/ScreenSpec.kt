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

import kotlinx.serialization.Serializable

@Serializable data class SortOption(val label: String, val param: String)

@Serializable data class EmptyState(val title: String)

/**
 * A list/table row template with bound [leading]/[title]/[subtitle]/[status] and an [onClick].
 * [columns] defines cells for `layout = "TableList"` and is unused by the default card layouts.
 */
@Serializable
data class CardSpec(
  val component: String,
  val leading: Leading? = null,
  val title: FieldRef? = null,
  val subtitle: List<FieldRef> = emptyList(),
  val status: Status? = null,
  val onClick: Action? = null,
  val columns: List<ColumnSpec>? = null,
)

enum class ColumnKind {
  Text,
  Chip,
  Action,
}

/**
 * One column of a `TableList` (see [ListSpec.layout]). [field] is the state-row field read for
 * [ColumnKind.Text]/[ColumnKind.Chip] cells and ignored for [ColumnKind.Action]; [width] is a fixed
 * dp width, `null` fills remaining space; [kind] selects the cell rendering; [onClick] is required
 * for [ColumnKind.Action] columns; [labels] maps a coded value to the text shown for it.
 */
@Serializable
data class ColumnSpec(
  val header: String,
  val field: String,
  val width: Float? = null,
  val kind: ColumnKind = ColumnKind.Text,
  val onClick: Action? = null,
  val labels: Map<String, String> = emptyMap(),
)

enum class PagingMode {
  INFINITE_SCROLL,
  PAGED,
}

@Serializable data class PagingSpec(val mode: PagingMode = PagingMode.INFINITE_SCROLL)

/**
 * A screen's list/table view. [fab] is an optional floating action, `null` shows no FAB; [stats] is
 * an optional KPI stat-tile header rendered above the list, reusing the [StatTile] tiles of
 * [Section.StatTileRowSection], `null` renders no header.
 */
@Serializable
data class ListSpec(
  val layout: String,
  val card: CardSpec,
  val paging: PagingSpec = PagingSpec(),
  val sortOptions: List<SortOption> = emptyList(),
  val empty: EmptyState? = null,
  val fab: FabAction? = null,
  val stats: List<StatTile>? = null,
)

@Serializable data class FabAction(val label: String, val icon: String, val onClick: Action)

/**
 * Where a screen's rows come from when they are not a database query over a [ScreenSpec.state].
 * [fields] are the columns each row carries, for cards and sections to bind. A source with a [key]
 * can back a detail screen too: the row whose [key] field equals the navigated id is its pivot.
 */
@Serializable
enum class ScreenSource(val fields: Set<String>, val key: String? = null) {
  /** Every active client's due and overdue work, computed from their plans and open orders. */
  VisitTasks(setOf("personId", "clientName", "task", "status", "severity", "dueDate")),

  /**
   * Each commodity's balance and restock history, derived from the stock counts and adjustments.
   */
  StockBalances(
    setOf(
      "commodityCode",
      "commodityName",
      "unit",
      "balance",
      "lastCountDate",
      "lastRestockDate",
      "lastRestockQuantity",
      "balanceAfterRestock",
      "consumedSinceRestock",
    ),
    key = "commodityCode",
  ),
}

/**
 * One screen definition. [supporting] holds sections for the right/supporting pane of a [threePane]
 * arrangement, distinct from [detail]'s main content; `null` falls back to duplicating [detail]
 * there, and on compact or list-detail arrangements these sections are appended after [detail]'s.
 * [toolbarMenu] is the app-bar overflow menu shown on both list and detail. [threePane] opts the
 * screen into a `list | detail | supporting` arrangement at expanded width.
 */
@Serializable
data class ScreenSpec(
  val id: String,
  val title: String? = null,
  val state: String? = null,
  val source: ScreenSource? = null,
  val pivot: String? = null,
  val search: SearchSpec = SearchSpec(),
  val list: ListSpec? = null,
  val detail: DetailSpec? = null,
  val supporting: DetailSpec? = null,
  val toolbarMenu: List<MenuEntry>? = null,
  val threePane: Boolean = false,
  /**
   * When set, this screen is a reporting dashboard (KPI tiles + charts) rather than a list/detail
   * register. The shell renders it with womblot visuals fed by the named reports.
   */
  val dashboard: DashboardSpec? = null,
)
