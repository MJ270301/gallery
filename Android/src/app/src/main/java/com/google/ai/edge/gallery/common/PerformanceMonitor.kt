/*
 * Copyright 2025 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.ai.edge.gallery.common

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.system.measureTimeMillis

private const val TAG = "PerformanceMonitor"

data class PerformanceMetrics(
  val operationName: String,
  val durationMs: Long,
  val timestamp: Long = System.currentTimeMillis(),
  val metadata: Map<String, Any> = emptyMap()
)

object PerformanceMonitor {
  private val _metrics = MutableStateFlow<List<PerformanceMetrics>>(emptyList())
  val metrics: StateFlow<List<PerformanceMetrics>> = _metrics.asStateFlow()

  private val maxStoredMetrics = 100

  suspend fun <T> measureOperation(
    operationName: String,
    metadata: Map<String, Any> = emptyMap(),
    block: suspend () -> T
  ): T {
    var result: T
    val duration = measureTimeMillis {
      result = block()
    }

    val metric = PerformanceMetrics(
      operationName = operationName,
      durationMs = duration,
      metadata = metadata
    )

    addMetric(metric)
    Log.d(TAG, "Operation '$operationName' took ${duration}ms")

    return result
  }

  fun <T> measureOperationSync(
    operationName: String,
    metadata: Map<String, Any> = emptyMap(),
    block: () -> T
  ): T {
    var result: T
    val duration = measureTimeMillis {
      result = block()
    }

    val metric = PerformanceMetrics(
      operationName = operationName,
      durationMs = duration,
      metadata = metadata
    )

    addMetric(metric)
    Log.d(TAG, "Operation '$operationName' took ${duration}ms")

    return result
  }

  private fun addMetric(metric: PerformanceMetrics) {
    val currentMetrics = _metrics.value.toMutableList()
    currentMetrics.add(metric)
    if (currentMetrics.size > maxStoredMetrics) {
      currentMetrics.removeAt(0)
    }
    _metrics.value = currentMetrics
  }

  fun getMetricsByOperation(operationName: String): List<PerformanceMetrics> {
    return _metrics.value.filter { it.operationName == operationName }
  }

  fun getAverageDuration(operationName: String): Long {
    val operationMetrics = getMetricsByOperation(operationName)
    return if (operationMetrics.isEmpty()) {
      0L
    } else {
      operationMetrics.map { it.durationMs }.average().toLong()
    }
  }

  fun clearMetrics() {
    _metrics.value = emptyList()
  }

  fun getStatistics(operationName: String): OperationStatistics? {
    val operationMetrics = getMetricsByOperation(operationName)
    if (operationMetrics.isEmpty()) return null

    val durations = operationMetrics.map { it.durationMs }
    return OperationStatistics(
      operationName = operationName,
      count = durations.size,
      averageMs = durations.average().toLong(),
      minMs = durations.minOrNull() ?: 0L,
      maxMs = durations.maxOrNull() ?: 0L,
      totalMs = durations.sum()
    )
  }
}

data class OperationStatistics(
  val operationName: String,
  val count: Int,
  val averageMs: Long,
  val minMs: Long,
  val maxMs: Long,
  val totalMs: Long
)
