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

package com.google.ai.edge.gallery.utils

import android.content.Context
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Comprehensive error handling and logging utility.
 */
object ErrorHandler {
  
  private const val TAG = "AIEdgeGallery"
  
  /**
   * Log levels for different types of messages.
   */
  enum class LogLevel {
    VERBOSE, DEBUG, INFO, WARN, ERROR
  }
  
  /**
   * Error categories for better organization and analytics.
   */
  enum class ErrorCategory {
    MODEL_LOADING,
    INFERENCE,
    NETWORK,
    STORAGE,
    UI,
    PERMISSION,
    AUTHENTICATION,
    UNKNOWN
  }
  
  /**
   * Logs a message with specified level.
   */
  fun log(
    level: LogLevel,
    message: String,
    category: ErrorCategory = ErrorCategory.UNKNOWN,
    throwable: Throwable? = null
  ) {
    val tag = "$TAG:${category.name.lowercase()}"
    
    when (level) {
      LogLevel.VERBOSE -> Log.v(tag, message, throwable)
      LogLevel.DEBUG -> Log.d(tag, message, throwable)
      LogLevel.INFO -> Log.i(tag, message, throwable)
      LogLevel.WARN -> Log.w(tag, message, throwable)
      LogLevel.ERROR -> {
        Log.e(tag, message, throwable)
        // Report to Crashlytics for error levels
        throwable?.let { reportToCrashlytics(it, category, message) }
      }
    }
  }
  
  /**
   * Reports an error to Firebase Crashlytics with additional context.
   */
  private fun reportToCrashlytics(
    throwable: Throwable,
    category: ErrorCategory,
    message: String
  ) {
    try {
      FirebaseCrashlytics.getInstance().apply {
        setCustomKey("error_category", category.name)
        setCustomKey("error_message", message)
        recordException(throwable)
      }
    } catch (e: Exception) {
      // Fallback if Crashlytics is not available
      Log.e(TAG, "Failed to report to Crashlytics", e)
    }
  }
  /**
   * Logs user actions for analytics.
   */
  fun logUserAction(
    action: String,
    context: Context? = null,
    parameters: Map<String, String> = emptyMap()
  ) {
    log(LogLevel.INFO, "User action: $action", ErrorCategory.UI)
    
    try {
      context?.let {
        FirebaseAnalytics.getInstance(it).apply {
          val bundle = android.os.Bundle().apply {
            putString("action", action)
            parameters.forEach { (key, value) ->
              putString(key, value)
            }
          }
          logEvent("user_action", bundle)
        }
      }
    } catch (e: Exception) {
      Log.w(TAG, "Failed to log user action to analytics", e)
    }
  }
  
  /**
   * Creates a coroutine exception handler with logging.
   */
  fun createCoroutineExceptionHandler(
    category: ErrorCategory = ErrorCategory.UNKNOWN
  ): CoroutineExceptionHandler = CoroutineExceptionHandler { _, throwable ->
    log(
      level = LogLevel.ERROR,
      message = "Unhandled coroutine exception",
      category = category,
      throwable = throwable
    )
  }
  
  /**
   * Wraps a Flow with error handling and logging.
   */
  fun <T> safeFlow(
    category: ErrorCategory = ErrorCategory.UNKNOWN,
    block: suspend () -> Flow<T>
  ): Flow<Result<T>> = flow {
    try {
      block().collect { value ->
        emit(Result.success(value))
      }
    } catch (e: Exception) {
      log(
        level = LogLevel.ERROR,
        message = "Flow error",
        category = category,
        throwable = e
      )
      emit(Result.failure(e))
    }
  }
  
  /**
   * Executes a block with comprehensive error handling.
   */
  inline fun <T> safeExecute(
    category: ErrorCategory = ErrorCategory.UNKNOWN,
    operation: String = "Unknown operation",
    block: () -> T
  ): Result<T> {
    return try {
      val result = block()
      log(LogLevel.DEBUG, "Operation completed successfully: $operation", category)
      Result.success(result)
    } catch (e: Exception) {
      log(
        level = LogLevel.ERROR,
        message = "Operation failed: $operation",
        category = category,
        throwable = e
      )
      Result.failure(e)
    }
  }
  
  /**
   * Gets stack trace as string for logging.
   */
  fun getStackTrace(throwable: Throwable): String {
    val sw = StringWriter()
    val pw = PrintWriter(sw)
    throwable.printStackTrace(pw)
    return sw.toString()
  }
  
  /**
   * Logs model-related errors with specific context.
   */
  fun logModelError(
    modelName: String,
    operation: String,
    error: Throwable,
    context: Map<String, Any> = emptyMap()
  ) {
    val message = buildString {
      appendLine("Model error:")
      appendLine("  Model: $modelName")
      appendLine("  Operation: $operation")
      if (context.isNotEmpty()) {
        appendLine("  Context:")
        context.forEach { (key, value) ->
          appendLine("    $key: $value")
        }
      }
    }
    
    log(
      level = LogLevel.ERROR,
      message = message,
      category = ErrorCategory.MODEL_LOADING,
      throwable = error
    )
  }
  
  /**
   * Logs performance metrics.
   */
  fun logPerformance(
    operation: String,
    durationMs: Long,
    category: ErrorCategory = ErrorCategory.UNKNOWN
  ) {
    val level = when {
      durationMs < 100 -> LogLevel.DEBUG
      durationMs < 1000 -> LogLevel.INFO
      durationMs < 5000 -> LogLevel.WARN
      else -> LogLevel.ERROR
    }
    
    log(
      level = level,
      message = "Performance: $operation took ${durationMs}ms",
      category = category
    )
  }
  
  /**
   * Logs network-related errors.
   */
  fun logNetworkError(
    url: String,
    method: String,
    error: Throwable,
    responseCode: Int? = null
  ) {
    val message = buildString {
      appendLine("Network error:")
      appendLine("  URL: $url")
      appendLine("  Method: $method")
      responseCode?.let { appendLine("  Response Code: $it") }
    }
    
    log(
      level = LogLevel.ERROR,
      message = message,
      category = ErrorCategory.NETWORK,
      throwable = error
    )
  }
  
  /**
   * Logs storage-related errors.
   */
  fun logStorageError(
    operation: String,
    path: String,
    error: Throwable
  ) {
    val message = "Storage error: $operation at path: $path"
    
    log(
      level = LogLevel.ERROR,
      message = message,
      category = ErrorCategory.STORAGE,
      throwable = error
    )
  }
}

/**
 * Extension functions for convenient logging.
 */
fun Throwable.logError(category: ErrorHandler.ErrorCategory = ErrorHandler.ErrorCategory.UNKNOWN, message: String? = null) {
  ErrorHandler.log(
    level = ErrorHandler.LogLevel.ERROR,
    message = message ?: this.message ?: "Unknown error",
    category = category,
    throwable = this
  )
}

fun String.logInfo(category: ErrorHandler.ErrorCategory = ErrorHandler.ErrorCategory.UNKNOWN) {
  ErrorHandler.log(
    level = ErrorHandler.LogLevel.INFO,
    message = this,
    category = category
  )
}

fun String.logDebug(category: ErrorHandler.ErrorCategory = ErrorHandler.ErrorCategory.UNKNOWN) {
  ErrorHandler.log(
    level = ErrorHandler.LogLevel.DEBUG,
    message = this,
    category = category
  )
}