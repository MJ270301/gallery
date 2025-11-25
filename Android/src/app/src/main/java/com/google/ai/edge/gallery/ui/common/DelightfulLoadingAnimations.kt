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
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PulsatingDots(
    modifier: Modifier = Modifier,
    dotCount: Int = 3,
    color: Color = Color(0xFF3174F1)
) {
    val dots = remember { (0 until dotCount).map { Animatable(0f) } }
    
    LaunchedEffect(Unit) {
        dots.forEachIndexed { index, animatable ->
            launch {
                delay(index * 150L)
                animatable.animateTo(
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(600, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                )
            }
        }
    }
    
    Canvas(modifier = modifier) {
        val spacing = size.width / (dotCount + 1)
        dots.forEachIndexed { index, animatable ->
            val x = spacing * (index + 1)
            val y = size.height / 2
            val radius = (size.height / 4) * (0.5f + animatable.value * 0.5f)
            val alpha = 0.3f + animatable.value * 0.7f
            
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = alpha),
                        color.copy(alpha = alpha * 0.5f),
                        Color.Transparent
                    ),
                    center = Offset(x, y),
                    radius = radius * 2f
                ),
                center = Offset(x, y),
                radius = radius * 2f
            )
            
            drawCircle(
                color = color.copy(alpha = alpha),
                center = Offset(x, y),
                radius = radius
            )
        }
    }
}

@Composable
fun NeuralPulseLoader(
    modifier: Modifier = Modifier,
    primaryColor: Color = Color(0xFF3174F1),
    secondaryColor: Color = Color(0xFF85B1F8)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "neural_pulse")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val baseRadius = size.minDimension / 4
        
        rotate(rotation, Offset(centerX, centerY)) {
            for (i in 0..2) {
                val angle = i * 120f
                val rad = Math.toRadians(angle.toDouble())
                val distance = baseRadius * 1.5f * pulse
                val x = centerX + cos(rad).toFloat() * distance
                val y = centerY + sin(rad).toFloat() * distance
                
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            if (i % 2 == 0) primaryColor else secondaryColor,
                            Color.Transparent
                        ),
                        center = Offset(x, y),
                        radius = baseRadius * 0.8f
                    ),
                    center = Offset(x, y),
                    radius = baseRadius * 0.8f
                )
                
                drawCircle(
                    color = if (i % 2 == 0) primaryColor else secondaryColor,
                    center = Offset(x, y),
                    radius = baseRadius * 0.3f
                )
            }
        }
        
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.8f),
                    secondaryColor.copy(alpha = 0.4f),
                    Color.Transparent
                ),
                center = Offset(centerX, centerY),
                radius = baseRadius * pulse
            ),
            center = Offset(centerX, centerY),
            radius = baseRadius * pulse
        )
        
        for (i in 0..2) {
            val angle = i * 120f + rotation
            val rad = Math.toRadians(angle.toDouble())
            val distance = baseRadius * 1.5f * pulse
            val x = centerX + cos(rad).toFloat() * distance
            val y = centerY + sin(rad).toFloat() * distance
            
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.6f),
                        secondaryColor.copy(alpha = 0.3f)
                    ),
                    start = Offset(centerX, centerY),
                    end = Offset(x, y)
                ),
                start = Offset(centerX, centerY),
                end = Offset(x, y),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun OrbitingLoader(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF3174F1)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orbiting")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val orbitRadius = size.minDimension / 3
        
        for (i in 0 until 8) {
            val angle = (rotation + i * 45f)
            val rad = Math.toRadians(angle.toDouble())
            val x = centerX + cos(rad).toFloat() * orbitRadius
            val y = centerY + sin(rad).toFloat() * orbitRadius
            
            val alpha = (cos(Math.toRadians((rotation + i * 45f).toDouble())) + 1f) / 2f
            val radius = 3f + alpha.toFloat() * 5f
            
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = alpha.toFloat() * 0.8f),
                        Color.Transparent
                    ),
                    center = Offset(x, y),
                    radius = radius * 2f
                ),
                center = Offset(x, y),
                radius = radius * 2f
            )
            
            drawCircle(
                color = color.copy(alpha = alpha.toFloat()),
                center = Offset(x, y),
                radius = radius
            )
        }
        
        drawCircle(
            color = color.copy(alpha = 0.3f),
            center = Offset(centerX, centerY),
            radius = orbitRadius,
            style = Stroke(width = 1f)
        )
    }
}

@Composable
fun WaveLoader(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF3174F1),
    barCount: Int = 5
) {
    val bars = remember { (0 until barCount).map { Animatable(0f) } }
    
    LaunchedEffect(Unit) {
        bars.forEachIndexed { index, animatable ->
            launch {
                delay(index * 100L)
                animatable.animateTo(
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(800, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                )
            }
        }
    }
    
    Canvas(modifier = modifier) {
        val barWidth = size.width / (barCount * 2 - 1)
        val maxHeight = size.height
        
        bars.forEachIndexed { index, animatable ->
            val x = index * barWidth * 2
            val height = maxHeight * (0.3f + animatable.value * 0.7f)
            val y = (maxHeight - height) / 2
            
            val gradient = Brush.verticalGradient(
                colors = listOf(
                    color,
                    color.copy(alpha = 0.6f)
                ),
                startY = y,
                endY = y + height
            )
            
            drawRoundRect(
                brush = gradient,
                topLeft = Offset(x, y),
                size = androidx.compose.ui.geometry.Size(barWidth, height),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2)
            )
        }
    }
}

@Composable
fun BrainLoader(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF3174F1)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "brain")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = size.minDimension / 3
        
        val leftCenter = Offset(centerX - radius / 2, centerY)
        val rightCenter = Offset(centerX + radius / 2, centerY)
        
        for (hemisphere in listOf(leftCenter, rightCenter)) {
            val path = Path()
            val segments = 8
            
            for (i in 0..segments) {
                val angle = (i * 180f / segments - 90f + phase / 2f)
                val rad = Math.toRadians(angle.toDouble())
                val waveOffset = sin(Math.toRadians((phase + i * 45f).toDouble())).toFloat() * 8f
                val x = hemisphere.x + cos(rad).toFloat() * (radius + waveOffset)
                val y = hemisphere.y + sin(rad).toFloat() * (radius + waveOffset)
                
                if (i == 0) path.moveTo(x, y)
                else path.lineTo(x, y)
            }
            
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
            
            val pulseValue = (sin(Math.toRadians(phase.toDouble())) + 1f) / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = (0.3f + pulseValue.toFloat() * 0.3f)),
                        Color.Transparent
                    ),
                    center = hemisphere,
                    radius = radius * 0.8f
                ),
                center = hemisphere,
                radius = radius * 0.8f
            )
        }
        
        val connectionY = centerY + sin(Math.toRadians(phase.toDouble())).toFloat() * 5f
        drawLine(
            color = color.copy(alpha = 0.6f),
            start = Offset(centerX - radius / 2, connectionY),
            end = Offset(centerX + radius / 2, connectionY),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun SmartLoader(
    modifier: Modifier = Modifier,
    size: Int = 80
) {
    Box(modifier = modifier.size(size.dp)) {
        BrainLoader(
            modifier = Modifier.size(size.dp),
            color = Color(0xFF3174F1)
        )
    }
}
