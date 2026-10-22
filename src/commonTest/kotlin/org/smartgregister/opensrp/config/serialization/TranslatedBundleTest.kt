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

import kotlin.test.Test
import kotlin.test.assertEquals

class TranslatedBundleTest {
  private val bundle =
    """
    {"screens":[{"id":"tasks","title":"Tasks","state":"TaskState",
      "search":{"text":{"on":["task"]}},
      "list":{"layout":"VerticalList","card":{"component":"ListCard","title":{"field":"task"}}}},
      {"id":"stock","title":"Stock movements","state":"StockState"}],
     "translations":{"fr":{"Tasks":"Tâches","task":"tâche"}}}
    """

  @Test
  fun shouldTranslateTitlesAndLeaveFieldNamesAlone() {
    val french = loadConfigBundle(bundle, "fr")
    val tasks = french.screens.single { it.id == "tasks" }

    assertEquals("Tâches", tasks.title)
    assertEquals("task", tasks.list?.card?.title?.field, "a field name is not text a worker reads")
    assertEquals(listOf("task"), tasks.search.text?.on)
    assertEquals(
      "Stock movements",
      french.screens.single { it.id == "stock" }.title,
      "untranslated text stays as written",
    )
  }

  @Test
  fun shouldKeepOnlyTheLanguageItLoadedIn() {
    val multilingual =
      bundle.replace(""""translations":{""", """"translations":{"sw":{"Tasks":"Kazi"},""")

    assertEquals(setOf("fr"), loadConfigBundle(multilingual, "fr").translations.keys)
    assertEquals(emptySet(), loadConfigBundle(multilingual, "en").translations.keys)
  }

  @Test
  fun shouldKeepTheBundleAsWrittenWithoutALanguage() {
    assertEquals("Tasks", loadConfigBundle(bundle, null).screens.first().title)
    assertEquals("Tasks", loadConfigBundle(bundle, "sw").screens.first().title)
  }
}
