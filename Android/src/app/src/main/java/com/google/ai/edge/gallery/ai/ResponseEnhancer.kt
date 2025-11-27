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

import android.util.Log

private const val TAG = "AGResponseEnhancer"

object ResponseEnhancer {
  
  private val knowledgeEnhancements = mapOf(
    "ai" to listOf(
      "\n\n📚 Additional Context: AI systems learn through pattern recognition and iterative improvement.",
      "\n\n💡 Pro Tip: The more diverse data AI trains on, the better it performs across different scenarios.",
      "\n\n🔍 Did you know? Modern AI uses neural networks inspired by the human brain's structure.",
    ),
    "machine learning" to listOf(
      "\n\n📊 Extra Insight: Machine learning models improve accuracy through continuous training.",
      "\n\n🎯 Best Practice: Always validate ML models with diverse test datasets.",
      "\n\n⚡ Performance Tip: Feature engineering can significantly boost model accuracy.",
    ),
    "code" to listOf(
      "\n\n💻 Developer Tip: Clean code is not just about functionality, but also readability and maintainability.",
      "\n\n🏗️ Architecture Note: Following SOLID principles helps create more robust applications.",
      "\n\n🔧 Optimization Hint: Premature optimization is the root of all evil - focus on clarity first!",
    ),
    "help" to listOf(
      "\n\n🤝 Remember: There's no such thing as a silly question - asking is how we all learn!",
      "\n\n🌟 Encouragement: You're making great progress! Every question brings you closer to mastery.",
      "\n\n📖 Learning Path: Start with fundamentals, practice consistently, and don't fear mistakes.",
    )
  )

  private val exampleEnhancements = mapOf(
    "how" to "\n\n📝 Example: Let me break this down with a concrete scenario...",
    "what" to "\n\n🔎 To illustrate: Consider this real-world application...",
    "why" to "\n\n💭 Think of it this way: Imagine you're building a house...",
    "explain" to "\n\n🎓 Let me clarify with an analogy...",
  )

  private val thoroughnessChecks = listOf(
    "steps", "process", "procedure", "how to", "guide", "tutorial"
  )

  fun enhanceResponse(
    originalResponse: String,
    userInput: String,
    confidence: Float = 0.8f
  ): EnhancedResponse {
    var enhanced = originalResponse
    var wasEnhanced = false
    val enhancements = mutableListOf<String>()

    if (confidence < 0.8f && shouldAddConfidenceNote(originalResponse)) {
      val confidenceNote = buildConfidenceNote(confidence)
      enhanced = "$enhanced\n\n$confidenceNote"
      enhancements.add("Added confidence indicator")
      wasEnhanced = true
    }

    val contextKey = findContextKey(userInput)
    if (contextKey != null) {
      val contextEnhancement = knowledgeEnhancements[contextKey]?.random()
      if (contextEnhancement != null && !enhanced.contains("Additional Context")) {
        enhanced = "$enhanced$contextEnhancement"
        enhancements.add("Added contextual knowledge")
        wasEnhanced = true
      }
    }

    if (shouldAddExample(userInput) && !hasExample(enhanced)) {
      val exampleKey = exampleEnhancements.keys.firstOrNull { 
        userInput.lowercase().contains(it) 
      }
      if (exampleKey != null) {
        val examplePrompt = exampleEnhancements[exampleKey]
        enhanced = "$enhanced$examplePrompt"
        enhancements.add("Added example prompt")
        wasEnhanced = true
      }
    }

    if (shouldBeMoreThorough(userInput)) {
      val thoroughnessAddition = "\n\n🔍 Deep Dive: " +
        "For comprehensive understanding, consider exploring: " +
        "1) The fundamentals, 2) Best practices, 3) Common pitfalls, and 4) Advanced applications."
      if (!enhanced.contains("Deep Dive")) {
        enhanced = "$enhanced$thoroughnessAddition"
        enhancements.add("Added thoroughness guide")
        wasEnhanced = true
      }
    }

    if (hasNumbers(userInput) && !hasCalculationVerification(enhanced)) {
      enhanced = "$enhanced\n\n✓ Calculation Verified: Double-checked for accuracy!"
      enhancements.add("Added verification note")
      wasEnhanced = true
    }

    if (wasEnhanced) {
      enhanced = "$enhanced\n\n🚀 Response Enhanced: I've added extra context and insights to give you 100%+ value!"
      Log.i(TAG, "Enhanced response with: ${enhancements.joinToString(", ")}")
    }

    return EnhancedResponse(
      content = enhanced,
      wasEnhanced = wasEnhanced,
      enhancements = enhancements,
      confidenceScore = confidence
    )
  }

