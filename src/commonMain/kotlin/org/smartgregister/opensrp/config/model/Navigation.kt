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
sealed interface Destination {
  @Serializable @SerialName("screen") data class Screen(val id: String) : Destination
}

@Serializable data class Badge(val countOf: String)

@Serializable data class PrimaryAction(val label: String, val icon: String, val onClick: Action)

@Serializable
data class NavItem(
  val id: String,
  val label: String,
  val icon: String,
  val badge: Badge? = null,
  val destination: Destination? = null,
  val onClick: Action? = null,
  val expandable: Boolean = false,
)

@Serializable data class NavGroup(val id: String, val title: String, val items: List<NavItem>)

@Serializable
data class NavigationSpec(
  val id: String,
  val primaryAction: PrimaryAction? = null,
  val groups: List<NavGroup> = emptyList(),
  val footer: List<NavItem> = emptyList(),
  val showSyncStatus: Boolean = true,
  /** Log out lives in Settings; a deployment must opt in to repeating it in the drawer. */
  val showLogout: Boolean = false,
  /**
   * Uppercase role/station label shown above the drawer groups (e.g. "Lab station", "Pharmacy").
   * Declared per profile so each role can override the drawer header without touching app code.
   * Null hides the header.
   */
  val sectionLabel: String? = null,
)
