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
package org.smartgregister.opensrp.config.serialization

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.smartgregister.opensrp.config.model.ConfigBundle

/** Decodes a [ConfigBundle] from a JSON string produced by the config-codegen Gradle plugin. */
fun loadConfigBundle(json: String): ConfigBundle =
  ConfigJson.decodeFromString(ConfigBundle.serializer(), json)

/** The keys whose text a worker reads; identifiers and field names never sit under these. */
private val TRANSLATABLE =
  setOf("label", "title", "message", "header", "text", "pinMessage", "badge")

/**
 * The bundle with every label and title in [language], where its translations say how. Text with no
 * translation stays as written, so a partly translated deployment still shows every screen. Only
 * [language]'s translations are kept; the bundle is loaded again when the language changes.
 */
fun loadConfigBundle(json: String, language: String?): ConfigBundle {
  val bundle = ConfigJson.parseToJsonElement(json).jsonObject
  val kept = JsonObject(bundle["translations"]?.jsonObject.orEmpty().filterKeys { it == language })
  val words =
    language?.let(kept::get)?.jsonObject
      ?: return ConfigJson.decodeFromJsonElement(
        ConfigBundle.serializer(),
        JsonObject(bundle - "translations"),
      )
  fun translate(element: JsonElement, key: String?): JsonElement =
    when (element) {
      is JsonObject ->
        JsonObject(
          element.mapValues { (k, v) -> if (k == "translations") kept else translate(v, k) }
        )
      is JsonArray -> JsonArray(element.map { translate(it, key) })
      is JsonPrimitive ->
        if (element.isString && key in TRANSLATABLE) {
          words[element.content]?.jsonPrimitive?.takeIf { it.isString } ?: element
        } else {
          element
        }
    }
  return ConfigJson.decodeFromJsonElement(ConfigBundle.serializer(), translate(bundle, null))
}
