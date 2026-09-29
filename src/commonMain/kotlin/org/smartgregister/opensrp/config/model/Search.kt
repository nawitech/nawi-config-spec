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

enum class SearchMode {
  COLLECTION,
  BY_ID,
}

enum class SortOrder {
  ASC,
  DESC,
}

enum class BoolOp {
  AND,
  OR,
}

enum class StringMatch {
  STARTS_WITH,
  EXACT,
  CONTAINS,
}

enum class DateComparator {
  EQ,
  GE,
  GT,
  LE,
  LT,
  NE,
}

@Serializable
sealed interface Criterion {
  @Serializable @SerialName("token") data class Token(val value: String) : Criterion

  @Serializable
  @SerialName("string")
  data class StringValue(val value: String, val match: StringMatch = StringMatch.STARTS_WITH) :
    Criterion

  @Serializable
  @SerialName("date")
  data class DateValue(val comparator: DateComparator, val value: String) : Criterion

  @Serializable @SerialName("reference") data class ReferenceValue(val value: String) : Criterion

  @Serializable
  @SerialName("number")
  data class NumberValue(val comparator: DateComparator, val value: String) : Criterion
}

@Serializable
data class Filter(
  val param: String,
  val criteria: List<Criterion>,
  val operation: BoolOp = BoolOp.OR,
)

@Serializable data class Sort(val param: String, val order: SortOrder = SortOrder.DESC)

@Serializable data class TextSearch(val on: List<String>)

@Serializable
data class SearchSpec(
  val mode: SearchMode = SearchMode.COLLECTION,
  val filters: List<Filter> = emptyList(),
  val sort: Sort? = null,
  val pageSize: Int? = null,
  val text: TextSearch? = null,
  /**
   * Declares that [filters] fully cover the view's `where`, letting a register's badge be counted
   * in the database instead of projecting every row. Set it only when the two genuinely agree; a
   * `where` the filters do not express would make the badge overcount.
   */
  val countInDatabase: Boolean = false,
)
