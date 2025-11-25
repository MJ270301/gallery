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

import android.app.ActivityManager
import android.content.Context
import android.util.Log
import java.io.File

/**
 * Memory monitoring utilities for tracking app memory usage.
 */
object MemoryMonitor {
  
  private const val TAG = "MemoryMonitor"
  
  data class MemoryInfo(
    val totalMemory: Long,        // Total available memory in bytes
    val availableMemory: Long,    // Available memory in bytes
    val usedMemory: Long,         // Used memory in bytes
    val memoryPercentage: Float,  // Percentage of memory used
    val threshold: Boolean,      // Whether memory usage is above threshold
    val timestamp: Long           // When this measurement was taken
  )
  
  /**
   * Gets current memory information.
   */
  fun getCurrentMemoryInfo(context: Context): MemoryInfo {
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memoryInfo = ActivityManager.MemoryInfo()
    activityManager.getMemoryInfo(memoryInfo)
    
    val totalMemory = memoryInfo.totalMem
    val availableMemory = memoryInfo.availMem
    val usedMemory = totalMemory - availableMemory
    val memoryPercentage = (usedMemory.toFloat() / totalMemory.toFloat()) * 100
    val threshold = memoryInfo.lowMemory
    
    return MemoryInfo(
      totalMemory = totalMemory,
      availableMemory = availableMemory,
      usedMemory = usedMemory,
      memoryPercentage = memoryPercentage,
      threshold = threshold,
      timestamp = System.currentTimeMillis()
    )
  }
  
  /**
   * Logs current memory status.
   */
  fun logMemoryStatus(context: Context, tag: String = "MemoryCheck") {
    val memoryInfo = getCurrentMemoryInfo(context)
    
    Log.i(TAG, """
      $tag - Memory Status:
        Total: ${formatBytes(memoryInfo.totalMemory)}
        Available: ${formatBytes(memoryInfo.availableMemory)}
        Used: ${formatBytes(memoryInfo.usedMemory)}
        Usage: ${"%.1f".format(memoryInfo.memoryPercentage)}%
        Low Memory: ${memoryInfo.threshold}
    """.trimIndent())
    
    if (memoryInfo.threshold) {
      Log.w(TAG, "System is running low on memory!")
    }
  }
  
  /**
   * Gets app-specific memory usage.
   */
  fun getAppMemoryUsage(context: Context): Long {
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val appMemoryInfo = ActivityManager.MemoryInfo()
    activityManager.getMemoryInfo(appMemoryInfo)
    
    // Get the current process's memory info
    val pid = android.os.Process.myPid()
    val memoryInfoArray = activityManager.getProcessMemoryInfo(intArrayOf(pid))
    
    return if (memoryInfoArray.isNotEmpty()) {
      memoryInfoArray[0].totalPrivateDirty.toLong() * 1024 // Convert KB to bytes
    } else {
      0L
    }
  }
  
  /**
   * Checks if memory usage is critical (>85%).
   */
  fun isMemoryCritical(context: Context): Boolean {
    val memoryInfo = getCurrentMemoryInfo(context)
    return memoryInfo.memoryPercentage > 85f
  }
  
  /**
   * Gets cache directory size.
   */
  fun getCacheSize(context: Context): Long {
    return getDirectorySize(context.cacheDir)
  }
  
  /**
   * Clears app cache.
   */
  fun clearCache(context: Context): Boolean {
    return try {
      context.cacheDir.deleteRecursively()
      Log.i(TAG, "App cache cleared successfully")
      true
    } catch (e: Exception) {
      Log.e(TAG, "Failed to clear app cache", e)
      false
    }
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
  
  /**
   * Calculates directory size recursively.
   */
  private fun getDirectorySize(directory: File): Long {
    var size = 0L
    if (directory.exists()) {
      directory.walkTopDown().forEach { file ->
        size += if (file.isFile) file.length() else 0
      }
    }
    return size
  }
}