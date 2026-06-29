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

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import org.smartgregister.opensrp.config.serialization.ConfigJson

fun mergeBundles(base: JsonElement, vararg overlays: JsonElement): JsonElement =
  overlays.fold(base, ::mergeElement)

fun mergeBundleStrings(base: String, vararg overlays: String): String {
  val merged =
    mergeBundles(
      ConfigJson.parseToJsonElement(base),
      *overlays.map(ConfigJson::parseToJsonElement).toTypedArray(),
    )
  return ConfigJson.encodeToString(JsonElement.serializer(), merged)
}

private fun mergeElement(base: JsonElement, overlay: JsonElement): JsonElement =
  when {
    base is JsonObject && overlay is JsonObject -> mergeObject(base, overlay)
    base is JsonArray && overlay is JsonArray && base.isIdentified() && overlay.isIdentified() ->
      mergeIdentified(base, overlay)
    else -> overlay
  }

private fun mergeObject(base: JsonObject, overlay: JsonObject): JsonObject {
  val result = base.toMutableMap()
  for ((key, overlayValue) in overlay) {
    val baseValue = result[key]
    result[key] = if (baseValue == null) overlayValue else mergeElement(baseValue, overlayValue)
  }
  return JsonObject(result)
}

private fun mergeIdentified(base: JsonArray, overlay: JsonArray): JsonArray {
  val order = LinkedHashMap<String, JsonObject>()
  base.forEach { order[it.id()] = it as JsonObject }
  for (item in overlay.map { it as JsonObject }) {
    val id = item.id()
    when {
      item.isRemoval() -> order.remove(id)
      order.containsKey(id) -> order[id] = mergeObject(order.getValue(id), item)
      else -> order[id] = item
    }
  }
  return JsonArray(order.values.toList())
}

private fun JsonArray.isIdentified(): Boolean =
  isNotEmpty() && all { it is JsonObject && it.containsKey("id") }

private fun JsonElement.id(): String = (this as JsonObject).getValue("id").jsonPrimitive.content

private fun JsonObject.isRemoval(): Boolean =
  (this["remove"] as? JsonPrimitive)?.takeIf {
    it.contentOrNull == "true" || runCatching { it.boolean }.getOrDefault(false)
  } != null
