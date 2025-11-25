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
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

private const val TAG = "FileUtils"

object FileUtils {

  suspend fun copyFile(source: File, destination: File): Boolean = withContext(Dispatchers.IO) {
    try {
      source.inputStream().use { input ->
        destination.outputStream().use { output ->
          input.copyTo(output)
        }
      }
      true
    } catch (e: Exception) {
      Log.e(TAG, "Error copying file", e)
      false
    }
  }

  suspend fun moveFile(source: File, destination: File): Boolean = withContext(Dispatchers.IO) {
    try {
      if (source.renameTo(destination)) {
        true
      } else {
        val copied = copyFile(source, destination)
        if (copied) {
          source.delete()
        }
        copied
      }
    } catch (e: Exception) {
      Log.e(TAG, "Error moving file", e)
      false
    }
  }

  suspend fun calculateChecksum(file: File, algorithm: String = "SHA-256"): String? = 
    withContext(Dispatchers.IO) {
      try {
        val digest = MessageDigest.getInstance(algorithm)
        FileInputStream(file).use { fis ->
          val buffer = ByteArray(8192)
          var read: Int
          while (fis.read(buffer).also { read = it } > 0) {
            digest.update(buffer, 0, read)
          }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
      } catch (e: Exception) {
        Log.e(TAG, "Error calculating checksum", e)
        null
      }
    }

  suspend fun verifyChecksum(file: File, expectedChecksum: String): Boolean = 
    withContext(Dispatchers.IO) {
      val actualChecksum = calculateChecksum(file)
      actualChecksum?.equals(expectedChecksum, ignoreCase = true) ?: false
    }

  suspend fun extractZip(
    zipFile: File,
    destinationDir: File,
    onProgress: ((Int) -> Unit)? = null
  ): Boolean = withContext(Dispatchers.IO) {
    try {
      if (!destinationDir.exists()) {
        destinationDir.mkdirs()
      }

      ZipInputStream(FileInputStream(zipFile)).use { zipInputStream ->
        var entry: ZipEntry? = zipInputStream.nextEntry
        var extractedFiles = 0

        while (entry != null) {
          val file = File(destinationDir, entry.name)
          
          if (entry.isDirectory) {
            file.mkdirs()
          } else {
            file.parentFile?.mkdirs()
            FileOutputStream(file).use { output ->
              zipInputStream.copyTo(output)
            }
          }
          
          extractedFiles++
          onProgress?.invoke(extractedFiles)
          
          zipInputStream.closeEntry()
          entry = zipInputStream.nextEntry
        }
      }
      true
    } catch (e: Exception) {
      Log.e(TAG, "Error extracting zip file", e)
      false
    }
  }

  suspend fun deleteDirectory(directory: File): Boolean = withContext(Dispatchers.IO) {
    try {
      directory.deleteRecursively()
    } catch (e: Exception) {
      Log.e(TAG, "Error deleting directory", e)
      false
    }
  }

  suspend fun getFileSize(file: File): Long = withContext(Dispatchers.IO) {
    try {
      file.length()
    } catch (e: Exception) {
      Log.e(TAG, "Error getting file size", e)
      0L
    }
  }

  suspend fun getDirectorySize(directory: File): Long = withContext(Dispatchers.IO) {
    try {
      var size = 0L
      directory.walkTopDown().forEach { file ->
        if (file.isFile) {
          size += file.length()
        }
      }
      size
    } catch (e: Exception) {
      Log.e(TAG, "Error calculating directory size", e)
      0L
    }
  }

  suspend fun copyUriToFile(
    context: Context,
    uri: Uri,
    destinationFile: File
  ): Boolean = withContext(Dispatchers.IO) {
    try {
      context.contentResolver.openInputStream(uri)?.use { input ->
        destinationFile.outputStream().use { output ->
          input.copyTo(output)
        }
      }
      true
    } catch (e: Exception) {
      Log.e(TAG, "Error copying URI to file", e)
      false
    }
  }

  fun getFileExtension(filename: String): String {
    val lastDotIndex = filename.lastIndexOf('.')
    return if (lastDotIndex > 0 && lastDotIndex < filename.length - 1) {
      filename.substring(lastDotIndex + 1).lowercase()
    } else {
      ""
    }
  }

  fun getMimeType(filename: String): String {
    return when (getFileExtension(filename)) {
      "jpg", "jpeg" -> "image/jpeg"
      "png" -> "image/png"
      "gif" -> "image/gif"
      "webp" -> "image/webp"
      "mp3" -> "audio/mpeg"
      "wav" -> "audio/wav"
      "mp4" -> "video/mp4"
      "pdf" -> "application/pdf"
      "json" -> "application/json"
      "txt" -> "text/plain"
      "tflite", "task", "litermlm" -> "application/octet-stream"
      else -> "application/octet-stream"
    }
  }

  suspend fun ensureDirectory(directory: File): Boolean = withContext(Dispatchers.IO) {
    try {
      if (!directory.exists()) {
        directory.mkdirs()
      } else {
        directory.isDirectory
      }
    } catch (e: Exception) {
      Log.e(TAG, "Error ensuring directory exists", e)
      false
    }
  }

  suspend fun listFiles(
    directory: File,
    extension: String? = null
  ): List<File> = withContext(Dispatchers.IO) {
    try {
      val files = directory.listFiles()?.toList() ?: emptyList()
      if (extension != null) {
        files.filter { it.extension.equals(extension, ignoreCase = true) }
      } else {
        files
      }
    } catch (e: Exception) {
      Log.e(TAG, "Error listing files", e)
      emptyList()
    }
  }

  suspend fun createTempFile(
    prefix: String,
    suffix: String,
    directory: File? = null
  ): File? = withContext(Dispatchers.IO) {
    try {
      if (directory != null) {
        File.createTempFile(prefix, suffix, directory)
      } else {
        File.createTempFile(prefix, suffix)
      }
    } catch (e: Exception) {
      Log.e(TAG, "Error creating temp file", e)
      null
    }
  }

  suspend fun readTextFile(file: File): String? = withContext(Dispatchers.IO) {
    try {
      file.readText()
    } catch (e: Exception) {
      Log.e(TAG, "Error reading text file", e)
      null
    }
  }

  suspend fun writeTextFile(file: File, content: String): Boolean = withContext(Dispatchers.IO) {
    try {
      file.writeText(content)
      true
    } catch (e: Exception) {
      Log.e(TAG, "Error writing text file", e)
      false
    }
  }
}
