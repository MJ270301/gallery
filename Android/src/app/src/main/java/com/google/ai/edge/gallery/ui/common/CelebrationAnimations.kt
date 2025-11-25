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
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class ConfettiParticle(
    var x: Float,
    var y: Float,
    val color: Color,
    val size: Float,
    var velocityX: Float,
    var velocityY: Float,
    var rotation: Float,
    var rotationSpeed: Float,
    var alpha: Float = 1f,
    val shape: ConfettiShape = ConfettiShape.RECT
)

enum class ConfettiShape {
    RECT, CIRCLE, STAR, HEART
}

@Composable
fun ConfettiCelebration(
    trigger: Boolean,
    modifier: Modifier = Modifier,
    particleCount: Int = 50,
    colors: List<Color> = listOf(
        Color(0xFF3174F1),
        Color(0xFF85B1F8),
        Color(0xFFE25F57),
        Color(0xFF41A15F),
        Color(0xFFFDD45D)
    )
) {
    val particles = remember { mutableStateListOf<ConfettiParticle>() }
    var isActive by remember { mutableStateOf(false) }
    
    LaunchedEffect(trigger) {
        if (trigger && !isActive) {
            isActive = true
            particles.clear()
            
            repeat(particleCount) {
                particles.add(
                    ConfettiParticle(
                        x = Random.nextFloat(),
                        y = -0.1f,
                        color = colors.random(),
                        size = Random.nextFloat() * 8f + 4f,
                        velocityX = (Random.nextFloat() - 0.5f) * 0.004f,
                        velocityY = Random.nextFloat() * 0.003f + 0.002f,
                        rotation = Random.nextFloat() * 360f,
                        rotationSpeed = (Random.nextFloat() - 0.5f) * 10f,
                        shape = ConfettiShape.values().random()
                    )
                )
            }
            
            while (particles.any { it.y < 1.2f }) {
                delay(16)
                particles.forEach { particle ->
                    particle.x += particle.velocityX
                    particle.y += particle.velocityY
                    particle.rotation += particle.rotationSpeed
                    particle.velocityY += 0.0001f
                    
                    if (particle.y > 0.8f) {
                        particle.alpha = (1.2f - particle.y) / 0.4f
                    }
                }
            }
            
            particles.clear()
            isActive = false
        }
    }
    
    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEach { particle ->
            val x = particle.x * size.width
            val y = particle.y * size.height
            
            rotate(particle.rotation, Offset(x, y)) {
                when (particle.shape) {
                    ConfettiShape.RECT -> {
                        drawRect(
                            color = particle.color.copy(alpha = particle.alpha),
                            topLeft = Offset(x - particle.size / 2, y - particle.size / 2),
                            size = androidx.compose.ui.geometry.Size(particle.size, particle.size * 1.5f)
                        )
                    }
                    ConfettiShape.CIRCLE -> {
                        drawCircle(
                            color = particle.color.copy(alpha = particle.alpha),
                            radius = particle.size,
                            center = Offset(x, y)
                        )
                    }
                    ConfettiShape.STAR -> {
                        val path = Path()
                        val numPoints = 5
                        val outerRadius = particle.size
                        val innerRadius = particle.size * 0.5f
                        
                        for (i in 0 until numPoints * 2) {
                            val radius = if (i % 2 == 0) outerRadius else innerRadius
                            val angle = (i * Math.PI / numPoints).toFloat()
                            val px = x + cos(angle) * radius
                            val py = y + sin(angle) * radius
                            
                            if (i == 0) path.moveTo(px, py)
                            else path.lineTo(px, py)
                        }
                        path.close()
                        
                        drawPath(
                            path = path,
                            color = particle.color.copy(alpha = particle.alpha)
                        )
                    }
                    ConfettiShape.HEART -> {
                        val path = Path()
                        val width = particle.size * 1.5f
                        val height = particle.size * 1.5f
                        
                        path.moveTo(x, y + height / 4)
                        path.cubicTo(
                            x, y,
                            x - width / 2, y - height / 4,
                            x - width / 2, y + height / 4
                        )
                        path.cubicTo(
                            x - width / 2, y + height / 2,
                            x, y + height * 0.75f,
                            x, y + height
                        )
                        path.cubicTo(
                            x, y + height * 0.75f,
                            x + width / 2, y + height / 2,
                            x + width / 2, y + height / 4
                        )
                        path.cubicTo(
                            x + width / 2, y - height / 4,
                            x, y,
                            x, y + height / 4
                        )
                        
                        drawPath(
                            path = path,
                            color = particle.color.copy(alpha = particle.alpha)
                        )
                    }
                }
            }
        }
    }
}

data class SparkleParticle(
    var x: Float,
    var y: Float,
    var alpha: Float = 1f,
    val startTime: Long = System.currentTimeMillis(),
    val duration: Long = 800,
    val maxSize: Float = 12f,
    val color: Color
)

