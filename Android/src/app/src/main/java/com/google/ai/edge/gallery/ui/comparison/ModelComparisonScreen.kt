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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.ai.edge.gallery.GalleryTopAppBar
import com.google.ai.edge.gallery.data.Model
import com.google.ai.edge.gallery.performance.ModelComparison
import com.google.ai.edge.gallery.performance.formatBytes
import com.google.ai.edge.gallery.ui.comparison.ModelComparisonViewModel.ComparisonState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelComparisonScreen(
  models: List<Model>,
  navigateUp: () -> Unit,
  viewModel: ModelComparisonViewModel = hiltViewModel()
) {
  var testPrompt by remember { mutableStateOf("Explain quantum computing in simple terms.") }
  var selectedModels by remember { mutableStateOf(models.take(2)) }
  val comparisonState by viewModel.comparisonState.collectAsState()
  
  Scaffold(
    topBar = {
      GalleryTopAppBar(
        title = "Model Comparison",
        leftAction = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.ArrowBack,
        leftActionFn = navigateUp
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Test prompt input
      Card {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            "Test Prompt",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
          )
          OutlinedTextField(
            value = testPrompt,
            onValueChange = { testPrompt = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter test prompt...") },
            minLines = 2,
            maxLines = 4
          )
        }
      }
      
      // Model selection
      Card {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            "Select Models to Compare",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
          )
          
          LazyColumn(
            modifier = Modifier.height(200.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            items(models) { model ->
              val isSelected = selectedModels.contains(model)
              ModelSelectionItem(
                model = model,
                isSelected = isSelected,
                onSelectionChanged = { selected ->
                  if (selected) {
                    if (selectedModels.size < 5) { // Limit to 5 models
                      selectedModels = selectedModels + model
                    }
                  } else {
                    selectedModels = selectedModels - model
                  }
                }
              )
            }
          }
          
          Text(
            "${selectedModels.size}/5 models selected",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
      
      // Compare button
      Button(
        onClick = {
          if (selectedModels.size >= 2) {
            viewModel.runComparison(selectedModels, testPrompt)
          }
        },
        enabled = selectedModels.size >= 2 && comparisonState !is ComparisonState.Loading,
        modifier = Modifier.fillMaxWidth()
      ) {
        if (comparisonState is ComparisonState.Loading) {
          CircularProgressIndicator(
            modifier = Modifier.width(20.dp).height(20.dp),
            strokeWidth = 2.dp
          )
          Spacer(modifier = Modifier.width(8.dp))
        }
        Text("Compare Models")
      }
      
      // Results
      when (val state = comparisonState) {
        is ComparisonState.Idle -> {
          // Show instructions
          Card(
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
          ) {
            Text(
              "Select 2-5 models and enter a test prompt to compare their performance",
              modifier = Modifier.padding(16.dp),
              textAlign = TextAlign.Center,
              style = MaterialTheme.typography.bodyMedium
            )
          }
        }
        is ComparisonState.Loading -> {
          Card {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              CircularProgressIndicator()
              Spacer(modifier = Modifier.height(16.dp))
              Text("Running comparison...")
            }
          }
        }
        is ComparisonState.Success -> {
          ComparisonResults(state.results)
        }
        is ComparisonState.Error -> {
          Card(
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.errorContainer
            )
          ) {
            Text(
              "Error: ${state.message}",
              modifier = Modifier.padding(16.dp),
              color = MaterialTheme.colorScheme.onErrorContainer
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ModelSelectionItem(
  model: Model,
  isSelected: Boolean,
  onSelectionChanged: (Boolean) -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    androidx.compose.material3.Checkbox(
      checked = isSelected,
      onCheckedChange = onSelectionChanged
    )
    Spacer(modifier = Modifier.width(8.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = model.name,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
      )
      Text(
        text = formatBytes(model.sizeInBytes),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
private fun ComparisonResults(results: List<com.google.ai.edge.gallery.performance.ModelPerformanceComparison>) {
  Card {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Text(
        "Comparison Results",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium
      )
      
      // Results table
      results.forEach { result ->
        ComparisonResultItem(result)
      }
      
      // Summary
      val fastest = results.minByOrNull { it.averageInferenceTime }
      val mostEfficient = results.minByOrNull { it.memoryUsage }
      val highestRated = results.maxByOrNull { it.userRating }
      
      Card(
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer
        )
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text(
            "Winners",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium
          )
          fastest?.let {
            Text("⚡ Fastest: ${it.modelName} (${it.averageInferenceTime}ms)")
          }
          mostEfficient?.let {
            Text("💾 Most Efficient: ${it.modelName} (${it.memoryUsage}MB)")
          }
          highestRated?.let {
            Text("⭐ Highest Rated: ${it.modelName} (${"%.1f".format(it.userRating)}/5.0)")
          }
        }
      }
    }
  }
}

@Composable
private fun ComparisonResultItem(result: com.google.ai.edge.gallery.performance.ModelPerformanceComparison) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    )
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Text(
        text = result.modelName,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Medium
      )
      
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
      ) {
        MetricItem(
          icon = Icons.Outlined.Speed,
          label = "Speed",
          value = "${result.averageInferenceTime}ms"
        )
        MetricItem(
          icon = Icons.Outlined.Memory,
          label = "Memory",
          value = "${result.memoryUsage}MB"
        )
        MetricItem(
          icon = Icons.Outlined.Star,
          label = "Rating",
          value = "${"%.1f".format(result.userRating)}/5.0"
        )
      }
    }
  }
}

@Composable
private fun MetricItem(
  icon: ImageVector,
  label: String,
  value: String
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.Medium
    )
  }
}