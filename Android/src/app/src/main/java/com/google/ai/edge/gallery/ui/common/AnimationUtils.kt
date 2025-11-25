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

package com.google.ai.edge.gallery.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun FadeInAnimation(
  visible: Boolean,
  durationMs: Int = 300,
  content: @Composable AnimatedVisibilityScope.() -> Unit
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(animationSpec = tween(durationMs)),
    exit = fadeOut(animationSpec = tween(durationMs)),
    content = content
  )
}

@Composable
fun SlideInFromLeftAnimation(
  visible: Boolean,
  durationMs: Int = 300,
  content: @Composable AnimatedVisibilityScope.() -> Unit
) {
  AnimatedVisibility(
    visible = visible,
    enter = slideInHorizontally(
      animationSpec = tween(durationMs),
      initialOffsetX = { -it }
    ) + fadeIn(animationSpec = tween(durationMs)),
    exit = slideOutHorizontally(
      animationSpec = tween(durationMs),
      targetOffsetX = { -it }
    ) + fadeOut(animationSpec = tween(durationMs)),
    content = content
  )
}

@Composable
fun SlideInFromRightAnimation(
  visible: Boolean,
  durationMs: Int = 300,
  content: @Composable AnimatedVisibilityScope.() -> Unit
) {
  AnimatedVisibility(
    visible = visible,
    enter = slideInHorizontally(
      animationSpec = tween(durationMs),
      initialOffsetX = { it }
    ) + fadeIn(animationSpec = tween(durationMs)),
    exit = slideOutHorizontally(
      animationSpec = tween(durationMs),
      targetOffsetX = { it }
    ) + fadeOut(animationSpec = tween(durationMs)),
    content = content
  )
}

@Composable
fun ExpandAnimation(
  visible: Boolean,
  durationMs: Int = 300,
  content: @Composable AnimatedVisibilityScope.() -> Unit
) {
  AnimatedVisibility(
    visible = visible,
    enter = expandVertically(
      animationSpec = tween(durationMs)
    ) + fadeIn(animationSpec = tween(durationMs)),
    exit = shrinkVertically(
      animationSpec = tween(durationMs)
    ) + fadeOut(animationSpec = tween(durationMs)),
    content = content
  )
}

@Composable
fun ScaleInAnimation(
  visible: Boolean,
  durationMs: Int = 300,
  content: @Composable AnimatedVisibilityScope.() -> Unit
) {
  AnimatedVisibility(
    visible = visible,
    enter = scaleIn(
      animationSpec = tween(durationMs),
      initialScale = 0.8f
    ) + fadeIn(animationSpec = tween(durationMs)),
    exit = scaleOut(
      animationSpec = tween(durationMs),
      targetScale = 0.8f
    ) + fadeOut(animationSpec = tween(durationMs)),
    content = content
  )
}

@Composable
fun BouncyScaleAnimation(
  visible: Boolean,
  content: @Composable AnimatedVisibilityScope.() -> Unit
) {
  AnimatedVisibility(
    visible = visible,
    enter = scaleIn(
      animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
      ),
      initialScale = 0.5f
    ) + fadeIn(),
    exit = scaleOut(
      animationSpec = tween(200),
      targetScale = 0.8f
    ) + fadeOut(animationSpec = tween(200)),
    content = content
  )
}

@Composable
fun AnimatedScale(
  targetScale: Float,
  durationMs: Int = 300,
  content: @Composable (scale: Float) -> Unit
) {
  val scale by animateFloatAsState(
    targetValue = targetScale,
    animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
    label = "scale"
  )
  content(scale)
}

@Composable
fun AnimatedAlpha(
  targetAlpha: Float,
  durationMs: Int = 300,
  content: @Composable (alpha: Float) -> Unit
) {
  val alpha by animateFloatAsState(
    targetValue = targetAlpha,
    animationSpec = tween(durationMs),
    label = "alpha"
  )
  content(alpha)
}

@Composable
fun AnimatedElevation(
  targetElevation: Dp,
  durationMs: Int = 300,
  content: @Composable (elevation: Dp) -> Unit
) {
  val elevation by animateDpAsState(
    targetValue = targetElevation,
    animationSpec = tween(durationMs),
    label = "elevation"
  )
  content(elevation)
}

@Composable
fun PulseAnimation(
  minScale: Float = 0.95f,
  maxScale: Float = 1.05f,
  durationMs: Int = 1000,
  content: @Composable (scale: Float) -> Unit
) {
  val scale = remember { Animatable(minScale) }
  
  LaunchedEffect(Unit) {
    while (true) {
      scale.animateTo(
        targetValue = maxScale,
        animationSpec = tween(durationMs / 2)
      )
      scale.animateTo(
        targetValue = minScale,
        animationSpec = tween(durationMs / 2)
      )
    }
  }
  
  content(scale.value)
}

@Composable
fun ShakeAnimation(
  enabled: Boolean,
  onAnimationEnd: () -> Unit = {},
  content: @Composable (offsetX: Float) -> Unit
) {
  val offsetX = remember { Animatable(0f) }
  
  LaunchedEffect(enabled) {
    if (enabled) {
      repeat(3) {
        offsetX.animateTo(10f, animationSpec = tween(50))
        offsetX.animateTo(-10f, animationSpec = tween(50))
      }
      offsetX.animateTo(0f, animationSpec = tween(50))
      onAnimationEnd()
    }
  }
  
  content(offsetX.value)
}

@Composable
fun BounceAnimation(
  enabled: Boolean,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  val scale = remember { Animatable(1f) }
  
  LaunchedEffect(enabled) {
    if (enabled) {
      scale.animateTo(0.9f, animationSpec = tween(100))
      scale.animateTo(
        1.1f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMedium
        )
      )
      scale.animateTo(1f, animationSpec = tween(100))
    }
  }
  
  Box(modifier = modifier.scale(scale.value)) {
    content()
  }
}

@Composable
fun RotateAnimation(
  enabled: Boolean,
  durationMs: Int = 1000,
  content: @Composable (rotation: Float) -> Unit
) {
  val rotation = remember { Animatable(0f) }
  
  LaunchedEffect(enabled) {
    if (enabled) {
      rotation.animateTo(
        360f,
        animationSpec = tween(durationMs)
      )
      rotation.snapTo(0f)
    }
  }
  
  content(rotation.value)
}

@Composable
fun rememberAnimatedFloat(
  initialValue: Float = 0f,
  targetValue: Float,
  durationMs: Int = 300
): Animatable<Float, AnimationVector1D> {
  val animatable = remember { Animatable(initialValue) }
  
  LaunchedEffect(targetValue) {
    animatable.animateTo(
      targetValue,
      animationSpec = tween(durationMs)
    )
  }
  
  return animatable
}

@Composable
fun shimmerEffect(
  widthOfShadowBrush: Int = 500,
  angleOfAxisY: Float = 270f,
  durationMs: Int = 1000,
  content: @Composable (offsetX: Float) -> Unit
) {
  val animatable = remember { Animatable(0f) }
  
  LaunchedEffect(Unit) {
    while (true) {
      animatable.animateTo(
        1f,
        animationSpec = tween(durationMs)
      )
      animatable.snapTo(0f)
    }
  }
  
  content(animatable.value)
}
