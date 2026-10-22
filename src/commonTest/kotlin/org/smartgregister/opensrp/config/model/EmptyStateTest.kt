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

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.serialization.json.Json

class EmptyStateTest {
  private val json = Json { ignoreUnknownKeys = true }

  @Test
  fun aTitleOnlyBlockStillParses() {
    val state = json.decodeFromString<EmptyState>("""{ "title": "Nothing yet" }""")
    assertEquals(EmptyState("Nothing yet"), state)
    assertNull(state.message)
    assertNull(state.action)
  }

  @Test
  fun aMessageAndALaunchQuestionnaireActionParse() {
    val state =
      json.decodeFromString<EmptyState>(
        """
        { "title": "No households", "message": "Register the first one.",
          "action": { "label": "Register", "icon": "plus",
            "onClick": { "type": "launchQuestionnaire",
              "params": { "questionnaireId": "register-household" } } } }
        """
          .trimIndent()
      )
    assertEquals("Register the first one.", state.message)
    val onClick = state.action?.onClick as Action.LaunchQuestionnaire
    assertEquals("register-household", onClick.questionnaireId)
  }
}
