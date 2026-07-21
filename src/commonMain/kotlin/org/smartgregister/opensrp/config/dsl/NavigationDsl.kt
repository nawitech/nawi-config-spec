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
package org.smartgregister.opensrp.config.dsl

import org.smartgregister.opensrp.config.model.Action
import org.smartgregister.opensrp.config.model.Badge
import org.smartgregister.opensrp.config.model.Destination
import org.smartgregister.opensrp.config.model.NavGroup
import org.smartgregister.opensrp.config.model.NavItem
import org.smartgregister.opensrp.config.model.NavigationSpec
import org.smartgregister.opensrp.config.model.PrimaryAction

fun screen(id: String): Destination = Destination.Screen(id)

fun countOf(screenId: String): Badge = Badge(screenId)

@ConfigDsl
class NavItemsBuilder {
  private val items = mutableListOf<NavItem>()

  fun item(
    id: String,
    label: String,
    icon: String,
    badge: Badge? = null,
    destination: Destination? = null,
    onClick: Action? = null,
    expandable: Boolean = false,
  ) {
    items += NavItem(id, label, icon, badge, destination, onClick, expandable)
  }

  internal fun build(): List<NavItem> = items.toList()
}

@ConfigDsl
class NavigationBuilder(private val id: String) {
  private var primaryAction: PrimaryAction? = null
  private val groups = mutableListOf<NavGroup>()
  private var footer: List<NavItem> = emptyList()
  var showSyncStatus: Boolean = true
  var showLogout: Boolean = true
  var sectionLabel: String? = null

  fun primaryAction(label: String, icon: String, onClick: Action) {
    primaryAction = PrimaryAction(label, icon, onClick)
  }

  fun group(id: String, title: String, block: NavItemsBuilder.() -> Unit) {
    groups += NavGroup(id, title, NavItemsBuilder().apply(block).build())
  }

  fun footer(block: NavItemsBuilder.() -> Unit) {
    footer = NavItemsBuilder().apply(block).build()
  }

  internal fun build(): NavigationSpec =
    NavigationSpec(
      id,
      primaryAction,
      groups.toList(),
      footer,
      showSyncStatus,
      showLogout,
      sectionLabel,
    )
}

fun navigationSpec(id: String, block: NavigationBuilder.() -> Unit): NavigationSpec =
  NavigationBuilder(id).apply(block).build()
