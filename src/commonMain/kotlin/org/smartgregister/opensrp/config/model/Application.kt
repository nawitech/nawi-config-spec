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
data class ApplicationSpec(
  val appId: String,
  val title: String? = null,
  val languages: List<String> = emptyList(),
  val sync: SyncSpec,
  val orderBus: OrderBusSpec = OrderBusSpec(),
  val navigation: String? = null,
  val startDestination: Destination? = null,
  val login: LoginSpec = LoginSpec(),
  val roles: List<RoleCoding> = emptyList(),
  /** Record each form submitted for a person as one Encounter the visit's resources point at. */
  val visitEncounters: Boolean = true,
  /**
   * Store each client's due work as Tasks when its plan is applied. Turned on where clients are
   * already held, their Tasks are filled too, a chunk at a time; Task in [sync] uploads them.
   */
  val dueTasks: Boolean = false,
)

/** A `PractitionerRole.code` coding that opens a role's screens. */
@Serializable data class RoleCoding(val system: String, val code: String)

/**
 * How a worker gets back into the app. With [enablePin] a worker sets a PIN after signing in, and
 * reopening the app asks for it instead of the identity provider, so work continues offline.
 */
@Serializable data class LoginSpec(val enablePin: Boolean = false, val pinMessage: String? = null)

/**
 * What an order event carries. `IdOnly` keeps clinical content off the bus and leaves the receiver
 * to sync, which is required when the broker is shared beyond one facility. `FullResource` lets a
 * facility-local bus keep working while the server is unreachable, at the cost of putting content
 * on the wire.
 */
@Serializable
enum class OrderBusPayload {
  IdOnly,
  FullResource,
}

@Serializable data class OrderBusSpec(val payload: OrderBusPayload = OrderBusPayload.IdOnly)
