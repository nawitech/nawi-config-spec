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

@Serializable data class FieldRef(val field: String)

@Serializable
sealed interface Leading {
  @Serializable @SerialName("icon") data class Icon(val name: String) : Leading

  @Serializable @SerialName("avatar") data class Avatar(val initialsOf: FieldRef) : Leading
}

@Serializable
sealed interface Status {
  @Serializable @SerialName("dot") data class Dot(val field: String) : Status

  @Serializable @SerialName("countBadge") data class CountBadge(val field: String) : Status

  @Serializable
  @SerialName("label")
  data class Label(val field: String, val text: String, val tone: String? = null) : Status
}

@Serializable
enum class QuestionnaireMode {
  EDIT,
  READ_ONLY,
  REVIEW,
}

@Serializable
sealed interface Action {
  /** @param id declarative field name; @param resolvedId its resolved value, set at click time. */
  @Serializable
  @SerialName("navigate")
  data class Navigate(
    val screen: String,
    val id: FieldRef? = null,
    val resolvedId: String? = null,
  ) : Action

  @Serializable
  @SerialName("invoke")
  data class Invoke(val name: String, val arg: FieldRef? = null) : Action

  /**
   * Carries a flexible [params] bag (e.g. `questionnaireId`, `subjectId`, `mode`) so new keys can
   * be added without changing the model. Convenience accessors read the well-known keys.
   */
  @Serializable
  @SerialName("launchQuestionnaire")
  data class LaunchQuestionnaire(val params: Map<String, String> = emptyMap()) : Action {
    val questionnaireId: String
      get() = params["questionnaireId"].orEmpty()

    val subjectId: String?
      get() = params["subjectId"]

    val mode: QuestionnaireMode
      get() =
        params["mode"]?.let { runCatching { QuestionnaireMode.valueOf(it) }.getOrNull() }
          ?: QuestionnaireMode.EDIT

    val basedOn: String?
      get() = params["basedOn"]

    val encounterId: String?
      get() = params["encounterId"]
  }
}
