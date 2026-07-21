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

@Serializable
data class CardSpec(
  val component: String,
  val leading: Leading? = null,
  val title: FieldRef? = null,
  val subtitle: List<FieldRef> = emptyList(),
  val status: Status? = null,
  val onClick: Action? = null,
  /** Column definitions for `layout = "TableList"`; unused by the default card layouts. */
  val columns: List<ColumnSpec>? = null,
)

enum class ColumnKind {
  Text,
  Chip,
  Action,
}

/**
 * One column of a `TableList` (see [ListSpec.layout]).
 *
 * @param header column heading text.
 * @param field state-row field read for [ColumnKind.Text]/[ColumnKind.Chip] cells; ignored for
 *   [ColumnKind.Action].
 * @param width fixed column width in dp; `null` lets the column fill remaining space.
 * @param kind cell rendering: plain text, a toned [org.smartgregister.opensrp.config.model.Status]
 *   like chip, or an action button.
 * @param onClick required for [ColumnKind.Action] columns; the button's tap action.
 */
@Serializable
data class ColumnSpec(
  val header: String,
  val field: String,
  val width: Float? = null,
  val kind: ColumnKind = ColumnKind.Text,
  val onClick: Action? = null,
)

enum class PagingMode {
  INFINITE_SCROLL,
  PAGED,
}

@Serializable data class PagingSpec(val mode: PagingMode = PagingMode.INFINITE_SCROLL)

@Serializable
data class ListSpec(
  val layout: String,
  val card: CardSpec,
  val paging: PagingSpec = PagingSpec(),
  val sortOptions: List<SortOption> = emptyList(),
  val empty: EmptyState? = null,
  /** Optional floating action (e.g. launch a registration form). No `fab` → no FAB shown. */
  val fab: FabAction? = null,
  /**
   * Optional KPI stat-tile header rendered above the list/table (Figma `stats`, node `27955:186`
   * Lab Queue / `27959:348` Arrivals), reusing the same [StatTile] tiles as
   * [Section.StatTileRowSection]. `null` renders no header, unchanged from today.
   */
  val stats: List<StatTile>? = null,
)

@Serializable data class FabAction(val label: String, val icon: String, val onClick: Action)

@Serializable
data class ScreenSpec(
  val id: String,
  val title: String? = null,
  val state: String? = null,
  val pivot: String? = null,
  val search: SearchSpec = SearchSpec(),
  val list: ListSpec? = null,
  val detail: DetailSpec? = null,
  /**
   * Sections for the right/supporting pane of a [threePane] arrangement (e.g. "This visit": vitals
   * + diagnosis + place-orders), distinct from [detail]'s main content. `null` keeps today's
   * behavior — the shell falls back to duplicating [detail] in the supporting pane. On compact or
   * list-detail arrangements these sections are appended after [detail]'s so nothing is lost.
   */
  val supporting: DetailSpec? = null,
  /** App-bar overflow (toolbar) menu, available on both the list and detail of this screen. */
  val toolbarMenu: List<MenuEntry>? = null,
  /**
   * Opt-in hint for the shell: at expanded width, render this screen's list+detail as a 3-column
   * consultation arrangement (list | detail | supporting) instead of the default 2-pane
   * list-detail. Screens that leave this `false` keep today's arrangement unchanged.
   */
  val threePane: Boolean = false,
)
