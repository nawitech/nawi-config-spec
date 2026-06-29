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

import org.smartgregister.opensrp.config.model.ApplicationSpec
import org.smartgregister.opensrp.config.model.Destination
import org.smartgregister.opensrp.config.model.ProfileSource
import org.smartgregister.opensrp.config.model.SyncSpec

fun themeRef(id: String): String = id

@ConfigDsl
class SyncBuilder {
  var intervalMinutes: Int = 30
  var strategy: List<String> = emptyList()

  internal fun build(): SyncSpec = SyncSpec(intervalMinutes, strategy)
}

@ConfigDsl
class ApplicationBuilder {
  var appId: String = ""
  var title: String = ""
  var theme: String = ""
  var languages: List<String> = emptyList()
  var navigation: String = ""
  var startDestination: Destination? = null
  private var sync: SyncSpec = SyncSpec(30)
  private var profileSource: ProfileSource? = null

  fun sync(block: SyncBuilder.() -> Unit) {
    sync = SyncBuilder().apply(block).build()
  }

  fun profileSource(name: String, role: String) {
    profileSource = ProfileSource(name, role)
  }

  internal fun build(): ApplicationSpec =
    ApplicationSpec(
      appId = appId,
      title = title,
      theme = theme,
      languages = languages,
      sync = sync,
      navigation = navigation,
      startDestination =
        requireNotNull(startDestination) { "applicationSpec requires startDestination" },
      profileSource = profileSource,
    )
}

fun applicationSpec(block: ApplicationBuilder.() -> Unit): ApplicationSpec =
  ApplicationBuilder().apply(block).build()
