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

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ActionItem(
  val label: String,
  val icon: String,
  val onClick: Action,
  val showWhen: String? = null,
)

/**
 * One row of a configurable menu (overflow "More" or a screen toolbar). An [Item] may carry an
 * optional [icon] and a [tone] (e.g. `"destructive"` → red); a [Separator] draws a divider.
 */
@Serializable
sealed interface MenuEntry {
  @Serializable
  @SerialName("item")
  data class Item(
    val label: String,
    val icon: String? = null,
    val tone: String? = null,
    val onClick: Action,
  ) : MenuEntry

  @Serializable @SerialName("separator") data object Separator : MenuEntry
}

@Serializable data class Stat(val label: String, val value: FieldRef)

@Serializable data class StatTile(val label: String, val countOf: String, val tone: String? = null)

@Serializable data class GridField(val label: String, val field: String, val link: Action? = null)

/**
 * One vitals-grid cell: a labelled value bound to [value], optionally flagged abnormal by
 * [abnormalWhen] — a comparison expression `"<op><threshold>"` (`op` one of `>`, `<`, `>=`, `<=`,
 * e.g. `">38"`) matched against the leading numeric portion of the bound value (so `"39.1°C"`
 * against `">38"` is abnormal). Absent or unparsable [abnormalWhen] never flags abnormal.
 */
@Serializable
data class VitalMetric(val label: String, val value: FieldRef, val abnormalWhen: String? = null)

/** One timeline event row: a bound [date] and [text], optionally toned by [tone]. */
@Serializable data class TimelineItem(val date: FieldRef, val text: FieldRef, val tone: FieldRef? = null)

/**
 * One order row: a bound [title]/[subtitle] and a toned [status] chip (e.g. "In lab", "Ordered").
 */
@Serializable
data class OrderRowItem(
  val title: FieldRef,
  val subtitle: FieldRef? = null,
  val status: FieldRef? = null,
)

@Serializable data class Link(val label: String, val action: Action)

@Serializable
data class ItemSpec(
  val leading: Leading? = null,
  val title: FieldRef? = null,
  val subtitle: List<FieldRef> = emptyList(),
  val status: Status? = null,
  val onClick: Action? = null,
)

@Serializable
sealed interface Section {
  val id: String

  /** FHIRPath condition gating this section's visibility; `null` = always shown. */
  val showWhen: String?
    get() = null

  @Serializable
  @SerialName("header")
  data class HeaderSection(
    override val id: String,
    val component: String,
    val leading: Leading? = null,
    val title: FieldRef? = null,
    val subtitle: List<FieldRef> = emptyList(),
    val status: Status? = null,
  ) : Section

  @Serializable
  @SerialName("actionRow")
  data class ActionRowSection(
    override val id: String,
    val actions: List<ActionItem>,
    /** Items shown under an inline "More" overflow button next to the action buttons. */
    val overflow: List<MenuEntry>? = null,
  ) : Section

  @Serializable
  @SerialName("statRow")
  data class StatRowSection(override val id: String, val stats: List<Stat>) : Section

  @Serializable
  @SerialName("statTiles")
  data class StatTileRowSection(override val id: String, val tiles: List<StatTile>) : Section

  @Serializable
  @SerialName("fieldGrid")
  data class FieldGridSection(
    override val id: String,
    val title: String,
    val columns: Int,
    val fields: List<GridField>,
  ) : Section

  /**
   * Patient/entity summary card: a bound [name] with toned [chips] beside it, a joined [subtitle]
   * line, and a `label: value` [facts] grid below a divider.
   */
  @Serializable
  @SerialName("summaryCard")
  data class SummaryCardSection(
    override val id: String,
    val title: String? = null,
    val name: FieldRef? = null,
    val subtitle: List<FieldRef> = emptyList(),
    val chips: List<FieldRef> = emptyList(),
    val facts: List<GridField> = emptyList(),
  ) : Section

  /**
   * Row of labelled vitals cells, [columns]-wide, each metric
   * rendered in a critical tone when its bound value matches [VitalMetric.abnormalWhen].
   */
  @Serializable
  @SerialName("vitalsGrid")
  data class VitalsGridSection(
    override val id: String,
    val title: String? = null,
    val columns: Int = 2,
    val metrics: List<VitalMetric> = emptyList(),
  ) : Section

  /**
   * Dated event list from a child [state], each row bound to [item], with an optional [title] and a "Shared record"-style [badge] chip.
   */
  @Serializable
  @SerialName("timeline")
  data class TimelineSection(
    override val id: String,
    val title: String? = null,
    val badge: String? = null,
    val state: String,
    val item: TimelineItem,
  ) : Section

  /**
   * Place-orders card: [actions] launch new orders (e.g.
   * `place-lab-order`, `place-medication-order`, `referral`), and an optional "Orders this visit"
   * list from a child [ordersState] renders each row via [ordersItem]. A `null` [ordersState] shows
   * only the action buttons.
   */
  @Serializable
  @SerialName("ordersCard")
  data class OrdersCardSection(
    override val id: String,
    val title: String? = null,
    val actions: List<ActionItem> = emptyList(),
    val ordersState: String? = null,
    val ordersItem: OrderRowItem? = null,
  ) : Section

  @Serializable
  @SerialName("section")
  data class ListSection(
    override val id: String,
    val title: String,
    val component: String,
    val state: String,
    val item: ItemSpec,
    val viewAll: Action? = null,
    val trailingLink: Link? = null,
  ) : Section

  @Serializable
  @SerialName("visitsTasks")
  data class VisitsTasksSection(
    override val id: String,
    val title: String = "Visits & tasks",
    override val showWhen: String? = null,
  ) : Section
}

@Serializable data class DetailSpec(val sections: List<Section>)

/**
 * The distinct child `state` names read by [sections]: [Section.ListSection.state],
 * [Section.TimelineSection.state], and [Section.OrdersCardSection.ordersState]. Shared by the
 * loader ([org.smartgregister.opensrp.app.data.ScreenDataSource.detail], which rev-includes each
 * state's backing resource type) and the consumer
 * (`org.smartgregister.opensrp.app.feature.detail.DetailScreen`'s `childRows`, which reads rows per
 * state) so the two can never drift on which section types carry a child state.
 */
fun childStatesOf(sections: List<Section>): List<String> =
  sections
    .mapNotNull { section ->
      when (section) {
        is Section.ListSection -> section.state
        is Section.TimelineSection -> section.state
        is Section.OrdersCardSection -> section.ordersState
        else -> null
      }
    }
    .distinct()
