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

class LaunchQuestionnaireTest {
  private val json = Json { ignoreUnknownKeys = true }

  @Test
  fun roundTripsParams() {
    val action: Action =
      Action.LaunchQuestionnaire(
        mapOf(
          "questionnaireId" to "register-household",
          "subjectId" to "householdId",
          "mode" to "READ_ONLY",
        )
      )
    val encoded = json.encodeToString(Action.serializer(), action)
    val decoded = json.decodeFromString<Action>(encoded)
    assertEquals(action, decoded)
  }

  @Test
  fun accessorsReadWellKnownKeys() {
    val action =
      Action.LaunchQuestionnaire(mapOf("questionnaireId" to "enroll-client", "mode" to "READ_ONLY"))
    assertEquals("enroll-client", action.questionnaireId)
    assertEquals(QuestionnaireMode.READ_ONLY, action.mode)
    assertEquals(null, action.subjectId)
  }

  @Test
  fun basedOnAccessorReadsParam() {
    val action =
      Action.LaunchQuestionnaire(
        params = mapOf("questionnaireId" to "record-lab-result", "basedOn" to "ServiceRequest/sr-x")
      )
    assertEquals("ServiceRequest/sr-x", action.basedOn)
  }

  @Test
  fun basedOnAccessorIsNullWhenAbsent() {
    val action = Action.LaunchQuestionnaire(params = mapOf("questionnaireId" to "q"))
    assertNull(action.basedOn)
  }

  @Test
  fun encounterIdAccessorReadsParam() {
    val action =
      Action.LaunchQuestionnaire(
        params = mapOf("questionnaireId" to "place-lab-order", "encounterId" to "Encounter/e-x")
      )
    assertEquals("Encounter/e-x", action.encounterId)
  }

  @Test
  fun encounterIdAccessorIsNullWhenAbsent() {
    val action = Action.LaunchQuestionnaire(params = mapOf("questionnaireId" to "q"))
    assertNull(action.encounterId)
  }

  @Test
  fun reopenIsOnlyTrueWhenAsked() {
    assertEquals(
      true,
      Action.LaunchQuestionnaire(params = mapOf("questionnaireId" to "q", "reopen" to "true"))
        .reopen,
    )
    assertEquals(false, Action.LaunchQuestionnaire(params = mapOf("questionnaireId" to "q")).reopen)
  }

  @Test
  fun decodesFromJson() {
    val raw =
      """{"type":"launchQuestionnaire","params":{"questionnaireId":"enroll-client","mode":"EDIT"}}"""
    val decoded = json.decodeFromString<Action>(raw)
    assertEquals(QuestionnaireMode.EDIT, (decoded as Action.LaunchQuestionnaire).mode)
    assertEquals("enroll-client", decoded.questionnaireId)
  }
}
