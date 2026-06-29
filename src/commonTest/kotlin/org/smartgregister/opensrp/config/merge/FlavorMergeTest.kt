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
package org.smartgregister.opensrp.config.merge

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class FlavorMergeTest {
  private fun obj(s: String): JsonObject = Json.parseToJsonElement(s).jsonObject

  @Test
  fun objects_deep_merge_and_scalars_replace() {
    val base = obj("""{ "title": "Base", "sync": { "interval": 30, "strategy": "Location" } }""")
    val overlay = obj("""{ "title": "KE", "sync": { "interval": 15 } }""")
    val merged = mergeBundles(base, overlay).jsonObject

    assertEquals("KE", merged["title"]!!.jsonPrimitive.content)
    assertEquals("15", merged["sync"]!!.jsonObject["interval"]!!.jsonPrimitive.content)
    assertEquals("Location", merged["sync"]!!.jsonObject["strategy"]!!.jsonPrimitive.content)
  }

  @Test
  fun identified_lists_merge_by_id_with_add_override_remove() {
    val base =
      obj(
        """{ "items": [ {"id":"a","label":"A"}, {"id":"b","label":"B"}, {"id":"c","label":"C"} ] }"""
      )
    val overlay =
      obj(
        """{ "items": [ {"id":"b","label":"B2"}, {"id":"c","remove":true}, {"id":"d","label":"D"} ] }"""
      )
    val items = mergeBundles(base, overlay).jsonObject["items"]!!.jsonArray
    val byId = items.associate { it.jsonObject["id"]!!.jsonPrimitive.content to it.jsonObject }

    assertEquals(setOf("a", "b", "d"), byId.keys)
    assertEquals("B2", byId["b"]!!["label"]!!.jsonPrimitive.content)
    assertEquals("A", byId["a"]!!["label"]!!.jsonPrimitive.content)
  }

  @Test
  fun plain_arrays_replace() {
    val base = obj("""{ "languages": ["en","sw"] }""")
    val overlay = obj("""{ "languages": ["fr"] }""")
    val merged = mergeBundles(base, overlay).jsonObject["languages"]!!.jsonArray
    assertEquals(1, merged.size)
    assertEquals("fr", merged.first().jsonPrimitive.content)
  }

  @Test
  fun fold_applies_layers_in_order() {
    val base = obj("""{ "title": "Base" }""")
    val country = obj("""{ "title": "KE" }""")
    val role = obj("""{ "title": "KE-CHW" }""")
    val merged = mergeBundles(base, country, role).jsonObject
    assertEquals("KE-CHW", merged["title"]!!.jsonPrimitive.content)
  }
}
