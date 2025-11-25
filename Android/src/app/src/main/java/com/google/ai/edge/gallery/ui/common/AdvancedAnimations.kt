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

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

fun Modifier.morphingShape(
    enabled: Boolean = true,
    morphSpeed: Int = 3000
): Modifier = composed {
    if (!enabled) return@composed this
    
    val infiniteTransition = rememberInfiniteTransition(label = "morphing")
    val morph1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(morphSpeed, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "morph1"
    )
    val morph2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(morphSpeed + 500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "morph2"
    )
    
    this.graphicsLayer {
        scaleX = 1f + morph1 * 0.03f
        scaleY = 1f + morph2 * 0.03f
        rotationZ = morph1 * 2f - morph2 * 2f
    }
}

fun Modifier.floatingAnimation(
    enabled: Boolean = true,
    floatDistance: Float = 8f,
    durationMillis: Int = 2500
): Modifier = composed {
    if (!enabled) return@composed this
    
    val infiniteTransition = rememberInfiniteTransition(label = "floating")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = -floatDistance,
        targetValue = floatDistance,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_offset"
    )
    
    this.graphicsLayer {
        translationY = offsetY
    }
}

fun Modifier.rotatingGlow(
    enabled: Boolean = true,
    color: Color = Color(0xFF3174F1),
    rotationDurationMillis: Int = 4000
): Modifier = composed {
    if (!enabled) return@composed this
    
    val infiniteTransition = rememberInfiniteTransition(label = "rotating_glow")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(rotationDurationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    this.graphicsLayer {
        rotationZ = rotation
        shadowElevation = 8f
    }
}

fun Modifier.magneticEffect(
    enabled: Boolean = true,
    strength: Float = 0.3f
): Modifier = composed {
    if (!enabled) return@composed this
    
    val scaleX = remember { Animatable(1f) }
    val scaleY = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }
    
    this.graphicsLayer {
        this.scaleX = scaleX.value
        this.scaleY = scaleY.value
        rotationZ = rotation.value
    }
}

fun Modifier.elasticBounce(
    enabled: Boolean = true
): Modifier = composed {
    if (!enabled) return@composed this
    
    val scale = remember { Animatable(1f) }
    
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(5000)
            launch {
                scale.animateTo(
                    1.1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
                scale.animateTo(
                    1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
    }
    
    this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

@Composable
fun ParticleField(
    modifier: Modifier = Modifier,
    particleCount: Int = 20,
    color: Color = Color.White.copy(alpha = 0.3f)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "particle_field")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val maxRadius = size.minDimension / 2
        
        for (i in 0 until particleCount) {
            val angle = (i * 360f / particleCount + phase) * (Math.PI / 180f)
            val radius = maxRadius * (0.3f + (i % 3) * 0.2f)
            val x = centerX + cos(angle).toFloat() * radius
            val y = centerY + sin(angle).toFloat() * radius
            val particleRadius = 2f + (i % 3) * 1.5f
            
            val alpha = (sin(Math.toRadians((phase + i * 30f).toDouble())) + 1f) / 2f
            
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = (color.alpha * alpha).toFloat()),
                        Color.Transparent
                    ),
                    center = Offset(x, y),
                    radius = particleRadius * 3f
                ),
                center = Offset(x, y),
                radius = particleRadius * 3f
            )
            
            drawCircle(
                color = color.copy(alpha = (color.alpha * alpha).toFloat()),
                center = Offset(x, y),
                radius = particleRadius
            )
        }
    }
}

fun DrawScope.drawNeuralPulse(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float = 1f
) {
    for (i in 0..2) {
        val pulseRadius = radius * (1f + i * 0.3f)
        val pulseAlpha = alpha / (i + 1)
        
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    color.copy(alpha = pulseAlpha * 0.4f),
                    Color.Transparent
                ),
                center = center,
                radius = pulseRadius
            ),
            center = center,
            radius = pulseRadius
        )
    }
    
    drawCircle(
        color = color.copy(alpha = alpha),
        center = center,
        radius = radius
    )
}

fun Modifier.waveEffect(
    enabled: Boolean = true,
    color: Color = Color(0xFF3174F1)
): Modifier = composed {
    if (!enabled) return@composed this
    
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    
    this.graphicsLayer {
        translationY = sin(Math.toRadians(wavePhase.toDouble())).toFloat() * 4f
        alpha = 0.8f + sin(Math.toRadians(wavePhase.toDouble())).toFloat() * 0.2f
    }
}

fun Modifier.breathingGlow(
    enabled: Boolean = true,
    color: Color = Color(0xFF3174F1),
    minAlpha: Float = 0.3f,
    maxAlpha: Float = 0.8f
): Modifier = composed {
    if (!enabled) return@composed this
    
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = minAlpha,
        targetValue = maxAlpha,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    
    this.graphicsLayer {
        shadowElevation = 12f * (glowAlpha / maxAlpha)
        alpha = glowAlpha
    }
}
