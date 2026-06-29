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
import org.smartgregister.opensrp.config.model.FieldRef
import org.smartgregister.opensrp.config.model.Leading
import org.smartgregister.opensrp.config.model.Status

@DslMarker annotation class ConfigDsl

fun field(name: String): FieldRef = FieldRef(name)

fun fields(vararg names: String): List<FieldRef> = names.map(::FieldRef)

fun icon(name: String): Leading = Leading.Icon(name)

fun avatar(initialsOf: FieldRef): Leading = Leading.Avatar(initialsOf)

fun statusDot(field: String): Status = Status.Dot(field)

fun countBadge(field: String): Status = Status.CountBadge(field)

fun navigate(screen: String, id: FieldRef? = null): Action = Action.Navigate(screen, id)

fun action(name: String, arg: FieldRef? = null): Action = Action.Invoke(name, arg)

fun invoke(name: String, arg: FieldRef? = null): Action = Action.Invoke(name, arg)
