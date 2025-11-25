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
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "CacheManager"

class CacheManager(private val context: Context) {
  private val memoryCache = ConcurrentHashMap<String, CacheEntry<*>>()
  private val maxMemoryCacheSize = 50

  data class CacheEntry<T>(
    val value: T,
    val timestamp: Long = System.currentTimeMillis(),
    val expiryMs: Long = Long.MAX_VALUE
  ) {
    fun isExpired(): Boolean {
      return System.currentTimeMillis() - timestamp > expiryMs
    }
  }

  fun <T> put(key: String, value: T, expiryMs: Long = Long.MAX_VALUE) {
    if (memoryCache.size >= maxMemoryCacheSize) {
      removeOldestEntry()
    }
    memoryCache[key] = CacheEntry(value, expiryMs = expiryMs)
  }

  @Suppress("UNCHECKED_CAST")
  fun <T> get(key: String): T? {
    val entry = memoryCache[key] as? CacheEntry<T> ?: return null
    
    if (entry.isExpired()) {
      memoryCache.remove(key)
      return null
    }
    
    return entry.value
  }

  fun remove(key: String) {
    memoryCache.remove(key)
  }

  fun clear() {
    memoryCache.clear()
  }

  private fun removeOldestEntry() {
    val oldestKey = memoryCache.entries.minByOrNull { it.value.timestamp }?.key
    oldestKey?.let { memoryCache.remove(it) }
  }

  suspend fun getCacheSize(): Long = withContext(Dispatchers.IO) {
    try {
      val cacheDir = context.cacheDir
      return@withContext calculateDirectorySize(cacheDir)
    } catch (e: Exception) {
      Log.e(TAG, "Error calculating cache size", e)
      return@withContext 0L
    }
  }

  suspend fun clearDiskCache() = withContext(Dispatchers.IO) {
    try {
      context.cacheDir.deleteRecursively()
      Log.d(TAG, "Disk cache cleared successfully")
    } catch (e: Exception) {
      Log.e(TAG, "Error clearing disk cache", e)
    }
  }

  suspend fun clearExpiredCache() = withContext(Dispatchers.IO) {
    val iterator = memoryCache.entries.iterator()
    while (iterator.hasNext()) {
      val entry = iterator.next()
      if ((entry.value as? CacheEntry<*>)?.isExpired() == true) {
        iterator.remove()
      }
    }
  }

  private fun calculateDirectorySize(directory: File): Long {
    var size = 0L
    try {
      if (directory.isDirectory) {
        directory.listFiles()?.forEach { file ->
          size += if (file.isDirectory) {
            calculateDirectorySize(file)
          } else {
            file.length()
          }
        }
      } else {
        size = directory.length()
      }
    } catch (e: Exception) {
      Log.e(TAG, "Error calculating directory size", e)
    }
    return size
  }

  fun getCacheStatistics(): CacheStatistics {
    val entries = memoryCache.values
    return CacheStatistics(
      totalEntries = entries.size,
      expiredEntries = entries.count { (it as? CacheEntry<*>)?.isExpired() == true },
      oldestEntryAge = entries.minOfOrNull { System.currentTimeMillis() - (it as CacheEntry<*>).timestamp } ?: 0L,
      newestEntryAge = entries.maxOfOrNull { System.currentTimeMillis() - (it as CacheEntry<*>).timestamp } ?: 0L
    )
  }
}

data class CacheStatistics(
  val totalEntries: Int,
  val expiredEntries: Int,
  val oldestEntryAge: Long,
  val newestEntryAge: Long
)
