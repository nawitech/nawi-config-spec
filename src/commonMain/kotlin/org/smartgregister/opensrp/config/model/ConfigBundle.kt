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
import kotlinx.serialization.json.JsonObject

@Serializable
data class ConfigBundle(
  val application: ApplicationSpec? = null,
  val navigation: List<NavigationSpec> = emptyList(),
  val screens: List<ScreenSpec> = emptyList(),
  /** Per language, the English text of a label or title mapped to its translation. */
  val translations: Map<String, Map<String, String>> = emptyMap(),
  /**
   * Raw womblot `ReportDefinition` objects (the reporting "cube": dimensions × measures over a
   * ViewJoinMap state). Kept as [JsonObject] so this config model stays decoupled from womblot; the
   * app layer deserializes each into a `io.ellykits.womblot.model.ReportDefinition`.
   */
  val reports: List<JsonObject> = emptyList(),
)
