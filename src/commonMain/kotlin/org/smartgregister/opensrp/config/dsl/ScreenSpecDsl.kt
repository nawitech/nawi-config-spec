/*
 * Copyright 2024-2026 Open Health Stack Foundation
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

import org.smartgregister.opensrp.config.model.Action
import org.smartgregister.opensrp.config.model.BoolOp
import org.smartgregister.opensrp.config.model.CardSpec
import org.smartgregister.opensrp.config.model.Criterion
import org.smartgregister.opensrp.config.model.DetailSpec
import org.smartgregister.opensrp.config.model.EmptyState
import org.smartgregister.opensrp.config.model.FieldRef
import org.smartgregister.opensrp.config.model.Filter
import org.smartgregister.opensrp.config.model.Leading
import org.smartgregister.opensrp.config.model.ListSpec
import org.smartgregister.opensrp.config.model.PagingMode
import org.smartgregister.opensrp.config.model.PagingSpec
import org.smartgregister.opensrp.config.model.ScreenSpec
import org.smartgregister.opensrp.config.model.SearchMode
import org.smartgregister.opensrp.config.model.SearchSpec
import org.smartgregister.opensrp.config.model.Sort
import org.smartgregister.opensrp.config.model.SortOption
import org.smartgregister.opensrp.config.model.SortOrder
import org.smartgregister.opensrp.config.model.Status
import org.smartgregister.opensrp.config.model.TextSearch

@ConfigDsl
class FilterBuilder {
  private val criteria = mutableListOf<Criterion>()
  var operation: BoolOp = BoolOp.OR

  fun token(value: String) {
    criteria += Criterion.Token(value)
  }

  fun token(value: Boolean) {
    criteria += Criterion.Token(value.toString())
  }

  fun string(value: String) {
    criteria += Criterion.StringValue(value)
  }

  internal fun build(param: String): Filter = Filter(param, criteria.toList(), operation)
}

@ConfigDsl
class SearchBuilder {
  var mode: SearchMode = SearchMode.COLLECTION
  private val filters = mutableListOf<Filter>()
  private var sort: Sort? = null
  private var pageSize: Int? = null
  private var text: TextSearch? = null

  fun filter(param: String, block: FilterBuilder.() -> Unit) {
    filters += FilterBuilder().apply(block).build(param)
  }

  fun sort(param: String, order: SortOrder = SortOrder.DESC) {
    sort = Sort(param, order)
  }

  fun page(size: Int) {
    pageSize = size
  }

  fun text(vararg on: String) {
    text = TextSearch(on.toList())
  }

  internal fun build(): SearchSpec = SearchSpec(mode, filters.toList(), sort, pageSize, text)
}

@ConfigDsl
class CardBuilder(private val component: String) {
  var leading: Leading? = null
  var title: FieldRef? = null
  var subtitle: List<FieldRef> = emptyList()
  var status: Status? = null
  var onClick: Action? = null

  internal fun build(): CardSpec = CardSpec(component, leading, title, subtitle, status, onClick)
}

fun infiniteScroll(): PagingSpec = PagingSpec(PagingMode.INFINITE_SCROLL)

fun paged(): PagingSpec = PagingSpec(PagingMode.PAGED)

@ConfigDsl
class ListBuilder {
  var layout: String = "VerticalList"
  var paging: PagingSpec = PagingSpec()
  private var card: CardSpec? = null
  private val sortOptions = mutableListOf<SortOption>()
  private var empty: EmptyState? = null

  fun card(component: String, block: CardBuilder.() -> Unit) {
    card = CardBuilder(component).apply(block).build()
  }

  fun sortOption(label: String, param: String) {
    sortOptions += SortOption(label, param)
  }

  fun empty(title: String) {
    empty = EmptyState(title)
  }

  internal fun build(): ListSpec =
    ListSpec(
      layout,
      requireNotNull(card) { "list { } requires a card { }" },
      paging,
      sortOptions.toList(),
      empty,
    )
}

@ConfigDsl
class ScreenBuilder(private val id: String) {
  var title: String? = null
  var state: String? = null
  var pivot: String? = null
  var threePane: Boolean = false
  private var search: SearchSpec = SearchSpec()
  private var list: ListSpec? = null
  private var detail: DetailSpec? = null
  private var supporting: DetailSpec? = null

  fun search(block: SearchBuilder.() -> Unit) {
    search = SearchBuilder().apply(block).build()
  }

  fun list(block: ListBuilder.() -> Unit) {
    list = ListBuilder().apply(block).build()
  }

  fun detail(block: DetailBuilder.() -> Unit) {
    detail = DetailBuilder().apply(block).build()
  }

  fun supporting(block: DetailBuilder.() -> Unit) {
    supporting = DetailBuilder().apply(block).build()
  }

  internal fun build(): ScreenSpec =
    ScreenSpec(
      id = id,
      title = title,
      state = state,
      pivot = pivot,
      search = search,
      list = list,
      detail = detail,
      supporting = supporting,
      threePane = threePane,
    )
}

fun screenSpec(id: String, block: ScreenBuilder.() -> Unit): ScreenSpec =
  ScreenBuilder(id).apply(block).build()
