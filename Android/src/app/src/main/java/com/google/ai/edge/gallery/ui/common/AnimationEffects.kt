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
import androidx.compose.animation.core.AnimationVector1D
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class NeuralNode(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    var connections: List<Int> = emptyList(),
    var pulsePhase: Float = Random.nextFloat() * 360f,
    val baseSize: Float = Random.nextFloat() * 2f + 1f
)

data class NeuralRipple(
    val x: Float,
    val y: Float,
    var radius: Float = 0f,
    var alpha: Float = 1f,
    val maxRadius: Float = 300f,
    val startTime: Long = System.currentTimeMillis()
)

@Composable
fun NeuralNetworkBackground(
    modifier: Modifier = Modifier,
    nodeCount: Int = 40,
    primaryColor: Color = Color(0xFF3174F1),
    secondaryColor: Color = Color(0xFF85B1F8),
    alpha: Float = 0.15f
) {
    val nodes = remember {
        mutableStateListOf<NeuralNode>().apply {
            repeat(nodeCount) {
                add(
                    NeuralNode(
                        x = Random.nextFloat(),
                        y = Random.nextFloat(),
                        vx = (Random.nextFloat() - 0.5f) * 0.0003f,
                        vy = (Random.nextFloat() - 0.5f) * 0.0003f
                    )
                )
            }
        }
    }
    
    val ripples = remember { mutableStateListOf<NeuralRipple>() }
    
    val infiniteTransition = rememberInfiniteTransition(label = "neural_pulse")
    val pulseAnimation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )
    
    LaunchedEffect(Unit) {
        while (true) {
            delay(16)
            
            nodes.forEachIndexed { index, node ->
                node.x = (node.x + node.vx + 1f) % 1f
                node.y = (node.y + node.vy + 1f) % 1f
                node.pulsePhase = (node.pulsePhase + 2f) % 360f
                
                val nearbyNodes = nodes.withIndex()
                    .filter { (i, other) ->
                        i != index && 
                        distance(node.x, node.y, other.value.x, other.value.y) < 0.15f
                    }
                    .map { it.index }
                
                node.connections = nearbyNodes
            }
            
            ripples.removeAll { ripple ->
                val age = System.currentTimeMillis() - ripple.startTime
                age > 2000
            }
            
            ripples.forEach { ripple ->
                val age = System.currentTimeMillis() - ripple.startTime
                val progress = age / 2000f
                ripple.radius = ripple.maxRadius * progress
                ripple.alpha = (1f - progress) * 0.6f
            }
        }
    }
    
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    ripples.add(
                        NeuralRipple(
                            x = offset.x / size.width,
                            y = offset.y / size.height,
                            maxRadius = 400f
                        )
                    )
                }
            }
    ) {
        nodes.forEach { node ->
            node.connections.forEach { targetIndex ->
                val target = nodes[targetIndex]
                val startX = node.x * size.width
                val startY = node.y * size.height
                val endX = target.x * size.width
                val endY = target.y * size.height
                
                val dist = distance(node.x, node.y, target.x, target.y)
                val connectionAlpha = (1f - dist / 0.15f) * alpha * 0.4f
                
                val pulseValue = (sin(Math.toRadians(node.pulsePhase.toDouble())) + 1f) / 2f
                val gradientBrush = Brush.linearGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = connectionAlpha * (0.5f + pulseValue.toFloat() * 0.5f)),
                        secondaryColor.copy(alpha = connectionAlpha * (0.3f + pulseValue.toFloat() * 0.3f))
                    ),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY)
                )
                
                drawLine(
                    brush = gradientBrush,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = 1.5f
                )
            }
        }
        
        nodes.forEach { node ->
            val x = node.x * size.width
            val y = node.y * size.height
            val pulseValue = (sin(Math.toRadians(node.pulsePhase.toDouble())) + 1f) / 2f
            val nodeSize = node.baseSize * (1f + pulseValue.toFloat() * 0.5f)
            
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = alpha * (0.8f + pulseValue.toFloat() * 0.2f)),
                        secondaryColor.copy(alpha = alpha * (0.4f + pulseValue.toFloat() * 0.2f)),
                        Color.Transparent
                    ),
                    center = Offset(x, y),
                    radius = nodeSize * 4f
                ),
                center = Offset(x, y),
                radius = nodeSize * 4f
            )
            
            drawCircle(
                color = primaryColor.copy(alpha = alpha * (0.9f + pulseValue.toFloat() * 0.1f)),
                center = Offset(x, y),
                radius = nodeSize
            )
        }
        
        ripples.forEach { ripple ->
            val x = ripple.x * size.width
            val y = ripple.y * size.height
            
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = ripple.alpha * 0.3f),
                        secondaryColor.copy(alpha = ripple.alpha * 0.2f),
                        Color.Transparent
                    ),
                    center = Offset(x, y),
                    radius = ripple.radius
                ),
                center = Offset(x, y),
                radius = ripple.radius
            )
            
            drawCircle(
                color = primaryColor.copy(alpha = ripple.alpha * 0.5f),
                center = Offset(x, y),
                radius = ripple.radius,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
            )
        }
    }
}

private fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float {
    val dx = x2 - x1
    val dy = y2 - y1
    return kotlin.math.sqrt(dx * dx + dy * dy)
}

