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
package org.smartgregister.opensrp.config.dsl

import kotlin.test.Test
import kotlin.test.assertEquals
import org.smartgregister.opensrp.config.model.PagingMode
import org.smartgregister.opensrp.config.model.ScreenSpec
import org.smartgregister.opensrp.config.serialization.ConfigJson

class PagingConfigTest {
  @Test
  fun paging_defaults_to_infinite_scroll_and_is_configurable() {
    val default =
      screenSpec("a") {
        list {
          layout = "VerticalList"
          card("RegisterCard") {}
        }
      }
    assertEquals(PagingMode.INFINITE_SCROLL, default.list?.paging?.mode)

    val paged =
      screenSpec("households") {
        state = "HouseholdListItem"
        search { page(size = 25) }
        list {
          layout = "VerticalList"
          card("RegisterCard") { title = field("name") }
          paging = paged()
        }
      }
    assertEquals(PagingMode.PAGED, paged.list?.paging?.mode)
    assertEquals(25, paged.search.pageSize)

    val json = ConfigJson.encodeToString(ScreenSpec.serializer(), paged)
    assertEquals(paged, ConfigJson.decodeFromString(ScreenSpec.serializer(), json))
  }
}
