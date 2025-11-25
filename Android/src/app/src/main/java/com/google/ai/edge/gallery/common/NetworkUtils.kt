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
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "NetworkUtils"

class NetworkMonitor(context: Context) {
  private val connectivityManager = 
    context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

  private val _networkState = MutableStateFlow(NetworkState.AVAILABLE)
  val networkState: StateFlow<NetworkState> = _networkState.asStateFlow()

  private val networkCallback = object : ConnectivityManager.NetworkCallback() {
    override fun onAvailable(network: Network) {
      _networkState.value = NetworkState.AVAILABLE
      Log.d(TAG, "Network available")
    }

    override fun onLost(network: Network) {
      _networkState.value = NetworkState.UNAVAILABLE
      Log.d(TAG, "Network lost")
    }

    override fun onCapabilitiesChanged(
      network: Network,
      networkCapabilities: NetworkCapabilities
    ) {
      val isMetered = !networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
      _networkState.value = if (isMetered) {
        NetworkState.METERED
      } else {
        NetworkState.AVAILABLE
      }
    }
  }

  fun startMonitoring() {
    val networkRequest = NetworkRequest.Builder()
      .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
      .build()
    
    connectivityManager.registerNetworkCallback(networkRequest, networkCallback)
  }

  fun stopMonitoring() {
    try {
      connectivityManager.unregisterNetworkCallback(networkCallback)
    } catch (e: Exception) {
      Log.e(TAG, "Error unregistering network callback", e)
    }
  }

  fun isNetworkAvailable(): Boolean {
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  }

  fun isWifiConnected(): Boolean {
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
  }

  fun isMeteredConnection(): Boolean {
    val network = connectivityManager.activeNetwork ?: return true
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return true
    return !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
  }

  fun getConnectionType(): ConnectionType {
    val network = connectivityManager.activeNetwork ?: return ConnectionType.NONE
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return ConnectionType.NONE

    return when {
      capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> ConnectionType.WIFI
      capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> ConnectionType.CELLULAR
      capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> ConnectionType.ETHERNET
      else -> ConnectionType.OTHER
    }
  }
}

enum class NetworkState {
  AVAILABLE,
  UNAVAILABLE,
  METERED
}

enum class ConnectionType {
  NONE,
  WIFI,
  CELLULAR,
  ETHERNET,
  OTHER
}

object RetryPolicy {
  
  suspend fun <T> retry(
    maxAttempts: Int = 3,
    initialDelayMs: Long = 1000,
    maxDelayMs: Long = 10000,
    factor: Double = 2.0,
    block: suspend () -> T
  ): Result<T> {
    var currentDelay = initialDelayMs
    repeat(maxAttempts) { attempt ->
      try {
        return Result.success(block())
      } catch (e: Exception) {
        Log.d(TAG, "Attempt ${attempt + 1} failed: ${e.message}")
        
        if (attempt == maxAttempts - 1) {
          return Result.failure(e)
        }
        
        delay(currentDelay)
        currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelayMs)
      }
    }
    return Result.failure(Exception("Retry failed after $maxAttempts attempts"))
  }

  suspend fun <T> retryWithCondition(
    maxAttempts: Int = 3,
    delayMs: Long = 1000,
    shouldRetry: (Exception) -> Boolean,
    block: suspend () -> T
  ): Result<T> {
    repeat(maxAttempts) { attempt ->
      try {
        return Result.success(block())
      } catch (e: Exception) {
        if (attempt == maxAttempts - 1 || !shouldRetry(e)) {
          return Result.failure(e)
        }
        delay(delayMs)
      }
    }
    return Result.failure(Exception("Retry failed"))
  }
}

fun isNetworkError(exception: Exception): Boolean {
  val message = exception.message?.lowercase() ?: ""
  return message.contains("network") ||
         message.contains("connection") ||
         message.contains("timeout") ||
         message.contains("unreachable") ||
         exception is java.net.UnknownHostException ||
         exception is java.net.SocketTimeoutException ||
         exception is java.io.IOException
}