@Composable
fun SparkleEffect(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF3174F1)
) {
    val sparkles = remember { mutableStateListOf<SparkleParticle>() }
    
    LaunchedEffect(enabled) {
        if (enabled) {
            while (enabled) {
                sparkles.add(
                    SparkleParticle(
                        x = Random.nextFloat(),
                        y = Random.nextFloat(),
                        color = color.copy(alpha = Random.nextFloat() * 0.5f + 0.5f)
                    )
                )
                
                delay(100)
                
                sparkles.removeAll { sparkle ->
                    System.currentTimeMillis() - sparkle.startTime > sparkle.duration
                }
                
                sparkles.forEach { sparkle ->
                    val elapsed = System.currentTimeMillis() - sparkle.startTime
                    val progress = elapsed.toFloat() / sparkle.duration
                    sparkle.alpha = (1f - progress).coerceAtLeast(0f)
                }
            }
        }
    }
    
    Canvas(modifier = modifier.fillMaxSize()) {
        sparkles.forEach { sparkle ->
            val elapsed = System.currentTimeMillis() - sparkle.startTime
            val progress = elapsed.toFloat() / sparkle.duration
            val currentSize = sparkle.maxSize * (1f - progress) * sparkle.alpha
            
            val x = sparkle.x * size.width
            val y = sparkle.y * size.height
            
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        sparkle.color.copy(alpha = sparkle.alpha),
                        Color.Transparent
                    ),
                    center = Offset(x, y),
                    radius = currentSize * 2f
                ),
                center = Offset(x, y),
                radius = currentSize * 2f
            )
            
            val lineLength = currentSize * 1.5f
            for (angle in 0..270 step 90) {
                val rad = Math.toRadians(angle.toDouble() + progress * 180f)
                val startX = x + cos(rad).toFloat() * currentSize
                val startY = y + sin(rad).toFloat() * currentSize
                val endX = x + cos(rad).toFloat() * (currentSize + lineLength)
                val endY = y + sin(rad).toFloat() * (currentSize + lineLength)
                
                drawLine(
                    color = sparkle.color.copy(alpha = sparkle.alpha * 0.6f),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = 2f
                )
            }
        }
    }
}

@Composable
fun SuccessRippleEffect(
    trigger: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF41A15F)
) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    
    LaunchedEffect(trigger) {
        if (trigger) {
            launch {
                scale.snapTo(0f)
                alpha.snapTo(0.8f)
                
                launch {
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(600, easing = FastOutSlowInEasing)
                    )
                }
                
                delay(200)
                alpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(400, easing = LinearEasing)
                )
            }
        }
    }
    
    Canvas(modifier = modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val maxRadius = size.maxDimension
        
        for (i in 0..2) {
            val rippleRadius = maxRadius * scale.value * (1f + i * 0.15f)
            val rippleAlpha = alpha.value / (i + 1)
            
            drawCircle(
                color = color.copy(alpha = rippleAlpha),
                radius = rippleRadius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 3f / (i + 1))
            )
            
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        color.copy(alpha = rippleAlpha * 0.2f),
                        Color.Transparent
                    ),
                    center = Offset(centerX, centerY),
                    radius = rippleRadius
                ),
                radius = rippleRadius,
                center = Offset(centerX, centerY)
            )
        }
    }
}

fun Modifier.joyfulBounce(
    enabled: Boolean = true
): androidx.compose.ui.Modifier = this.then(
    if (enabled) {
        androidx.compose.ui.composed {
            val scale = remember { Animatable(1f) }
            
            LaunchedEffect(Unit) {
                launch {
                    scale.animateTo(
                        targetValue = 1.15f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            }
            
            androidx.compose.ui.Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
        }
    } else {
        androidx.compose.ui.Modifier
    }
)

@Composable
fun PulsingHeart(
    modifier: Modifier = Modifier,
    color: Color = Color.Red
) {
    val scale = remember { Animatable(1f) }
    
    LaunchedEffect(Unit) {
        while (true) {
            scale.animateTo(
                targetValue = 1.2f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            delay(500)
        }
    }
    
    Canvas(modifier = modifier
        .androidx.compose.ui.Modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
    ) {
        val width = size.width
        val height = size.height
        val centerX = width / 2
        val centerY = height / 2
        
        val path = Path()
        path.moveTo(centerX, centerY + height / 4)
        path.cubicTo(
            centerX, centerY - height / 8,
            centerX - width / 2, centerY - height / 4,
            centerX - width / 2, centerY + height / 8
        )
        path.cubicTo(
            centerX - width / 2, centerY + height / 3,
            centerX, centerY + height / 2,
            centerX, centerY + height / 2
        )
        path.cubicTo(
            centerX, centerY + height / 2,
            centerX + width / 2, centerY + height / 3,
            centerX + width / 2, centerY + height / 8
        )
        path.cubicTo(
            centerX + width / 2, centerY - height / 4,
            centerX, centerY - height / 8,
            centerX, centerY + height / 4
        )
        
        drawPath(
            path = path,
            brush = Brush.radialGradient(
                colors = listOf(
                    color,
                    color.copy(alpha = 0.7f)
                ),
                center = Offset(centerX, centerY)
            )
        )
    }
}
