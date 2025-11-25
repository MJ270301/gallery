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

package com.google.ai.edge.gallery.ui.onboarding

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

data class OnboardingPage(
  val title: String,
  val description: String,
  val icon: ImageVector,
  val backgroundColor: Color,
  val iconBackground: Color
)

private val onboardingPages = listOf(
  OnboardingPage(
    title = "Welcome to AI Edge Gallery",
    description = "Experience cutting-edge AI models running entirely on your device. No internet connection required once models are downloaded.",
    icon = Icons.Outlined.AutoAwesome,
    backgroundColor = Color(0xFF3174F1),
    iconBackground = Color(0xFF85B1F8)
  ),
  OnboardingPage(
    title = "Chat with AI Models",
    description = "Engage in natural conversations with powerful language models. Ask questions, get creative, and explore AI capabilities.",
    icon = Icons.Outlined.Chat,
    backgroundColor = Color(0xFF34A853),
    iconBackground = Color(0xFF6DD58C)
  ),
  OnboardingPage(
    title = "Analyze Images",
    description = "Upload images and ask questions about them. Get detailed descriptions, solve problems, and identify objects with AI vision.",
    icon = Icons.Outlined.Image,
    backgroundColor = Color(0xFFEA4335),
    iconBackground = Color(0xFFE25F57)
  ),
  OnboardingPage(
    title = "Voice Interactions",
    description = "Record audio clips and get transcriptions or translations. Experience the power of speech-to-text and language processing.",
    icon = Icons.Outlined.Mic,
    backgroundColor = Color(0xFFE37400),
    iconBackground = Color(0xFFFFB955)
  ),
  OnboardingPage(
    title = "Download Models",
    description = "Browse and download state-of-the-art AI models. Choose from various sizes and capabilities based on your needs.",
    icon = Icons.Outlined.Download,
    backgroundColor = Color(0xFF9334E6),
    iconBackground = Color(0xFFBA8FED)
  ),
  OnboardingPage(
    title = "Customize Your Experience",
    description = "Personalize themes, manage settings, and optimize performance. Make the app work exactly how you want it to.",
    icon = Icons.Outlined.Settings,
    backgroundColor = Color(0xFF0F9D58),
    iconBackground = Color(0xFF41A15F)
  )
)

@Composable
fun OnboardingScreen(
  onComplete: () -> Unit,
  onSkip: () -> Unit
) {
  val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
  val coroutineScope = rememberCoroutineScope()
  var currentPage by remember { mutableStateOf(0) }
  
  LaunchedEffect(pagerState.currentPage) {
    currentPage = pagerState.currentPage
  }
  
  Box(modifier = Modifier.fillMaxSize()) {
    // Background gradient
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              onboardingPages[currentPage].backgroundColor,
              onboardingPages[currentPage].backgroundColor.copy(alpha = 0.8f)
            )
          )
        )
    )
    
    // Content
    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Skip button
      Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.End
      ) {
        TextButton(onClick = onSkip) {
          Text(
            "Skip",
            color = Color.White
          )
        }
      }
      
      Spacer(modifier = Modifier.weight(1f))
      
      // Pager
      HorizontalPager(
        state = pagerState,
        modifier = Modifier.weight(2f)
      ) { page ->
        OnboardingPageContent(onboardingPages[page])
      }
      
      Spacer(modifier = Modifier.weight(1f))
      
      // Page indicators
      Row(
        modifier = Modifier.padding(bottom = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        repeat(onboardingPages.size) { index ->
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(
                if (index == currentPage) Color.White else Color.White.copy(alpha = 0.5f)
              )
          )
        }
      }
      
      // Navigation buttons
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        if (currentPage > 0) {
          OutlinedButton(
            onClick = {
              coroutineScope.launch {
                pagerState.animateScrollToPage(currentPage - 1)
              }
            },
            modifier = Modifier.width(120.dp)
          ) {
            Text("Previous", color = Color.White)
          }
        } else {
          Spacer(modifier = Modifier.width(120.dp))
        }
        
        if (currentPage < onboardingPages.size - 1) {
          Button(
            onClick = {
              coroutineScope.launch {
                pagerState.animateScrollToPage(currentPage + 1)
              }
            },
            modifier = Modifier.width(120.dp)
          ) {
            Text("Next")
          }
        } else {
          Button(
            onClick = onComplete,
            modifier = Modifier.width(120.dp)
          ) {
            Text("Get Started")
          }
        }
      }
    }
  }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    // Icon
    Box(
      modifier = Modifier
        .size(120.dp)
        .clip(CircleShape)
        .background(page.iconBackground),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = page.icon,
        contentDescription = null,
        modifier = Modifier.size(60.dp),
        tint = Color.White
      )
    }
    
    Spacer(modifier = Modifier.height(32.dp))
    
    // Title
    Text(
      text = page.title,
      style = MaterialTheme.typography.headlineMedium,
      fontWeight = FontWeight.Bold,
      color = Color.White,
      textAlign = TextAlign.Center
    )
    
    Spacer(modifier = Modifier.height(16.dp))
    
    // Description
    Text(
      text = page.description,
      style = MaterialTheme.typography.bodyLarge,
      color = Color.White.copy(alpha = 0.9f),
      textAlign = TextAlign.Center,
      lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.2f
    )
  }
}