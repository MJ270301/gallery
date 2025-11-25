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

object TextProcessingUtils {
  
  fun sanitizeInput(text: String, maxLength: Int = 10000): String {
    return text
      .trim()
      .take(maxLength)
      .replace(Regex("[\u0000-\u001F]"), "")
  }

  fun truncateWithEllipsis(text: String, maxLength: Int): String {
    return if (text.length <= maxLength) {
      text
    } else {
      text.take(maxLength - 3) + "..."
    }
  }

  fun countWords(text: String): Int {
    return text.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
  }

  fun estimateTokens(text: String): Int {
    val words = countWords(text)
    return (words * 1.3).toInt()
  }

  fun extractCodeBlocks(text: String): List<CodeBlock> {
    val codeBlockRegex = Regex("```(\\w*)\\n([\\s\\S]*?)```")
    return codeBlockRegex.findAll(text).map { matchResult ->
      CodeBlock(
        language = matchResult.groupValues[1].ifEmpty { "text" },
        code = matchResult.groupValues[2].trim()
      )
    }.toList()
  }

  fun removeMarkdownFormatting(text: String): String {
    return text
      .replace(Regex("```[\\s\\S]*?```"), "")
      .replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
      .replace(Regex("\\*(.+?)\\*"), "$1")
      .replace(Regex("__(.+?)__"), "$1")
      .replace(Regex("_(.+?)_"), "$1")
      .replace(Regex("`(.+?)`"), "$1")
      .replace(Regex("^#+\\s+"), "")
      .replace(Regex("\\[(.+?)\\]\\(.+?\\)"), "$1")
      .trim()
  }

  fun highlightKeywords(text: String, keywords: List<String>): String {
    var result = text
    keywords.forEach { keyword ->
      val regex = Regex("\\b($keyword)\\b", RegexOption.IGNORE_CASE)
      result = result.replace(regex, "**$1**")
    }
    return result
  }

  fun splitIntoChunks(text: String, maxChunkSize: Int): List<String> {
    if (text.length <= maxChunkSize) return listOf(text)

    val chunks = mutableListOf<String>()
    val sentences = text.split(Regex("(?<=[.!?])\\s+"))
    var currentChunk = StringBuilder()

    for (sentence in sentences) {
      if (currentChunk.length + sentence.length <= maxChunkSize) {
        if (currentChunk.isNotEmpty()) {
          currentChunk.append(" ")
        }
        currentChunk.append(sentence)
      } else {
        if (currentChunk.isNotEmpty()) {
          chunks.add(currentChunk.toString())
        }
        if (sentence.length > maxChunkSize) {
          var start = 0
          while (start < sentence.length) {
            val end = minOf(start + maxChunkSize, sentence.length)
            chunks.add(sentence.substring(start, end))
            start = end
          }
          currentChunk.clear()
        } else {
          currentChunk = StringBuilder(sentence)
        }
      }
    }

    if (currentChunk.isNotEmpty()) {
      chunks.add(currentChunk.toString())
    }

    return chunks
  }

  fun calculateReadingTime(text: String, wordsPerMinute: Int = 200): Int {
    val wordCount = countWords(text)
    return (wordCount / wordsPerMinute).coerceAtLeast(1)
  }

  fun normalizeWhitespace(text: String): String {
    return text
      .replace(Regex("\\s+"), " ")
      .trim()
  }

  fun extractUrls(text: String): List<String> {
    val urlRegex = Regex("https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+")
    return urlRegex.findAll(text).map { it.value }.toList()
  }

  fun isValidPrompt(text: String, minLength: Int = 1, maxLength: Int = 10000): Boolean {
    val trimmed = text.trim()
    return trimmed.length in minLength..maxLength
  }

  fun containsOffensiveContent(text: String, offensiveWords: List<String>): Boolean {
    val lowerText = text.lowercase()
    return offensiveWords.any { lowerText.contains(it.lowercase()) }
  }
}

data class CodeBlock(
  val language: String,
  val code: String
)
