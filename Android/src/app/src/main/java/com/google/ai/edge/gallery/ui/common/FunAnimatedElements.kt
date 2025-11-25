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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedAIIcon(
    modifier: Modifier = Modifier,
    primaryColor: Color = Color(0xFF3174F1),
    secondaryColor: Color = Color(0xFF85B1F8)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ai_icon")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = size.minDimension / 3
        
        rotate(rotation, Offset(centerX, centerY)) {
            for (i in 0 until 6) {
                val angle = i * 60f
                val rad = Math.toRadians(angle.toDouble())
                val distance = radius * pulse
                val x = centerX + cos(rad).toFloat() * distance
                val y = centerY + sin(rad).toFloat() * distance
                
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            if (i % 2 == 0) primaryColor else secondaryColor,
                            Color.Transparent
                        ),
                        center = Offset(x, y),
                        radius = 12f
                    ),
                    center = Offset(x, y),
                    radius = 12f
                )
                
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.4f),
                            secondaryColor.copy(alpha = 0.2f)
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
        
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryColor,
                    secondaryColor
                ),
                center = Offset(centerX, centerY),
                radius = 20f * pulse
            ),
            center = Offset(centerX, centerY),
            radius = 20f * pulse
        )
        
        rotate(-rotation * 2, Offset(centerX, centerY)) {
            for (i in 0 until 3) {
                val angle = i * 120f
                val rad = Math.toRadians(angle.toDouble())
                val distance = radius * 0.6f
                val x = centerX + cos(rad).toFloat() * distance
                val y = centerY + sin(rad).toFloat() * distance
                
                drawCircle(
                    color = Color.White,
                    center = Offset(x, y),
                    radius = 4f
                )
            }
        }
    }
}

@Composable
fun ThinkingAnimation(
    modifier: Modifier = Modifier,
    text: String = "Thinking",
    color: Color = Color(0xFF3174F1)
) {
    val dots = remember { listOf(
        Animatable(0f),
        Animatable(0f),
        Animatable(0f)
    ) }
    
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
    
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = color,
            fontWeight = FontWeight.Medium
        )
        
        Canvas(modifier = Modifier
            .size(60.dp)
            .graphicsLayer {
                translationX = size.width
            }
        ) {
            val spacing = size.width / 4
            dots.forEachIndexed { index, animatable ->
                val x = spacing * (index + 0.5f)
                val y = size.height / 2
                val offset = -10f * animatable.value
                
                drawCircle(
                    color = color.copy(alpha = 0.3f + animatable.value * 0.7f),
                    center = Offset(x, y + offset),
                    radius = 4f + animatable.value * 2f
                )
            }
        }
    }
}

@Composable
fun ProcessingAnimation(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF3174F1)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "processing")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )
    
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = size.minDimension / 2.5f
        
        val path = Path()
        val sweepAngle = 270f
        val startAngle = -90f + progress * 360f
        
        val startRad = Math.toRadians(startAngle.toDouble())
        val startX = centerX + cos(startRad).toFloat() * radius
        val startY = centerY + sin(startRad).toFloat() * radius
        
        path.moveTo(startX, startY)
        
        for (angle in 0..sweepAngle.toInt() step 5) {
            val currentAngle = startAngle + angle
            val rad = Math.toRadians(currentAngle.toDouble())
            val x = centerX + cos(rad).toFloat() * radius
            val y = centerY + sin(rad).toFloat() * radius
            path.lineTo(x, y)
        }
        
        drawPath(
            path = path,
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color.Transparent,
                    color.copy(alpha = 0.3f),
                    color,
                    color,
                    color.copy(alpha = 0.3f),
                    Color.Transparent
                ),
                center = Offset(centerX, centerY)
            ),
            style = Stroke(width = 8f, cap = StrokeCap.Round)
        )
        
        val particleCount = 8
        for (i in 0 until particleCount) {
            val particleProgress = (progress + i.toFloat() / particleCount) % 1f
            val angle = particleProgress * 360f - 90f
            val rad = Math.toRadians(angle.toDouble())
            val distance = radius * (0.8f + sin(particleProgress * Math.PI * 4).toFloat() * 0.2f)
            val x = centerX + cos(rad).toFloat() * distance
            val y = centerY + sin(rad).toFloat() * distance
            
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = 1f - particleProgress),
                        Color.Transparent
                    ),
                    center = Offset(x, y),
                    radius = 6f
                ),
                center = Offset(x, y),
                radius = 6f
            )
        }
    }
}

@Composable
fun SuccessCheckmark(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF41A15F)
) {
    val progress = remember { Animatable(0f) }
    val scale = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessHigh
                )
            )
        }
        delay(200)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(400, easing = FastOutSlowInEasing)
        )
    }
    
    Canvas(modifier = modifier
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
    ) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = size.minDimension / 2.5f
        
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    color.copy(alpha = 0.2f),
                    Color.Transparent
                ),
                center = Offset(centerX, centerY),
                radius = radius * 1.5f
            ),
            center = Offset(centerX, centerY),
            radius = radius * 1.5f
        )
        
        drawCircle(
            color = color,
            center = Offset(centerX, centerY),
            radius = radius,
            style = Stroke(width = 4f)
        )
        
        val checkPath = Path()
        val checkStartX = centerX - radius * 0.4f
        val checkStartY = centerY
        val checkMidX = centerX - radius * 0.1f
        val checkMidY = centerY + radius * 0.3f
        val checkEndX = centerX + radius * 0.4f
        val checkEndY = centerY - radius * 0.3f
        
        checkPath.moveTo(checkStartX, checkStartY)
        
        val currentProgress = progress.value
        if (currentProgress < 0.5f) {
            val segmentProgress = currentProgress / 0.5f
            checkPath.lineTo(
                checkStartX + (checkMidX - checkStartX) * segmentProgress,
                checkStartY + (checkMidY - checkStartY) * segmentProgress
            )
        } else {
            checkPath.lineTo(checkMidX, checkMidY)
            val segmentProgress = (currentProgress - 0.5f) / 0.5f
            checkPath.lineTo(
                checkMidX + (checkEndX - checkMidX) * segmentProgress,
                checkMidY + (checkEndY - checkMidY) * segmentProgress
            )
        }
        
        drawPath(
            path = checkPath,
            color = color,
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun ErrorCross(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFE25F57)
) {
    val progress = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        launch {
            rotation.animateTo(
                targetValue = 360f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        )
    }
    
    Canvas(modifier = modifier
        .graphicsLayer {
            rotationZ = rotation.value
        }
    ) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = size.minDimension / 2.5f
        
        drawCircle(
            color = color,
            center = Offset(centerX, centerY),
            radius = radius,
            style = Stroke(width = 4f)
        )
        
        val lineLength = radius * 0.6f * progress.value
        
        drawLine(
            color = color,
            start = Offset(centerX - lineLength, centerY - lineLength),
            end = Offset(centerX + lineLength, centerY + lineLength),
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )
        
        drawLine(
            color = color,
            start = Offset(centerX + lineLength, centerY - lineLength),
            end = Offset(centerX - lineLength, centerY + lineLength),
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )
    }
}
