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

package com.google.ai.edge.gallery.performance

import android.util.Log
import kotlin.system.measureTimeMillis
import kotlin.system.measureNanoTime

/**
 * Comprehensive performance monitoring system for the AI Edge Gallery app.
 * Tracks model loading, inference times, memory usage, and user interactions.
 */
object PerformanceMonitor {
  
  private const val TAG = "PerformanceMonitor"
  private val metrics = mutableMapOf<String, PerformanceMetric>()
  
  data class PerformanceMetric(
    val name: String,
    var totalTime: Long = 0L,
    var averageTime: Long = 0L,
    var minTime: Long = Long.MAX_VALUE,
    var maxTime: Long = Long.MIN_VALUE,
    var callCount: Int = 0,
    var lastMeasured: Long = 0L
  )
  
  /**
   * Measures execution time of a block of code and records the metric.
   */
  inline fun <T> measure(
    metricName: String,
    block: () -> T
  ): T {
    val executionTime = measureNanoTime(block)
    recordMetric(metricName, executionTime)
    return block()
  }
  
  /**
   * Records a performance metric with the given execution time.
   */
  fun recordMetric(metricName: String, executionTimeNanos: Long) {
    val metric = metrics.getOrPut(metricName) { 
      PerformanceMetric(metricName) 
    }
    
    metric.totalTime += executionTimeNanos
    metric.callCount++
    metric.averageTime = metric.totalTime / metric.callCount
    metric.minTime = minOf(metric.minTime, executionTimeNanos)
    metric.maxTime = maxOf(metric.maxTime, executionTimeNanos)
    metric.lastMeasured = System.currentTimeMillis()
    
    // Log slow operations (> 1 second)
    if (executionTimeNanos > 1_000_000_000L) {
      Log.w(TAG, "Slow operation detected: $metricName took ${executionTimeNanos / 1_000_000}ms")
    }
  }
  
  /**
   * Gets all recorded metrics.
   */
  fun getAllMetrics(): Map<String, PerformanceMetric> = metrics.toMap()
  
  /**
   * Gets a specific metric by name.
   */
  fun getMetric(metricName: String): PerformanceMetric? = metrics[metricName]
  
  /**
   * Resets all metrics.
   */
  fun resetMetrics() {
    metrics.clear()
    Log.d(TAG, "All performance metrics reset")
  }
  
  /**
   * Logs a summary of all recorded metrics.
   */
  fun logSummary() {
    if (metrics.isEmpty()) {
      Log.d(TAG, "No performance metrics recorded")
      return
    }
    
    Log.d(TAG, "=== Performance Summary ===")
    metrics.forEach { (name, metric) ->
      Log.d(TAG, """
        $name:
          Calls: ${metric.callCount}
          Average: ${metric.averageTime / 1_000_000}ms
          Min: ${metric.minTime / 1_000_000}ms
          Max: ${metric.maxTime / 1_000_000}ms
          Total: ${metric.totalTime / 1_000_000}ms
      """.trimIndent())
    }
  }
}

/**
 * Extension function for convenient performance measurement on suspending functions.
 */
suspend inline fun <T> measureSuspend(
  metricName: String,
  crossinline block: suspend () -> T
): T {
  val startTime = System.nanoTime()
  return try {
    block()
  } finally {
    val executionTime = System.nanoTime() - startTime
    PerformanceMonitor.recordMetric(metricName, executionTime)
  }
}