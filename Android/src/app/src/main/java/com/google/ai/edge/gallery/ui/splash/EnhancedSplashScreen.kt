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

package com.google.ai.edge.gallery.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.google.ai.edge.gallery.R

@Composable
fun EnhancedSplashScreen(
  onAnimationComplete: () -> Unit,
  showOnboarding: Boolean = false
) {
  var animationState by remember { mutableStateOf(AnimationState.START) }
  
  // Handle animation state transitions
  LaunchedEffect(animationState) {
    when (animationState) {
      AnimationState.START -> {
        kotlinx.coroutines.delay(500)
        animationState = AnimationState.LOADING
      }
      AnimationState.LOADING -> {
        kotlinx.coroutines.delay(2000)
        animationState = AnimationState.FINISHING
      }
      AnimationState.FINISHING -> {
        kotlinx.coroutines.delay(500)
        onAnimationComplete()
      }
    }
  }
  
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            Color(0xFF3174F1),
            Color(0xFF85B1F8)
          )
        )
      ),
    contentAlignment = Alignment.Center
  ) {
    SplashContent(
      animationState = animationState,
      showOnboarding = showOnboarding
    )
  }
}

@Composable
private fun SplashContent(
  animationState: AnimationState,
  showOnboarding: Boolean
) {
  val infiniteTransition = rememberInfiniteTransition(label = "splash_infinite")
  
  // Pulsing animation for the icon
  val scale by infiniteTransition.animateFloat(
    initialValue = 0.9f,
    targetValue = 1.1f,
    animationSpec = infiniteRepeatable(
      animation = tween(1000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "scale"
  )
  
  // Rotation animation for particles
  val rotation by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(4000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "rotation"
  )
  
  // Fade animations based on state
  val logoAlpha by animateFloatAsState(
    targetValue = when (animationState) {
      AnimationState.START -> 0f
      AnimationState.LOADING -> 1f
      AnimationState.FINISHING -> 0f
    },
    animationSpec = tween(800),
    label = "logo_alpha"
  )
  
  val textAlpha by animateFloatAsState(
    targetValue = when (animationState) {
      AnimationState.START -> 0f
      AnimationState.LOADING -> 1f
      AnimationState.FINISHING -> 0f
    },
    animationSpec = tween(800, delayMillis = 200),
    label = "text_alpha"
  )
  
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    // Logo with animation
    Box(
      modifier = Modifier
        .size(120.dp)
        .scale(scale)
        .alpha(logoAlpha)
    ) {
      // Main logo circle
      Box(
        modifier = Modifier
          .size(120.dp)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors = listOf(
                Color.White.copy(alpha = 0.9f),
                Color.White.copy(alpha = 0.7f)
              )
            )
          ),
        contentAlignment = Alignment.Center
      ) {
        // AI icon (you can replace with actual Lottie animation)
        LottieAnimationIcon()
      }
      
      // Rotating particles around the logo
      if (animationState == AnimationState.LOADING) {
        RotatingParticles(rotation = rotation)
      }
    }
    
    Spacer(modifier = Modifier.height(32.dp))
    
    // App title
    Text(
      text = "AI Edge Gallery",
      style = MaterialTheme.typography.headlineMedium,
      fontWeight = FontWeight.Bold,
      color = Color.White,
      modifier = Modifier.alpha(textAlpha)
    )
    
    Spacer(modifier = Modifier.height(8.dp))
    
    // Subtitle
    Text(
      text = if (showOnboarding) "Let's get you started" else "Loading AI Models...",
      style = MaterialTheme.typography.bodyLarge,
      color = Color.White.copy(alpha = 0.9f),
      modifier = Modifier.alpha(textAlpha)
    )
  }
}

@Composable
private fun LottieAnimationIcon() {
  val composition by rememberLottieComposition(
    LottieCompositionSpec.RawRes(R.raw.ai_logo_animation)
  )
  
  if (composition != null) {
    LottieAnimation(
      composition = composition,
      iterations = LottieConstants.IterateForever,
      modifier = Modifier.size(80.dp)
    )
  } else {
    // Fallback to simple icon if Lottie animation is not available
    androidx.compose.material3.Icon(
      imageVector = androidx.compose.material.icons.Icons.Outlined.SmartToy,
      contentDescription = null,
      modifier = Modifier.size(80.dp),
      tint = Color(0xFF3174F1)
    )
  }
}

@Composable
private fun RotatingParticles(rotation: Float) {
  val particleCount = 6
  val radius = 80.dp
  
  for (i in 0 until particleCount) {
    val angle = (360f / particleCount) * i + rotation
    val x = (radius.value * kotlin.math.cos(Math.toRadians(angle.toDouble()))).dp
    val y = (radius.value * kotlin.math.sin(Math.toRadians(angle.toDouble()))).dp
    
    Box(
      modifier = Modifier
        .size(8.dp)
        .offset(x, y)
        .graphicsLayer {
          alpha = 0.6f
          rotationZ = rotation + (i * 60f)
        }
        .clip(CircleShape)
        .background(
          Brush.radialGradient(
            colors = listOf(
              Color.White,
              Color.White.copy(alpha = 0.3f)
            )
          )
        )
    )
  }
}

enum class AnimationState {
  START,
  LOADING,
  FINISHING
}