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

@Serializable
data class SyncSpec(val intervalMinutes: Int, val strategy: List<String> = emptyList())

@Serializable data class ProfileSource(val name: String, val role: String)

@Serializable
data class ApplicationSpec(
  val appId: String,
  val title: String,
  val theme: String,
  val languages: List<String> = emptyList(),
  val sync: SyncSpec,
  val navigation: String,
  val startDestination: Destination,
  val profileSource: ProfileSource? = null,
)
