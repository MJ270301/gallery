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

package com.google.ai.edge.gallery.ui.comparison

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.edge.gallery.data.Model
import com.google.ai.edge.gallery.performance.ModelComparison
import com.google.ai.edge.gallery.performance.ModelPerformanceComparison
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ModelComparisonViewModel @Inject constructor() : ViewModel() {
  
  private val _comparisonState = MutableStateFlow<ComparisonState>(ComparisonState.Idle)
  val comparisonState: StateFlow<ComparisonState> = _comparisonState.asStateFlow()
  
  fun runComparison(models: List<Model>, testPrompt: String) {
    viewModelScope.launch {
      try {
        _comparisonState.value = ComparisonState.Loading
        
        // Run the comparison
        val results = ModelComparison.runComparison(
          models = models,
          testPrompt = testPrompt,
          iterations = 3
        )
        
        _comparisonState.value = ComparisonState.Success(results)
      } catch (e: Exception) {
        _comparisonState.value = ComparisonState.Error(e.message ?: "Unknown error occurred")
      }
    }
  }
  
  fun resetComparison() {
    _comparisonState.value = ComparisonState.Idle
  }
}

sealed class ComparisonState {
  object Idle : ComparisonState()
  object Loading : ComparisonState()
  data class Success(val results: List<ModelPerformanceComparison>) : ComparisonState()
  data class Error(val message: String) : ComparisonState()
}