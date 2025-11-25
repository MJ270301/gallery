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

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "DebugUtils"

object DebugUtils {
  private var debugMode = false
  private val logHistory = mutableListOf<LogEntry>()
  private const val MAX_LOG_HISTORY = 500

  data class LogEntry(
    val timestamp: Long,
    val level: LogLevel,
    val tag: String,
    val message: String,
    val throwable: Throwable? = null
  )

  enum class LogLevel {
    VERBOSE, DEBUG, INFO, WARN, ERROR
  }

  fun setDebugMode(enabled: Boolean) {
    debugMode = enabled
    if (enabled) {
      Log.d(TAG, "Debug mode enabled")
    }
  }

  fun isDebugMode(): Boolean = debugMode

  fun logVerbose(tag: String, message: String) {
    if (debugMode) {
      Log.v(tag, message)
      addToHistory(LogLevel.VERBOSE, tag, message)
    }
  }

  fun logDebug(tag: String, message: String) {
    if (debugMode) {
      Log.d(tag, message)
      addToHistory(LogLevel.DEBUG, tag, message)
    }
  }

  fun logInfo(tag: String, message: String) {
    Log.i(tag, message)
    addToHistory(LogLevel.INFO, tag, message)
  }

  fun logWarn(tag: String, message: String, throwable: Throwable? = null) {
    Log.w(tag, message, throwable)
    addToHistory(LogLevel.WARN, tag, message, throwable)
  }

  fun logError(tag: String, message: String, throwable: Throwable? = null) {
    Log.e(tag, message, throwable)
    addToHistory(LogLevel.ERROR, tag, message, throwable)
  }

  private fun addToHistory(level: LogLevel, tag: String, message: String, throwable: Throwable? = null) {
    synchronized(logHistory) {
      logHistory.add(LogEntry(System.currentTimeMillis(), level, tag, message, throwable))
      if (logHistory.size > MAX_LOG_HISTORY) {
        logHistory.removeAt(0)
      }
    }
  }

  fun getLogHistory(
    level: LogLevel? = null,
    tag: String? = null,
    limit: Int = 100
  ): List<LogEntry> {
    return synchronized(logHistory) {
      logHistory
        .filter { entry ->
          (level == null || entry.level == level) &&
          (tag == null || entry.tag == tag)
        }
        .takeLast(limit)
    }
  }

  fun exportLogs(context: Context): File? {
    return try {
      val logsDir = File(context.getExternalFilesDir(null), "logs")
      if (!logsDir.exists()) {
        logsDir.mkdirs()
      }

      val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
      val logFile = File(logsDir, "log_$timestamp.txt")

      logFile.printWriter().use { writer ->
        writer.println("=== Google AI Edge Gallery Debug Log ===")
        writer.println("Generated: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}")
        writer.println("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
        writer.println("Android Version: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        writer.println("========================================\n")

        synchronized(logHistory) {
          logHistory.forEach { entry ->
            val time = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(Date(entry.timestamp))
            writer.println("[$time] [${entry.level}] ${entry.tag}: ${entry.message}")
            entry.throwable?.let {
              writer.println("  Exception: ${getStackTraceString(it)}")
            }
          }
        }
      }

      logInfo(TAG, "Logs exported to: ${logFile.absolutePath}")
      logFile
    } catch (e: Exception) {
      logError(TAG, "Failed to export logs", e)
      null
    }
  }

  fun clearLogHistory() {
    synchronized(logHistory) {
      logHistory.clear()
    }
    logInfo(TAG, "Log history cleared")
  }

  fun getStackTraceString(throwable: Throwable): String {
    val stringWriter = StringWriter()
    val printWriter = PrintWriter(stringWriter)
    throwable.printStackTrace(printWriter)
    return stringWriter.toString()
  }

  fun getDeviceInfo(): DeviceInfo {
    return DeviceInfo(
      manufacturer = Build.MANUFACTURER,
      model = Build.MODEL,
      androidVersion = Build.VERSION.RELEASE,
      sdkInt = Build.VERSION.SDK_INT,
      brand = Build.BRAND,
      device = Build.DEVICE,
      hardware = Build.HARDWARE,
      board = Build.BOARD
    )
  }

  fun getMemoryInfo(context: Context): MemoryInfo {
    val runtime = Runtime.getRuntime()
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
    val memoryInfo = android.app.ActivityManager.MemoryInfo()
    activityManager.getMemoryInfo(memoryInfo)

    return MemoryInfo(
      totalMemoryMB = memoryInfo.totalMem / (1024 * 1024),
      availableMemoryMB = memoryInfo.availMem / (1024 * 1024),
      usedMemoryMB = (memoryInfo.totalMem - memoryInfo.availMem) / (1024 * 1024),
      isLowMemory = memoryInfo.lowMemory,
      heapSizeMB = runtime.totalMemory() / (1024 * 1024),
      heapMaxSizeMB = runtime.maxMemory() / (1024 * 1024),
      heapFreeMB = runtime.freeMemory() / (1024 * 1024)
    )
  }

  fun logMemoryInfo(context: Context) {
    val memInfo = getMemoryInfo(context)
    logDebug(TAG, "Memory Info: $memInfo")
  }

  fun formatBytes(bytes: Long): String {
    return when {
      bytes < 1024 -> "$bytes B"
      bytes < 1024 * 1024 -> String.format("%.2f KB", bytes / 1024.0)
      bytes < 1024 * 1024 * 1024 -> String.format("%.2f MB", bytes / (1024.0 * 1024))
      else -> String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024))
    }
  }

  fun <T> measureTime(tag: String, operation: String, block: () -> T): T {
    val startTime = System.currentTimeMillis()
    val result = block()
    val duration = System.currentTimeMillis() - startTime
    logDebug(tag, "$operation completed in ${duration}ms")
    return result
  }

  fun createDebugReport(context: Context): DebugReport {
    return DebugReport(
      timestamp = System.currentTimeMillis(),
      deviceInfo = getDeviceInfo(),
      memoryInfo = getMemoryInfo(context),
      recentLogs = getLogHistory(limit = 50)
    )
  }
}

data class DeviceInfo(
  val manufacturer: String,
  val model: String,
  val androidVersion: String,
  val sdkInt: Int,
  val brand: String,
  val device: String,
  val hardware: String,
  val board: String
)

data class MemoryInfo(
  val totalMemoryMB: Long,
  val availableMemoryMB: Long,
  val usedMemoryMB: Long,
  val isLowMemory: Boolean,
  val heapSizeMB: Long,
  val heapMaxSizeMB: Long,
  val heapFreeMB: Long
)

data class DebugReport(
  val timestamp: Long,
  val deviceInfo: DeviceInfo,
  val memoryInfo: MemoryInfo,
  val recentLogs: List<DebugUtils.LogEntry>
)
