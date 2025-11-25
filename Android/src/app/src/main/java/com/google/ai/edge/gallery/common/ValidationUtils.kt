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

import android.net.Uri
import java.io.File

object ValidationUtils {
  
  fun isValidModelFile(filePath: String): ValidationResult {
    val file = File(filePath)
    
    if (!file.exists()) {
      return ValidationResult(false, "File does not exist")
    }
    
    if (!file.canRead()) {
      return ValidationResult(false, "File is not readable")
    }
    
    val extension = file.extension.lowercase()
    val validExtensions = listOf("tflite", "task", "litermlm", "bin", "gguf")
    
    if (extension !in validExtensions) {
      return ValidationResult(false, "Invalid file extension. Expected: ${validExtensions.joinToString(", ")}")
    }
    
    if (file.length() == 0L) {
      return ValidationResult(false, "File is empty")
    }
    
    return ValidationResult(true, "Valid model file")
  }

  fun isValidImageUri(uri: Uri?, context: android.content.Context): ValidationResult {
    if (uri == null) {
      return ValidationResult(false, "URI is null")
    }
    
    try {
      val mimeType = context.contentResolver.getType(uri)
      val validMimeTypes = listOf("image/jpeg", "image/png", "image/jpg", "image/webp")
      
      if (mimeType !in validMimeTypes) {
        return ValidationResult(false, "Invalid image format. Expected: JPEG, PNG, or WebP")
      }
      
      return ValidationResult(true, "Valid image URI")
    } catch (e: Exception) {
      return ValidationResult(false, "Error validating image URI: ${e.message}")
    }
  }

  fun isValidAudioFile(filePath: String): ValidationResult {
    val file = File(filePath)
    
    if (!file.exists()) {
      return ValidationResult(false, "File does not exist")
    }
    
    val extension = file.extension.lowercase()
    val validExtensions = listOf("wav", "mp3", "m4a", "flac", "ogg")
    
    if (extension !in validExtensions) {
      return ValidationResult(false, "Invalid audio format. Expected: ${validExtensions.joinToString(", ")}")
    }
    
    if (file.length() == 0L) {
      return ValidationResult(false, "File is empty")
    }
    
    return ValidationResult(true, "Valid audio file")
  }

  fun isValidUrl(url: String): ValidationResult {
    if (url.isBlank()) {
      return ValidationResult(false, "URL is empty")
    }
    
    val urlPattern = Regex("^https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+$")
    
    if (!urlPattern.matches(url)) {
      return ValidationResult(false, "Invalid URL format")
    }
    
    return ValidationResult(true, "Valid URL")
  }

  fun validateModelConfig(
    temperature: Float? = null,
    topK: Int? = null,
    topP: Float? = null,
    maxTokens: Int? = null
  ): ValidationResult {
    temperature?.let {
      if (it < 0f || it > 2f) {
        return ValidationResult(false, "Temperature must be between 0 and 2")
      }
    }
    
    topK?.let {
      if (it < 1 || it > 100) {
        return ValidationResult(false, "Top-K must be between 1 and 100")
      }
    }
    
    topP?.let {
      if (it < 0f || it > 1f) {
        return ValidationResult(false, "Top-P must be between 0 and 1")
      }
    }
    
    maxTokens?.let {
      if (it < 1 || it > 100000) {
        return ValidationResult(false, "Max tokens must be between 1 and 100000")
      }
    }
    
    return ValidationResult(true, "Valid configuration")
  }

  fun isValidStoragePath(path: String): ValidationResult {
    if (path.isBlank()) {
      return ValidationResult(false, "Path is empty")
    }
    
    val file = File(path)
    val parentDir = file.parentFile
    
    if (parentDir != null && !parentDir.exists()) {
      return ValidationResult(false, "Parent directory does not exist")
    }
    
    if (parentDir != null && !parentDir.canWrite()) {
      return ValidationResult(false, "Parent directory is not writable")
    }
    
    return ValidationResult(true, "Valid storage path")
  }

  fun sanitizeModelId(modelId: String): String {
    return modelId
      .replace(Regex("[^a-zA-Z0-9_-]"), "_")
      .replace(Regex("_{2,}"), "_")
      .trim('_')
      .take(100)
  }

  fun isValidModelId(modelId: String): ValidationResult {
    if (modelId.isBlank()) {
      return ValidationResult(false, "Model ID is empty")
    }
    
    if (modelId.length > 100) {
      return ValidationResult(false, "Model ID is too long (max 100 characters)")
    }
    
    if (!Regex("^[a-zA-Z0-9_-]+$").matches(modelId)) {
      return ValidationResult(false, "Model ID contains invalid characters")
    }
    
    return ValidationResult(true, "Valid model ID")
  }
}

data class ValidationResult(
  val isValid: Boolean,
  val message: String
)
