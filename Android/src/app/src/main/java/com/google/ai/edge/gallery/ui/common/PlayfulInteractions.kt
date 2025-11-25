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
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

fun Modifier.wiggleOnLongPress(
    enabled: Boolean = true
): Modifier = composed {
    if (!enabled) return@composed this
    
    val rotation = remember { Animatable(0f) }
    var isLongPressing by remember { mutableStateOf(false) }
    
    LaunchedEffect(isLongPressing) {
        if (isLongPressing) {
            while (isLongPressing) {
                launch {
                    rotation.animateTo(
                        targetValue = 5f,
                        animationSpec = tween(100)
                    )
                    rotation.animateTo(
                        targetValue = -5f,
                        animationSpec = tween(100)
                    )
                }
                delay(200)
            }
            rotation.animateTo(0f)
        }
    }
    
    this
        .graphicsLayer {
            rotationZ = rotation.value
        }
        .pointerInput(Unit) {
            detectTapGestures(
                onLongPress = {
                    isLongPressing = true
                },
                onPress = {
                    tryAwaitRelease()
                    isLongPressing = false
                }
            )
        }
}

fun Modifier.bouncePress(
    enabled: Boolean = true,
    bounceScale: Float = 0.92f
): Modifier = composed {
    if (!enabled) return@composed this
    
    val scale = remember { Animatable(1f) }
    
    this
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    launch {
                        scale.animateTo(
                            targetValue = bounceScale,
                            animationSpec = tween(100, easing = FastOutSlowInEasing)
                        )
                    }
                    tryAwaitRelease()
                    launch {
                        scale.animateTo(
                            targetValue = 1.1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessHigh
                            )
                        )
                        scale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                }
            )
        }
}

fun Modifier.popOnAppear(
    enabled: Boolean = true,
    delay: Long = 0
): Modifier = composed {
    if (!enabled) return@composed this
    
    val scale = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        delay(delay)
        scale.animateTo(
            targetValue = 1.2f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessHigh
            )
        )
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }
    
    this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

fun Modifier.shakeOnError(
    trigger: Boolean
): Modifier = composed {
    val offsetX = remember { Animatable(0f) }
    
    LaunchedEffect(trigger) {
        if (trigger) {
            repeat(3) {
                offsetX.animateTo(
                    targetValue = 10f,
                    animationSpec = tween(50)
                )
                offsetX.animateTo(
                    targetValue = -10f,
                    animationSpec = tween(50)
                )
            }
            offsetX.animateTo(0f)
        }
    }
    
    this.graphicsLayer {
        translationX = offsetX.value
    }
}

fun Modifier.satisfyingClick(
    enabled: Boolean = true,
    onClickComplete: () -> Unit = {}
): Modifier = composed {
    if (!enabled) return@composed this
    
    val scale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }
    
    this
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            rotationZ = rotation.value
        }
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    launch {
                        scale.animateTo(
                            targetValue = 0.88f,
                            animationSpec = tween(80, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        rotation.animateTo(
                            targetValue = Random.nextInt(-5, 5).toFloat(),
                            animationSpec = tween(80)
                        )
                    }
                    tryAwaitRelease()
                    launch {
                        scale.animateTo(
                            targetValue = 1.12f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessHigh
                            )
                        )
                        scale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                    launch {
                        rotation.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                    onClickComplete()
                }
            )
        }
}

fun Modifier.jiggle(
    enabled: Boolean = true,
    amplitude: Float = 3f
): Modifier = composed {
    if (!enabled) return@composed this
    
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        while (true) {
            launch {
                offsetX.animateTo(
                    targetValue = Random.nextFloat() * amplitude - amplitude / 2,
                    animationSpec = tween(
                        durationMillis = Random.nextInt(300, 600),
                        easing = FastOutSlowInEasing
                    )
                )
            }
            launch {
                offsetY.animateTo(
                    targetValue = Random.nextFloat() * amplitude - amplitude / 2,
                    animationSpec = tween(
                        durationMillis = Random.nextInt(300, 600),
                        easing = FastOutSlowInEasing
                    )
                )
            }
            delay(Random.nextLong(400, 800))
        }
    }
    
    this.graphicsLayer {
        translationX = offsetX.value
        translationY = offsetY.value
    }
}

fun Modifier.zoomOnHover(
    enabled: Boolean = true,
    scale: Float = 1.05f
): Modifier = composed {
    if (!enabled) return@composed this
    
    val scaleAnim = remember { Animatable(1f) }
    
    this
        .graphicsLayer {
            scaleX = scaleAnim.value
            scaleY = scaleAnim.value
        }
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    launch {
                        scaleAnim.animateTo(
                            targetValue = scale,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                    tryAwaitRelease()
                    launch {
                        scaleAnim.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                }
            )
        }
}

fun Modifier.delightfulTap(
    enabled: Boolean = true
): Modifier = composed {
    if (!enabled) return@composed this
    
    val scale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }
    
    this
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            rotationZ = rotation.value
        }
        .pointerInput(Unit) {
            detectTapGestures { offset ->
                launch {
                    val pivotX = offset.x / size.width - 0.5f
                    val pivotY = offset.y / size.height - 0.5f
                    val rotationDirection = if (pivotX > 0) -1f else 1f
                    
                    launch {
                        scale.animateTo(0.85f, tween(100))
                        scale.animateTo(1.15f, spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessHigh
                        ))
                        scale.animateTo(1f, spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMedium
                        ))
                    }
                    
                    launch {
                        rotation.animateTo(4f * rotationDirection, tween(100))
                        rotation.animateTo(0f, spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ))
                    }
                }
            }
        }
}

fun Modifier.pulseAttention(
    enabled: Boolean = true,
    repeat: Int = 3
): Modifier = composed {
    if (!enabled) return@composed this
    
    val scale = remember { Animatable(1f) }
    
    LaunchedEffect(Unit) {
        delay(500)
        repeat(repeat) {
            scale.animateTo(
                targetValue = 1.1f,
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
            delay(300)
        }
    }
    
    this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}
