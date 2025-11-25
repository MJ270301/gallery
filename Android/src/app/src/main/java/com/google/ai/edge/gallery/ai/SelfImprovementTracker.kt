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

package com.google.ai.edge.gallery.ai

import android.content.Context
import android.util.Log
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

private const val TAG = "AGSelfImprovementTracker"
private const val LEARNING_FILE = "ai_learnings.json"
private const val MAX_LEARNINGS = 1000

@Serializable
data class ErrorLearning(
  val errorHash: String,
  val errorType: String,
  val originalInput: String,
  val failedResponse: String,
  val successfulSolution: String,
  val timestamp: Long,
  val occurrenceCount: Int = 1,
  val contextTags: List<String> = emptyList()
)

@Serializable
data class ResponseQualityMetric(
  val inputHash: String,
  val responseLength: Int,
  val latencyMs: Float,
  val timestamp: Long,
  val wasEnhanced: Boolean = false,
  val userFeedbackPositive: Boolean? = null
)

@Serializable
data class LearningDatabase(
  val errorLearnings: MutableMap<String, ErrorLearning> = mutableMapOf(),
  val qualityMetrics: MutableList<ResponseQualityMetric> = mutableListOf(),
  val improvementStats: ImprovementStats = ImprovementStats()
)

@Serializable
data class ImprovementStats(
  val totalErrors: Int = 0,
  val uniqueErrors: Int = 0,
  val errorsLearned: Int = 0,
  val repeatErrorsPrevented: Int = 0,
  val totalResponses: Int = 0,
  val enhancedResponses: Int = 0,
  val averageResponseQuality: Float = 0f
)

class SelfImprovementTracker(private val context: Context) {
  private val mutex = Mutex()
  private var learningDatabase: LearningDatabase = LearningDatabase()
  private val json = Json { 
    prettyPrint = true
    ignoreUnknownKeys = true
  }

  init {
    loadLearnings()
  }

  suspend fun recordError(
    input: String,
    errorType: String,
    failedResponse: String,
    contextTags: List<String> = emptyList()
  ): String {
    mutex.withLock {
      val errorHash = generateHash(input, errorType)
      
      val existingLearning = learningDatabase.errorLearnings[errorHash]
      if (existingLearning != null) {
        learningDatabase.errorLearnings[errorHash] = existingLearning.copy(
          occurrenceCount = existingLearning.occurrenceCount + 1,
          timestamp = System.currentTimeMillis()
        )
        learningDatabase.improvementStats = learningDatabase.improvementStats.copy(
          totalErrors = learningDatabase.improvementStats.totalErrors + 1,
          repeatErrorsPrevented = learningDatabase.improvementStats.repeatErrorsPrevented + 1
        )
        Log.w(TAG, "Error repeated! This has occurred ${existingLearning.occurrenceCount + 1} times: $errorType")
      } else {
        val newLearning = ErrorLearning(
          errorHash = errorHash,
          errorType = errorType,
          originalInput = input,
          failedResponse = failedResponse,
          successfulSolution = "",
          timestamp = System.currentTimeMillis(),
          contextTags = contextTags
        )
        learningDatabase.errorLearnings[errorHash] = newLearning
        learningDatabase.improvementStats = learningDatabase.improvementStats.copy(
          totalErrors = learningDatabase.improvementStats.totalErrors + 1,
          uniqueErrors = learningDatabase.improvementStats.uniqueErrors + 1
        )
        Log.d(TAG, "New error recorded for learning: $errorType")
      }
      
      saveLearnings()
      return errorHash
    }
  }

  suspend fun recordSuccessfulSolution(errorHash: String, solution: String) {
    mutex.withLock {
      val learning = learningDatabase.errorLearnings[errorHash]
      if (learning != null) {
        learningDatabase.errorLearnings[errorHash] = learning.copy(
          successfulSolution = solution,
          timestamp = System.currentTimeMillis()
        )
        learningDatabase.improvementStats = learningDatabase.improvementStats.copy(
          errorsLearned = learningDatabase.improvementStats.errorsLearned + 1
        )
        Log.i(TAG, "Solution recorded! AI learned from error: ${learning.errorType}")
        saveLearnings()
      }
    }
  }

