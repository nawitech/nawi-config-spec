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
package org.smartgregister.opensrp.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import org.smartgregister.opensrp.config.model.Status
import org.smartgregister.opensrp.config.serialization.ConfigJson

class StatusSerializationTest {

  @Test
  fun label_status_round_trips() {
    val json = """{"type":"label","field":"overdueCount","text":"overdue","tone":"critical"}"""
    val decoded = ConfigJson.decodeFromString(Status.serializer(), json)
    assertIs<Status.Label>(decoded)
    assertEquals("overdueCount", decoded.field)
    assertEquals("overdue", decoded.text)
    assertEquals("critical", decoded.tone)
    val reEncoded = ConfigJson.encodeToString(Status.serializer(), decoded)
    val reDecoded = ConfigJson.decodeFromString(Status.serializer(), reEncoded)
    assertEquals(decoded, reDecoded)
  }

  @Test
  fun label_status_tone_is_optional() {
    val json = """{"type":"label","field":"visitCount","text":"visits"}"""
    val decoded = ConfigJson.decodeFromString(Status.serializer(), json)
    assertIs<Status.Label>(decoded)
    assertEquals("visitCount", decoded.field)
    assertEquals("visits", decoded.text)
    assertEquals(null, decoded.tone)
  }
}
