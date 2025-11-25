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

fun String.toTitleCase(): String {
  return split(" ").joinToString(" ") { word ->
    word.replaceFirstChar { it.uppercase() }
  }
}

fun String.toCamelCase(): String {
  val words = split(Regex("[\\s_-]+"))
  return words.mapIndexed { index, word ->
    if (index == 0) {
      word.lowercase()
    } else {
      word.replaceFirstChar { it.uppercase() }
    }
  }.joinToString("")
}

fun String.toSnakeCase(): String {
  return replace(Regex("([a-z])([A-Z])"), "$1_$2")
    .replace(Regex("[\\s-]+"), "_")
    .lowercase()
}

fun String.toKebabCase(): String {
  return replace(Regex("([a-z])([A-Z])"), "$1-$2")
    .replace(Regex("[\\s_]+"), "-")
    .lowercase()
}

fun String.isValidEmail(): Boolean {
  val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
  return emailRegex.matches(this)
}

fun String.maskEmail(): String {
  if (!contains("@")) return this
  
  val parts = split("@")
  val localPart = parts[0]
  val domain = parts[1]
  
  val maskedLocal = if (localPart.length <= 2) {
    "*".repeat(localPart.length)
  } else {
    localPart.take(2) + "*".repeat(localPart.length - 2)
  }
  
  return "$maskedLocal@$domain"
}

fun String.truncate(maxLength: Int, ellipsis: String = "..."): String {
  return if (length <= maxLength) {
    this
  } else {
    take(maxLength - ellipsis.length) + ellipsis
  }
}

fun String.capitalizeWords(): String {
  return split(" ").joinToString(" ") { word ->
    word.replaceFirstChar { it.uppercase() }
  }
}

fun String.countOccurrences(substring: String, ignoreCase: Boolean = false): Int {
  var count = 0
  var startIndex = 0
  
  while (startIndex < length) {
    val index = indexOf(substring, startIndex, ignoreCase)
    if (index >= 0) {
      count++
      startIndex = index + substring.length
    } else {
      break
    }
  }
  
  return count
}

fun String.removeExtraWhitespace(): String {
  return trim().replace(Regex("\\s+"), " ")
}

fun String.toBase64(): String {
  return android.util.Base64.encodeToString(
    toByteArray(),
    android.util.Base64.NO_WRAP
  )
}

fun String.fromBase64(): String {
  return try {
    String(
      android.util.Base64.decode(this, android.util.Base64.NO_WRAP)
    )
  } catch (e: Exception) {
    ""
  }
}

fun String.containsAny(vararg strings: String, ignoreCase: Boolean = false): Boolean {
  return strings.any { contains(it, ignoreCase) }
}

fun String.containsAll(vararg strings: String, ignoreCase: Boolean = false): Boolean {
  return strings.all { contains(it, ignoreCase) }
}

fun String.isAlphanumeric(): Boolean {
  return matches(Regex("^[a-zA-Z0-9]+$"))
}

fun String.isNumeric(): Boolean {
  return matches(Regex("^\\d+$"))
}

fun String.extractNumbers(): List<Int> {
  return Regex("\\d+").findAll(this)
    .map { it.value.toInt() }
    .toList()
}

fun String.extractFloats(): List<Float> {
  return Regex("\\d+\\.\\d+").findAll(this)
    .map { it.value.toFloat() }
    .toList()
}

fun String.reverse(): String {
  return reversed()
}

fun String.isPalindrome(): Boolean {
  val cleaned = lowercase().filter { it.isLetterOrDigit() }
  return cleaned == cleaned.reversed()
}

fun String.wrap(width: Int): List<String> {
  if (width <= 0) return listOf(this)
  
  val words = split(" ")
  val lines = mutableListOf<String>()
  var currentLine = StringBuilder()
  
  for (word in words) {
    if (currentLine.isEmpty()) {
      currentLine.append(word)
    } else if (currentLine.length + 1 + word.length <= width) {
      currentLine.append(" ").append(word)
    } else {
      lines.add(currentLine.toString())
      currentLine = StringBuilder(word)
    }
  }
  
  if (currentLine.isNotEmpty()) {
    lines.add(currentLine.toString())
  }
  
  return lines
}

fun String.replaceMultiple(replacements: Map<String, String>): String {
  var result = this
  replacements.forEach { (old, new) ->
    result = result.replace(old, new)
  }
  return result
}

fun String.removePrefix(prefix: String, ignoreCase: Boolean = false): String {
  return if (startsWith(prefix, ignoreCase)) {
    substring(prefix.length)
  } else {
    this
  }
}

fun String.removeSuffix(suffix: String, ignoreCase: Boolean = false): String {
  return if (endsWith(suffix, ignoreCase)) {
    substring(0, length - suffix.length)
  } else {
    this
  }
}

fun String.ellipsize(maxLength: Int, position: EllipsisPosition = EllipsisPosition.END): String {
  if (length <= maxLength) return this
  
  return when (position) {
    EllipsisPosition.START -> "..." + takeLast(maxLength - 3)
    EllipsisPosition.MIDDLE -> {
      val halfLength = (maxLength - 3) / 2
      take(halfLength) + "..." + takeLast(halfLength)
    }
    EllipsisPosition.END -> take(maxLength - 3) + "..."
  }
}

enum class EllipsisPosition {
  START, MIDDLE, END
}
