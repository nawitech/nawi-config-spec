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
import kotlin.test.assertTrue
import org.smartgregister.opensrp.config.merge.mergeBundleStrings
import org.smartgregister.opensrp.config.model.ConfigBundle
import org.smartgregister.opensrp.config.serialization.ConfigJson

class BundleMergeTest {
  private val base =
    """
    {
      "navigation": [{
        "id": "main",
        "groups": [{
          "id": "registers", "title": "Registers",
          "items": [
            {"id":"households","label":"All households","icon":"home"},
            {"id":"sick","label":"Sick","icon":"sick"}
          ]
        }]
      }]
    }
    """
      .trimIndent()

  private val keChw =
    """
    {
      "navigation": [{
        "id": "main",
        "groups": [{
          "id": "registers",
          "items": [
            {"id":"households","label":"Kaya zote"},
            {"id":"sick","remove":true},
            {"id":"ancClients","label":"ANC clients","icon":"pregnant"}
          ]
        }]
      }]
    }
    """
      .trimIndent()

  @Test
  fun flavor_overlay_relabels_removes_and_adds_nav_items() {
    val merged = ConfigJson.parseToJsonElement(mergeBundleStrings(base, keChw))
    val items =
      merged
        .let { it as kotlinx.serialization.json.JsonObject }["navigation"]!!
        .let {
          (it as kotlinx.serialization.json.JsonArray).first()
            as kotlinx.serialization.json.JsonObject
        }["groups"]!!
        .let {
          (it as kotlinx.serialization.json.JsonArray).first()
            as kotlinx.serialization.json.JsonObject
        }["items"]!!
        .let { it as kotlinx.serialization.json.JsonArray }
        .map { (it as kotlinx.serialization.json.JsonObject) }

    val byId = items.associate { it["id"]!!.toString().trim('"') to it }
    assertEquals(setOf("households", "ancClients"), byId.keys)
    assertEquals("\"Kaya zote\"", byId["households"]!!["label"]!!.toString())
    assertTrue(byId["households"]!!.containsKey("icon"))
  }

  @Test
  fun config_bundle_round_trips() {
    val bundle = ConfigBundle()
    val json = ConfigJson.encodeToString(ConfigBundle.serializer(), bundle)
    assertEquals(bundle, ConfigJson.decodeFromString(ConfigBundle.serializer(), json))
  }
}
