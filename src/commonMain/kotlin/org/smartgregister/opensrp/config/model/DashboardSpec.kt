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

import kotlinx.serialization.Serializable

/** A reporting dashboard: a KPI strip and a set of chart tiles, each bound to a named report. */
@Serializable
data class DashboardSpec(
  val subtitle: String? = null,
  val period: PeriodSpec? = null,
  val export: List<String> = emptyList(),
  val kpis: List<KpiTile> = emptyList(),
  val tiles: List<ReportTile> = emptyList(),
)

@Serializable
data class PeriodSpec(val default: String? = null, val binds: List<String> = emptyList())

@Serializable
data class KpiTile(
  val report: String,
  val measure: String,
  val label: String,
  /** `"percent"` renders the value as a percentage; `null` renders it as-is. */
  val format: String? = null,
  /** `"prevPeriod"` shows a delta vs the previous period; `null` shows no delta. */
  val delta: String? = null,
)

@Serializable data class ReportSeries(val measure: String, val label: String? = null)

/**
 * One chart tile. [visual] is a womblot visual type (`bar`, `barStacked`, `hbar`, `line`,
 * `lineCurved`, `area`, `donut`, `pie`, `targetBar`, `bullet`, `radar`). The remaining fields bind
 * the report's dimensions/measures to that visual.
 */
@Serializable
data class ReportTile(
  val visual: String,
  val report: String,
  val title: String? = null,
  val x: String? = null,
  val category: String? = null,
  val measure: String? = null,
  val series: List<ReportSeries> = emptyList(),
  val target: Float? = null,
  val centerLabel: String? = null,
)
