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

import com.google.ai.edge.gallery.data.Model

/**
 * Data class for model performance comparison results.
 */
data class ModelPerformanceComparison(
  val modelName: String,
  val modelSize: Long,
  val averageInferenceTime: Long,  // in milliseconds
  val memoryUsage: Long,         // in MB
  val accuracy: Float?,          // if available
  val energyConsumption: Long?,  // estimated in mWh
  val userRating: Float,         // user satisfaction rating
  val testDate: Long,
  val testPrompt: String
)

/**
 * Data class for benchmark results.
 */
data class BenchmarkResult(
  val modelName: String,
  val metricName: String,
  val value: Double,
  val unit: String,
  val timestamp: Long
)

/**
 * Model comparison utility for comparing AI model performance.
 */
object ModelComparison {
  
  private const val TAG = "ModelComparison"
  private val comparisonResults = mutableMapOf<String, MutableList<ModelPerformanceComparison>>()
  
  /**
   * Runs a performance comparison between multiple models.
   */
  fun runComparison(
    models: List<Model>,
    testPrompt: String,
    iterations: Int = 5
  ): List<ModelPerformanceComparison> {
    val results = mutableListOf<ModelPerformanceComparison>()
    
    models.forEach { model ->
      val comparison = runSingleModelComparison(model, testPrompt, iterations)
      results.add(comparison)
      
      // Store results for historical comparison
      val modelComparisons = comparisonResults.getOrPut(model.name) { mutableListOf() }
      modelComparisons.add(comparison)
      
      // Keep only last 10 comparisons per model
      if (modelComparisons.size > 10) {
        modelComparisons.removeAt(0)
      }
    }
    
    return results.sortedBy { it.averageInferenceTime }
  }
  
  /**
   * Runs performance comparison for a single model.
   */
  private fun runSingleModelComparison(
    model: Model,
    testPrompt: String,
    iterations: Int
  ): ModelPerformanceComparison {
    val inferenceTimes = mutableListOf<Long>()
    
    // Run multiple iterations to get average performance
    repeat(iterations) {
      val inferenceTime = PerformanceMonitor.measure("model_inference_${model.name}") {
        // Simulate model inference - this would be replaced with actual inference call
        simulateInference(model)
      }
      inferenceTimes.add(inferenceTime)
    }
    
    val averageTime = inferenceTimes.average().toLong()
    val memoryUsage = estimateMemoryUsage(model)
    val energyConsumption = estimateEnergyConsumption(averageTime, model.sizeInBytes)
    
    return ModelPerformanceComparison(
      modelName = model.name,
      modelSize = model.sizeInBytes,
      averageInferenceTime = averageTime,
      memoryUsage = memoryUsage,
      accuracy = null, // Would be calculated based on test results
      energyConsumption = energyConsumption,
      userRating = calculateUserRating(averageTime, memoryUsage),
      testDate = System.currentTimeMillis(),
      testPrompt = testPrompt
    )
  }
  
  /**
   * Simulates model inference for testing purposes.
   */
  private fun simulateInference(model: Model) {
    // Simulate different inference times based on model size
    val baseTime = model.sizeInBytes / (1024 * 1024) // Convert to MB
    Thread.sleep((baseTime / 10).coerceAtLeast(50).coerceAtMost(500)) // 50-500ms simulation
  }
  
  /**
   * Estimates memory usage for a model.
   */
  private fun estimateMemoryUsage(model: Model): Long {
    // Rough estimation: model size + 50% overhead
    return (model.sizeInBytes * 1.5 / (1024 * 1024)).toLong() // in MB
  }
  
  /**
   * Estimates energy consumption based on inference time and model size.
   */
  private fun estimateEnergyConsumption(inferenceTime: Long, modelSize: Long): Long {
    // Simplified energy estimation model
    val powerPerSecond = 2.0 // watts (estimated for mobile device)
    val timeInSeconds = inferenceTime / 1000.0
    val energyInWattHours = (powerPerSecond * timeInSeconds) / 3600
    return (energyInWattHours * 1000).toLong() // convert to mWh
  }
  
