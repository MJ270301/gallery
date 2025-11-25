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

package com.google.ai.edge.gallery.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "user_preferences"
)

@Singleton
class UserPreferencesRepository @Inject constructor(
  @ApplicationContext private val context: Context
) {
  private val dataStore = context.userPreferencesDataStore
  
  companion object {
    private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    private val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
    private val DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
    private val ANALYTICS_ENABLED = booleanPreferencesKey("analytics_enabled")
    private val AUTO_DOWNLOAD_WIFI_ONLY = booleanPreferencesKey("auto_download_wifi_only")
    private val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    private val LAST_APP_VERSION = stringPreferencesKey("last_app_version")
  }
  
  // Onboarding
  val onboardingCompleted: Flow<Boolean> = dataStore.data.map { preferences ->
    preferences[ONBOARDING_COMPLETED] ?: false
  }
  
  suspend fun setOnboardingCompleted(completed: Boolean) {
    dataStore.edit { preferences ->
      preferences[ONBOARDING_COMPLETED] = completed
    }
  }
  
  // Theme
  val themePreference: Flow<String> = dataStore.data.map { preferences ->
    preferences[THEME_PREFERENCE] ?: "system"
  }
  
  suspend fun setThemePreference(theme: String) {
    dataStore.edit { preferences ->
      preferences[THEME_PREFERENCE] = theme
    }
  }
  
  // Dynamic Color
  val dynamicColorEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
    preferences[DYNAMIC_COLOR_ENABLED] ?: true
  }
  
  suspend fun setDynamicColorEnabled(enabled: Boolean) {
    dataStore.edit { preferences ->
      preferences[DYNAMIC_COLOR_ENABLED] = enabled
    }
  }
  
  // Analytics
  val analyticsEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
    preferences[ANALYTICS_ENABLED] ?: true
  }
  
  suspend fun setAnalyticsEnabled(enabled: Boolean) {
    dataStore.edit { preferences ->
      preferences[ANALYTICS_ENABLED] = enabled
    }
  }
  
  // Auto Download Settings
  val autoDownloadWifiOnly: Flow<Boolean> = dataStore.data.map { preferences ->
    preferences[AUTO_DOWNLOAD_WIFI_ONLY] ?: true
  }
  
  suspend fun setAutoDownloadWifiOnly(wifiOnly: Boolean) {
    dataStore.edit { preferences ->
      preferences[AUTO_DOWNLOAD_WIFI_ONLY] = wifiOnly
    }
  }
  
  // Notifications
  val notificationsEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
    preferences[NOTIFICATIONS_ENABLED] ?: true
  }
  
  suspend fun setNotificationsEnabled(enabled: Boolean) {
    dataStore.edit { preferences ->
      preferences[NOTIFICATIONS_ENABLED] = enabled
    }
  }
  
  // App Version Tracking
  val lastAppVersion: Flow<String> = dataStore.data.map { preferences ->
    preferences[LAST_APP_VERSION] ?: ""
  }
  
  suspend fun setLastAppVersion(version: String) {
    dataStore.edit { preferences ->
      preferences[LAST_APP_VERSION] = version
    }
  }
  
  // Reset all preferences
  suspend fun resetAllPreferences() {
    dataStore.edit { preferences ->
      preferences.clear()
    }
  }
}