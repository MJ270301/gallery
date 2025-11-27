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

package com.google.ai.edge.gallery.ui.common.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.ai.edge.gallery.ai.ImprovementStats

@Composable
fun ImprovementStatsDialog(
  stats: ImprovementStats,
  onDismiss: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
      ) {
        Icon(
          imageVector = Icons.Default.Psychology,
          contentDescription = "AI Learning",
          tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "🧠 AI Self-Improvement Stats",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Text(
          text = "I'm continuously learning and getting better! Here's what I've achieved:",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        StatsCard(
          icon = Icons.Default.Shield,
          label = "Errors Encountered",
          value = "${stats.totalErrors}",
          subValue = "${stats.uniqueErrors} unique types"
        )
        
        StatsCard(
          icon = Icons.Default.Psychology,
          label = "Errors Learned From",
          value = "${stats.errorsLearned}",
          subValue = "Never making the same mistake twice!"
        )
        
        StatsCard(
          icon = Icons.Default.TrendingUp,
          label = "Repeat Errors Prevented",
          value = "${stats.repeatErrorsPrevented}",
          subValue = "Continuous improvement in action"
        )
        
        StatsCard(
          icon = Icons.Default.AutoAwesome,
          label = "Total Responses",
          value = "${stats.totalResponses}",
          subValue = "${stats.enhancedResponses} enhanced with extra insights"
        )
        
        StatsCard(
          icon = Icons.Default.EmojiEmotions,
          label = "Quality Score",
          value = String.format("%.1f", stats.averageResponseQuality),
          subValue = "Getting better every day!"
        )
        
        if (stats.repeatErrorsPrevented > 0 && stats.totalErrors > 0) {
          val preventionRate = (stats.repeatErrorsPrevented.toFloat() / stats.totalErrors.toFloat() * 100)
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer
            )
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "🎯 Success Rate",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = String.format("%.1f%%", preventionRate),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
              )
              Text(
                text = "of errors prevented from repeating!",
                style = MaterialTheme.typography.bodySmall
              )
            }
          }
        }
        
        Text(
          text = "💡 I'm learning from every interaction to serve you better!",
          style = MaterialTheme.typography.bodySmall,
          fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
          modifier = Modifier.padding(top = 8.dp)
        )
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Awesome! 🚀")
      }
    }
  )
}

@Composable
private fun StatsCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  value: String,
  subValue: String
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceVariant
    )
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = MaterialTheme.colorScheme.primary
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
          text = subValue,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
      )
    }
  }
}