  /**
   * Calculates user rating based on performance metrics.
   */
  private fun calculateUserRating(inferenceTime: Long, memoryUsage: Long): Float {
    // Rating based on speed and memory efficiency (1.0 - 5.0)
    val speedScore = when {
      inferenceTime < 100 -> 5.0f
      inferenceTime < 500 -> 4.0f
      inferenceTime < 1000 -> 3.0f
      inferenceTime < 2000 -> 2.0f
      else -> 1.0f
    }
    
    val memoryScore = when {
      memoryUsage < 500 -> 5.0f
      memoryUsage < 1000 -> 4.0f
      memoryUsage < 2000 -> 3.0f
      memoryUsage < 4000 -> 2.0f
      else -> 1.0f
    }
    
    return (speedScore + memoryScore) / 2f
  }
  
  /**
   * Gets historical comparison results for a model.
   */
  fun getHistoricalComparisons(modelName: String): List<ModelPerformanceComparison> {
    return comparisonResults[modelName]?.toList() ?: emptyList()
  }
  
  /**
   * Gets the best performing model for a specific metric.
   */
  fun getBestModel(
    metric: ComparisonMetric = ComparisonMetric.SPEED
  ): ModelPerformanceComparison? {
    val allComparisons = comparisonResults.values.flatten()
    
    return when (metric) {
      ComparisonMetric.SPEED -> allComparisons.minByOrNull { it.averageInferenceTime }
      ComparisonMetric.MEMORY -> allComparisons.minByOrNull { it.memoryUsage }
      ComparisonMetric.ENERGY -> allComparisons.minByOrNull { it.energyConsumption ?: Long.MAX_VALUE }
      ComparisonMetric.RATING -> allComparisons.maxByOrNull { it.userRating }
    }
  }
  
  /**
   * Generates a comparison report.
   */
  fun generateReport(comparisons: List<ModelPerformanceComparison>): String {
    if (comparisons.isEmpty()) return "No comparison data available"
    
    val report = StringBuilder()
    report.appendLine("=== Model Performance Comparison Report ===")
    report.appendLine("Generated: ${java.util.Date()}")
    report.appendLine("Test Prompt: ${comparisons.firstOrNull()?.testPrompt ?: "N/A"}")
    report.appendLine()
    
    comparisons.forEach { comparison ->
      report.appendLine("Model: ${comparison.modelName}")
      report.appendLine("  Size: ${formatBytes(comparison.modelSize)}")
      report.appendLine("  Avg Inference: ${comparison.averageInferenceTime}ms")
      report.appendLine("  Memory Usage: ${comparison.memoryUsage}MB")
      comparison.energyConsumption?.let {
        report.appendLine("  Energy: ${it}mWh")
      }
      report.appendLine("  User Rating: ${"%.1f".format(comparison.userRating)}/5.0")
      report.appendLine()
    }
    
    // Add winner
    val fastest = comparisons.minByOrNull { it.averageInferenceTime }
    val mostEfficient = comparisons.minByOrNull { it.memoryUsage }
    val highestRated = comparisons.maxByOrNull { it.userRating }
    
    fastest?.let {
      report.appendLine("Fastest Model: ${it.modelName} (${it.averageInferenceTime}ms)")
    }
    mostEfficient?.let {
      report.appendLine("Most Memory Efficient: ${it.modelName} (${it.memoryUsage}MB)")
    }
    highestRated?.let {
      report.appendLine("Highest Rated: ${it.modelName} (${"%.1f".format(it.userRating)}/5.0)")
    }
    
    return report.toString()
  }
  
  /**
   * Formats bytes to human-readable format.
   */
  private fun formatBytes(bytes: Long): String {
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    
    return when {
      gb >= 1 -> "%.1f GB".format(gb)
      mb >= 1 -> "%.1f MB".format(mb)
      kb >= 1 -> "%.1f KB".format(kb)
      else -> "$bytes B"
    }
  }
}

/**
 * Metrics available for model comparison.
 */
enum class ComparisonMetric {
  SPEED,
  MEMORY,
  ENERGY,
  RATING
}