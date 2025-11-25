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

import kotlin.math.sqrt

data class BenchmarkResult(
  val modelId: String,
  val taskType: String,
  val ttftMs: Long,
  val decodeSpeedTokensPerSecond: Float,
  val totalDurationMs: Long,
  val tokensGenerated: Int,
  val timestamp: Long = System.currentTimeMillis(),
  val metadata: Map<String, Any> = emptyMap()
)

data class BenchmarkStatistics(
  val modelId: String,
  val taskType: String,
  val runCount: Int,
  val avgTtftMs: Double,
  val avgDecodeSpeed: Double,
  val avgTotalDuration: Double,
  val minTtftMs: Long,
  val maxTtftMs: Long,
  val stdDevTtft: Double,
  val minDecodeSpeed: Float,
  val maxDecodeSpeed: Float,
  val stdDevDecodeSpeed: Double
)

object BenchmarkUtils {
  private val benchmarkResults = mutableListOf<BenchmarkResult>()
  private val maxStoredResults = 1000

  fun addResult(result: BenchmarkResult) {
    synchronized(benchmarkResults) {
      benchmarkResults.add(result)
      if (benchmarkResults.size > maxStoredResults) {
        benchmarkResults.removeAt(0)
      }
    }
  }

  fun getResults(): List<BenchmarkResult> {
    return synchronized(benchmarkResults) {
      benchmarkResults.toList()
    }
  }

  fun getResultsForModel(modelId: String): List<BenchmarkResult> {
    return synchronized(benchmarkResults) {
      benchmarkResults.filter { it.modelId == modelId }
    }
  }

  fun getResultsForTask(taskType: String): List<BenchmarkResult> {
    return synchronized(benchmarkResults) {
      benchmarkResults.filter { it.taskType == taskType }
    }
  }

  fun getStatistics(modelId: String, taskType: String? = null): BenchmarkStatistics? {
    val results = synchronized(benchmarkResults) {
      benchmarkResults.filter { result ->
        result.modelId == modelId && (taskType == null || result.taskType == taskType)
      }
    }

    if (results.isEmpty()) return null

    val ttfts = results.map { it.ttftMs }
    val decodeSpeeds = results.map { it.decodeSpeedTokensPerSecond }
    val durations = results.map { it.totalDurationMs }

    return BenchmarkStatistics(
      modelId = modelId,
      taskType = taskType ?: "all",
      runCount = results.size,
      avgTtftMs = ttfts.average(),
      avgDecodeSpeed = decodeSpeeds.average(),
      avgTotalDuration = durations.average(),
      minTtftMs = ttfts.minOrNull() ?: 0,
      maxTtftMs = ttfts.maxOrNull() ?: 0,
      stdDevTtft = calculateStandardDeviation(ttfts.map { it.toDouble() }),
      minDecodeSpeed = decodeSpeeds.minOrNull() ?: 0f,
      maxDecodeSpeed = decodeSpeeds.maxOrNull() ?: 0f,
      stdDevDecodeSpeed = calculateStandardDeviation(decodeSpeeds.map { it.toDouble() })
    )
  }

  fun compareModels(modelId1: String, modelId2: String): ModelComparison? {
    val stats1 = getStatistics(modelId1) ?: return null
    val stats2 = getStatistics(modelId2) ?: return null

    return ModelComparison(
      model1Id = modelId1,
      model2Id = modelId2,
      model1Stats = stats1,
      model2Stats = stats2,
      ttftDifferenceMs = stats1.avgTtftMs - stats2.avgTtftMs,
      ttftPercentageFaster = calculatePercentageDifference(stats1.avgTtftMs, stats2.avgTtftMs),
      decodeSpeedDifference = stats1.avgDecodeSpeed - stats2.avgDecodeSpeed,
      decodeSpeedPercentageFaster = calculatePercentageDifference(
        stats1.avgDecodeSpeed,
        stats2.avgDecodeSpeed
      ),
      durationDifferenceMs = stats1.avgTotalDuration - stats2.avgTotalDuration,
      durationPercentageFaster = calculatePercentageDifference(
        stats1.avgTotalDuration,
        stats2.avgTotalDuration
      )
    )
  }

  fun exportResults(modelId: String? = null, taskType: String? = null): String {
    val results = synchronized(benchmarkResults) {
      benchmarkResults.filter { result ->
        (modelId == null || result.modelId == modelId) &&
        (taskType == null || result.taskType == taskType)
      }
    }

    val header = "Model ID,Task Type,TTFT (ms),Decode Speed (t/s),Total Duration (ms),Tokens,Timestamp\n"
    val rows = results.joinToString("\n") { result ->
      "${result.modelId},${result.taskType},${result.ttftMs},${result.decodeSpeedTokensPerSecond},${result.totalDurationMs},${result.tokensGenerated},${result.timestamp}"
    }

    return header + rows
  }

  fun clearResults() {
    synchronized(benchmarkResults) {
      benchmarkResults.clear()
    }
  }

  fun clearResultsForModel(modelId: String) {
    synchronized(benchmarkResults) {
      benchmarkResults.removeAll { it.modelId == modelId }
    }
  }

  private fun calculateStandardDeviation(values: List<Double>): Double {
    if (values.isEmpty()) return 0.0
    
    val mean = values.average()
    val variance = values.map { (it - mean) * (it - mean) }.average()
    return sqrt(variance)
  }

  private fun calculatePercentageDifference(value1: Double, value2: Double): Double {
    if (value2 == 0.0) return 0.0
    return ((value1 - value2) / value2) * 100
  }

  fun getPerformanceGrade(stats: BenchmarkStatistics): PerformanceGrade {
    val ttftGrade = when {
      stats.avgTtftMs < 500 -> 5
      stats.avgTtftMs < 1000 -> 4
      stats.avgTtftMs < 2000 -> 3
      stats.avgTtftMs < 5000 -> 2
      else -> 1
    }

    val decodeSpeedGrade = when {
      stats.avgDecodeSpeed > 50 -> 5
      stats.avgDecodeSpeed > 30 -> 4
      stats.avgDecodeSpeed > 15 -> 3
      stats.avgDecodeSpeed > 5 -> 2
      else -> 1
    }

    val avgGrade = (ttftGrade + decodeSpeedGrade) / 2.0

    return PerformanceGrade(
      overallGrade = avgGrade,
      ttftGrade = ttftGrade,
      decodeSpeedGrade = decodeSpeedGrade,
      rating = when {
        avgGrade >= 4.5 -> "Excellent"
        avgGrade >= 3.5 -> "Good"
        avgGrade >= 2.5 -> "Average"
        avgGrade >= 1.5 -> "Below Average"
        else -> "Poor"
      }
    )
  }
}

data class ModelComparison(
  val model1Id: String,
  val model2Id: String,
  val model1Stats: BenchmarkStatistics,
  val model2Stats: BenchmarkStatistics,
  val ttftDifferenceMs: Double,
  val ttftPercentageFaster: Double,
  val decodeSpeedDifference: Double,
  val decodeSpeedPercentageFaster: Double,
  val durationDifferenceMs: Double,
  val durationPercentageFaster: Double
)

data class PerformanceGrade(
  val overallGrade: Double,
  val ttftGrade: Int,
  val decodeSpeedGrade: Int,
  val rating: String
)
