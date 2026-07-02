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

import org.smartgregister.opensrp.config.model.Action
import org.smartgregister.opensrp.config.model.ActionItem
import org.smartgregister.opensrp.config.model.DetailSpec
import org.smartgregister.opensrp.config.model.FieldRef
import org.smartgregister.opensrp.config.model.GridField
import org.smartgregister.opensrp.config.model.ItemSpec
import org.smartgregister.opensrp.config.model.Leading
import org.smartgregister.opensrp.config.model.Link
import org.smartgregister.opensrp.config.model.MenuEntry
import org.smartgregister.opensrp.config.model.Section
import org.smartgregister.opensrp.config.model.Stat
import org.smartgregister.opensrp.config.model.Status

@ConfigDsl
class ItemBuilder {
  var leading: Leading? = null
  var title: FieldRef? = null
  var subtitle: List<FieldRef> = emptyList()
  var status: Status? = null
  var onClick: Action? = null

  internal fun build(): ItemSpec = ItemSpec(leading, title, subtitle, status, onClick)
}

@ConfigDsl
class ActionRowBuilder {
  private val actions = mutableListOf<ActionItem>()
  var overflow: List<MenuEntry>? = null

  fun action(label: String, icon: String, onClick: Action) {
    actions += ActionItem(label, icon, onClick)
  }

  internal fun build(id: String): Section.ActionRowSection =
    Section.ActionRowSection(id, actions.toList(), overflow)
}

@ConfigDsl
class StatRowBuilder {
  private val stats = mutableListOf<Stat>()

  fun stat(label: String, value: FieldRef) {
    stats += Stat(label, value)
  }

  internal fun build(id: String): Section.StatRowSection =
    Section.StatRowSection(id, stats.toList())
}

@ConfigDsl
class FieldGridBuilder {
  private val fields = mutableListOf<GridField>()

  fun field(label: String, key: String, link: Action? = null) {
    fields += GridField(label, key, link)
  }

  internal fun build(id: String, title: String, columns: Int): Section.FieldGridSection =
    Section.FieldGridSection(id, title, columns, fields.toList())
}

@ConfigDsl
class ListSectionBuilder {
  private var item: ItemSpec? = null
  var viewAll: Action? = null
  private var trailingLink: Link? = null

  fun item(block: ItemBuilder.() -> Unit) {
    item = ItemBuilder().apply(block).build()
  }

  fun trailingLink(label: String, action: Action) {
    trailingLink = Link(label, action)
  }

  internal fun build(
    id: String,
    title: String,
    component: String,
    state: String,
  ): Section.ListSection =
    Section.ListSection(
      id,
      title,
      component,
      state,
      requireNotNull(item) { "section requires item { }" },
      viewAll,
      trailingLink,
    )
}

@ConfigDsl
class HeaderBuilder {
  var leading: Leading? = null
  var title: FieldRef? = null
  var subtitle: List<FieldRef> = emptyList()
  var status: Status? = null

  internal fun build(id: String, component: String): Section.HeaderSection =
    Section.HeaderSection(id, component, leading, title, subtitle, status)
}

@ConfigDsl
class DetailBuilder {
  private val sections = mutableListOf<Section>()

  fun header(id: String, component: String, block: HeaderBuilder.() -> Unit) {
    sections += HeaderBuilder().apply(block).build(id, component)
  }

  fun actionRow(id: String, block: ActionRowBuilder.() -> Unit) {
    sections += ActionRowBuilder().apply(block).build(id)
  }

  fun statRow(id: String, block: StatRowBuilder.() -> Unit) {
    sections += StatRowBuilder().apply(block).build(id)
  }

  fun fieldGrid(id: String, title: String, columns: Int, block: FieldGridBuilder.() -> Unit) {
    sections += FieldGridBuilder().apply(block).build(id, title, columns)
  }

  fun section(
    id: String,
    title: String,
    component: String,
    state: String,
    block: ListSectionBuilder.() -> Unit,
  ) {
    sections += ListSectionBuilder().apply(block).build(id, title, component, state)
  }

  internal fun build(): DetailSpec = DetailSpec(sections.toList())
}