fun Modifier.emissiveGlow(
    color: Color = Color(0xFF3174F1),
    glowRadius: Float = 24f,
    enabled: Boolean = true
): Modifier = composed {
    if (!enabled) return@composed this
    
    val infiniteTransition = rememberInfiniteTransition(label = "emissive_glow")
    val glowIntensity by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_intensity"
    )
    
    this.drawBehind {
        val glowColor = color.copy(alpha = 0.3f * glowIntensity)
        
        for (i in 1..5) {
            val radius = glowRadius * i * 0.4f
            val alpha = glowColor.alpha / (i * 1.5f)
            drawCircle(
                color = glowColor.copy(alpha = alpha),
                radius = size.minDimension / 2 + radius
            )
        }
    }
}

fun Modifier.neuralRipple(
    enabled: Boolean = true,
    rippleColor: Color = Color(0xFF3174F1)
): Modifier = composed {
    if (!enabled) return@composed this
    
    val ripples = remember { mutableStateListOf<NeuralRipple>() }
    
    LaunchedEffect(Unit) {
        while (true) {
            delay(16)
            ripples.removeAll { ripple ->
                val age = System.currentTimeMillis() - ripple.startTime
                age > 1000
            }
            
            ripples.forEach { ripple ->
                val age = System.currentTimeMillis() - ripple.startTime
                val progress = age / 1000f
                ripple.radius = ripple.maxRadius * progress
                ripple.alpha = (1f - progress) * 0.8f
            }
        }
    }
    
    this
        .drawBehind {
            ripples.forEach { ripple ->
                val x = ripple.x * size.width
                val y = ripple.y * size.height
                
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            rippleColor.copy(alpha = ripple.alpha * 0.4f),
                            rippleColor.copy(alpha = ripple.alpha * 0.2f),
                            Color.Transparent
                        ),
                        center = Offset(x, y),
                        radius = ripple.radius
                    ),
                    center = Offset(x, y),
                    radius = ripple.radius
                )
                
                for (i in 1..3) {
                    val pulseRadius = ripple.radius * (0.5f + i * 0.2f)
                    drawCircle(
                        color = rippleColor.copy(alpha = ripple.alpha * 0.3f / i),
                        center = Offset(x, y),
                        radius = pulseRadius,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f / i)
                    )
                }
            }
        }
        .pointerInput(Unit) {
            detectTapGestures { offset ->
                ripples.add(
                    NeuralRipple(
                        x = offset.x / size.width,
                        y = offset.y / size.height,
                        maxRadius = size.width.coerceAtLeast(size.height) * 0.5f
                    )
                )
            }
        }
}

fun Modifier.depth3DTransform(
    enabled: Boolean = true,
    maxRotation: Float = 15f,
    elevation: Float = 8f
): Modifier = composed {
    if (!enabled) return@composed this
    
    var pressed by remember { mutableStateOf(false) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    
    val scale = remember { Animatable(1f) }
    val rotationX = remember { Animatable(0f) }
    val rotationY = remember { Animatable(0f) }
    val translationZ = remember { Animatable(0f) }
    
    LaunchedEffect(pressed) {
        if (pressed) {
            launch {
                scale.animateTo(
                    0.95f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
            launch {
                translationZ.animateTo(
                    -elevation,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        } else {
            launch {
                scale.animateTo(
                    1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
            launch {
                rotationX.animateTo(
                    0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            launch {
                rotationY.animateTo(
                    0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            launch {
                translationZ.animateTo(
                    0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
    }
    
    this
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            rotationX = rotationX.value
            rotationY = rotationY.value
            cameraDistance = 12f * density
            translationY = translationZ.value
            shadowElevation = if (pressed) 0f else elevation
        }
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = { offset ->
                    pressed = true
                    offsetX = (offset.x / size.width - 0.5f) * 2f
                    offsetY = (offset.y / size.height - 0.5f) * 2f
                    
                    launch {
                        rotationY.animateTo(
                            offsetX * maxRotation,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                    launch {
                        rotationX.animateTo(
                            -offsetY * maxRotation,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                    
                    tryAwaitRelease()
                    pressed = false
                }
            )
        }
}

fun Modifier.organicPulse(
    enabled: Boolean = true,
    minScale: Float = 0.98f,
    maxScale: Float = 1.02f,
    durationMillis: Int = 2000
): Modifier = composed {
    if (!enabled) return@composed this
    
    val infiniteTransition = rememberInfiniteTransition(label = "organic_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

fun Modifier.shimmeringBorder(
    enabled: Boolean = true,
    color: Color = Color(0xFF3174F1),
    borderWidth: Float = 2f
): Modifier = composed {
    if (!enabled) return@composed this
    
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )
    
    this.drawBehind {
        val pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
            floatArrayOf(20f, 20f),
            offset * 40f
        )
        
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    color.copy(alpha = 0.2f),
                    color.copy(alpha = 0.8f),
                    color.copy(alpha = 0.2f)
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            ),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = borderWidth,
                pathEffect = pathEffect
            )
        )
    }
}

@Composable
fun AnimatedClickEffect(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var clicked by remember { mutableStateOf(false) }
    val scale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }
    
    LaunchedEffect(clicked) {
        if (clicked) {
            launch {
                scale.animateTo(
                    0.92f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessHigh
                    )
                )
                scale.animateTo(
                    1.05f,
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
            launch {
                rotation.animateTo(
                    -3f,
                    animationSpec = tween(100)
                )
                rotation.animateTo(
                    3f,
                    animationSpec = tween(100)
                )
                rotation.animateTo(
                    0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            clicked = false
        }
    }
    
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                rotationZ = rotation.value
            }
            .pointerInput(Unit) {
                detectTapGestures {
                    clicked = true
                    onClick()
                }
            }
    ) {
        content()
    }
}