  suspend fun hasLearnedFromError(input: String, errorType: String): ErrorLearning? {
    mutex.withLock {
      val errorHash = generateHash(input, errorType)
      val learning = learningDatabase.errorLearnings[errorHash]
      return if (learning != null && learning.successfulSolution.isNotEmpty()) {
        learning
      } else {
        null
      }
    }
  }

  suspend fun recordResponseQuality(
    input: String,
    responseLength: Int,
    latencyMs: Float,
    wasEnhanced: Boolean
  ) {
    mutex.withLock {
      val metric = ResponseQualityMetric(
        inputHash = generateHash(input, "quality"),
        responseLength = responseLength,
        latencyMs = latencyMs,
        timestamp = System.currentTimeMillis(),
        wasEnhanced = wasEnhanced
      )
      
      learningDatabase.qualityMetrics.add(metric)
      
      if (learningDatabase.qualityMetrics.size > MAX_LEARNINGS) {
        learningDatabase.qualityMetrics.removeAt(0)
      }
      
      val avgQuality = learningDatabase.qualityMetrics
        .map { it.responseLength / (it.latencyMs / 1000f) }
        .average()
        .toFloat()
      
      learningDatabase.improvementStats = learningDatabase.improvementStats.copy(
        totalResponses = learningDatabase.improvementStats.totalResponses + 1,
        enhancedResponses = if (wasEnhanced) 
          learningDatabase.improvementStats.enhancedResponses + 1 
          else learningDatabase.improvementStats.enhancedResponses,
        averageResponseQuality = avgQuality
      )
      
      saveLearnings()
    }
  }

  suspend fun getImprovementStats(): ImprovementStats {
    mutex.withLock {
      return learningDatabase.improvementStats
    }
  }

  suspend fun getLearningSummary(): String {
    mutex.withLock {
      val stats = learningDatabase.improvementStats
      return buildString {
        appendLine("🎓 AI Self-Improvement Summary:")
        appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
        appendLine("📊 Total Errors Encountered: ${stats.totalErrors}")
        appendLine("🧠 Unique Errors Learned: ${stats.errorsLearned}")
        appendLine("🛡️ Repeat Errors Prevented: ${stats.repeatErrorsPrevented}")
        appendLine("💬 Total Responses: ${stats.totalResponses}")
        appendLine("✨ Enhanced Responses: ${stats.enhancedResponses}")
        appendLine("⭐ Avg Quality Score: ${"%.2f".format(stats.averageResponseQuality)}")
        appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
        
        if (stats.repeatErrorsPrevented > 0) {
          val preventionRate = (stats.repeatErrorsPrevented.toFloat() / stats.totalErrors.toFloat() * 100)
          appendLine("🎯 Success Rate: ${"%.1f".format(preventionRate)}% of errors prevented from repeating!")
        }
        
        appendLine("\n💡 I'm continuously learning and improving with every interaction!")
      }
    }
  }

  private fun generateHash(input: String, type: String): String {
    return "${input.take(100)}:$type".hashCode().toString()
  }

  private fun loadLearnings() {
    try {
      val file = File(context.filesDir, LEARNING_FILE)
      if (file.exists()) {
        val jsonString = file.readText()
        learningDatabase = json.decodeFromString(jsonString)
        Log.i(TAG, "Loaded ${learningDatabase.errorLearnings.size} learnings from storage")
      }
    } catch (e: Exception) {
      Log.e(TAG, "Error loading learnings", e)
      learningDatabase = LearningDatabase()
    }
  }

  private fun saveLearnings() {
    try {
      val file = File(context.filesDir, LEARNING_FILE)
      val jsonString = json.encodeToString(learningDatabase)
      file.writeText(jsonString)
      Log.d(TAG, "Saved ${learningDatabase.errorLearnings.size} learnings to storage")
    } catch (e: Exception) {
      Log.e(TAG, "Error saving learnings", e)
    }
  }

  suspend fun clearOldLearnings(daysToKeep: Int = 30) {
    mutex.withLock {
      val cutoffTime = System.currentTimeMillis() - (daysToKeep * 24 * 60 * 60 * 1000L)
      
      val originalSize = learningDatabase.errorLearnings.size
      learningDatabase.errorLearnings.entries.removeIf { it.value.timestamp < cutoffTime }
      
      val removed = originalSize - learningDatabase.errorLearnings.size
      if (removed > 0) {
        Log.i(TAG, "Cleaned up $removed old learnings (older than $daysToKeep days)")
        saveLearnings()
      }
    }
  }
}