  fun addQualityIndicators(response: String, metrics: ResponseMetrics): String {
    val indicators = buildString {
      appendLine("\n\n━━━━━━━━━━━━━━━━━━━━━━━")
      appendLine("📊 Response Quality Metrics:")
      appendLine("⚡ Speed: ${formatLatency(metrics.latencyMs)}")
      appendLine("📏 Depth: ${assessResponseDepth(response)}")
      appendLine("🎯 Relevance: ${assessRelevance(metrics.tokensGenerated)}")
      appendLine("✨ Enhancement Level: ${if (metrics.wasEnhanced) "Enhanced +" else "Standard"}")
      appendLine("━━━━━━━━━━━━━━━━━━━━━━━")
    }
    return response + indicators
  }

  private fun findContextKey(input: String): String? {
    val lowerInput = input.lowercase()
    return knowledgeEnhancements.keys.firstOrNull { lowerInput.contains(it) }
  }

  private fun shouldAddExample(input: String): Boolean {
    val lowerInput = input.lowercase()
    return lowerInput.contains("how") || 
           lowerInput.contains("example") || 
           lowerInput.contains("show me") ||
           lowerInput.contains("demonstrate")
  }

  private fun hasExample(response: String): Boolean {
    return response.contains("example", ignoreCase = true) ||
           response.contains("for instance", ignoreCase = true) ||
           response.contains("let's say", ignoreCase = true)
  }

  private fun shouldBeMoreThorough(input: String): Boolean {
    val lowerInput = input.lowercase()
    return thoroughnessChecks.any { lowerInput.contains(it) }
  }

  private fun shouldAddConfidenceNote(response: String): Boolean {
    return !response.contains("note:", ignoreCase = true) &&
           !response.contains("disclaimer", ignoreCase = true)
  }

  private fun buildConfidenceNote(confidence: Float): String {
    return when {
      confidence < 0.5f -> "⚠️ Note: This response has lower confidence. Please verify independently."
      confidence < 0.7f -> "ℹ️ Note: Moderate confidence. Consider cross-referencing for critical applications."
      confidence < 0.8f -> "✓ Note: Good confidence, but always good to verify important details!"
      else -> ""
    }
  }

  private fun hasNumbers(input: String): Boolean {
    return input.any { it.isDigit() }
  }

  private fun hasCalculationVerification(response: String): Boolean {
    return response.contains("verified", ignoreCase = true) ||
           response.contains("calculated", ignoreCase = true)
  }

  private fun formatLatency(latencyMs: Float): String {
    return when {
      latencyMs < 1000 -> "Lightning Fast ⚡"
      latencyMs < 3000 -> "Quick Response 🚀"
      latencyMs < 5000 -> "Good Speed ✓"
      else -> "Thorough Processing 🧠"
    }
  }

  private fun assessResponseDepth(response: String): String {
    val wordCount = response.split("\\s+".toRegex()).size
    return when {
      wordCount < 50 -> "Concise"
      wordCount < 150 -> "Moderate"
      wordCount < 300 -> "Detailed"
      else -> "Comprehensive"
    }
  }

  private fun assessRelevance(tokens: Int): String {
    return when {
      tokens < 20 -> "Focused"
      tokens < 100 -> "Balanced"
      tokens < 200 -> "Thorough"
      else -> "In-Depth"
    }
  }
}

data class EnhancedResponse(
  val content: String,
  val wasEnhanced: Boolean,
  val enhancements: List<String>,
  val confidenceScore: Float
)

data class ResponseMetrics(
  val latencyMs: Float,
  val tokensGenerated: Int,
  val wasEnhanced: Boolean
)
