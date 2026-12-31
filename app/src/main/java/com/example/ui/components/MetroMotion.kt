package com.example.ui.components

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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Signature Windows Phone / Nokia Lumia 3D Tilt-Down Press modifier.
 * Presses the touched edge/corner down in 3D perspective space while slightly scaling inward,
 * reproducing the tactile ceramic-tile feel of Lumia devices.
 */
fun Modifier.metroTiltClickable(
    enabled: Boolean = true,
    tiltEnabled: Boolean = true,
    durationMultiplier: Float = 1.0f,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
): Modifier = composed {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current.density

    var size by remember { mutableStateOf(IntSize.Zero) }
    val scale = remember { Animatable(1f) }
    val rotX = remember { Animatable(0f) }
    val rotY = remember { Animatable(0f) }

    fun release() {
        val springSpec = spring<Float>(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = if (durationMultiplier < 0.8f) Spring.StiffnessHigh else Spring.StiffnessMedium
        )
        scope.launch {
            launch { scale.animateTo(1f, springSpec) }
            launch { rotX.animateTo(0f, springSpec) }
            launch { rotY.animateTo(0f, springSpec) }
        }
    }

    this
        .onSizeChanged { size = it }
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            rotationX = rotX.value
            rotationY = rotY.value
            cameraDistance = 14f * density
        }
        .pointerInput(enabled, tiltEnabled, durationMultiplier, onClick, onLongClick) {
            if (!enabled) return@pointerInput
            detectTapGestures(
                onPress = { offset ->
                    val w = size.width.coerceAtLeast(1).toFloat()
                    val h = size.height.coerceAtLeast(1).toFloat()
                    val nx = ((offset.x / w) * 2f - 1f).coerceIn(-1f, 1f)
                    val ny = ((offset.y / h) * 2f - 1f).coerceIn(-1f, 1f)
                    val isCenter = kotlin.math.abs(nx) < 0.35f && kotlin.math.abs(ny) < 0.35f

                    val pressDuration = (85 * durationMultiplier).toInt().coerceAtLeast(1)
                    scope.launch {
                        if (tiltEnabled && durationMultiplier > 0f) {
                            if (isCenter) {
                                launch { scale.animateTo(0.955f, tween(pressDuration)) }
                                launch { rotX.animateTo(0f, tween(pressDuration)) }
                                launch { rotY.animateTo(0f, tween(pressDuration)) }
                            } else {
                                launch { scale.animateTo(0.97f, tween(pressDuration)) }
                                launch { rotX.animateTo(-ny * 9.5f, tween(pressDuration)) }
                                launch { rotY.animateTo(nx * 9.5f, tween(pressDuration)) }
                            }
                        } else if (durationMultiplier > 0f) {
                            scale.animateTo(0.96f, tween(pressDuration))
                        }
                    }

                    tryAwaitRelease()
                    release()
                },
                onLongPress = {
                    if (onLongClick != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        release()
                        onLongClick()
                    }
                },
                onTap = {
                    onClick()
                }
            )
        }
}

/**
 * Windows Phone iconic 3D Live Tile vertical flip card.
 * Alternates between [front] and [back] using a crisp perspective flip along the X-axis,
 * staggered by [seedKey] so adjacent tiles feel alive and organic.
 */
@Composable
fun LiveTileFlipBox(
    enabled: Boolean,
    seedKey: Long,
    durationMultiplier: Float,
    modifier: Modifier = Modifier,
    front: @Composable () -> Unit,
    back: @Composable () -> Unit
) {
    val density = LocalDensity.current.density
    if (!enabled || durationMultiplier <= 0f) {
        Box(modifier = modifier) { front() }
        return
    }

    var showBack by remember(seedKey) { mutableStateOf(false) }
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(seedKey, enabled, durationMultiplier) {
        // Stagger start so every tile flips independently like Windows Phone Start
        val initialDelay = 1800L + ((seedKey * 1373L).mod(4800L))
        val interval = 5200L + ((seedKey * 919L).mod(4400L))
        delay(initialDelay)
        while (true) {
            val halfMs = (280 * durationMultiplier).toInt().coerceAtLeast(100)
            rotation.animateTo(90f, tween(halfMs, easing = FastOutSlowInEasing))
            showBack = !showBack
            rotation.snapTo(-90f)
            rotation.animateTo(0f, tween(halfMs, easing = FastOutSlowInEasing))
            delay(interval)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationX = rotation.value
                cameraDistance = 12f * density
            }
    ) {
        if (showBack) back() else front()
    }
}

/**
 * Subtle Windows Phone edit-mode breathing / floating motion applied to non-selected tiles.
 */
@Composable
fun rememberEditModeDrift(active: Boolean, seedKey: Long): Float {
    if (!active) return 0f
    val infinite = rememberInfiniteTransition(label = "edit_drift")
    val phase = ((seedKey * 37) % 100).toFloat() / 100f
    val drift by infinite.animateFloat(
        initialValue = -0.8f + phase * 0.4f,
        targetValue = 0.8f - phase * 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150 + ((seedKey % 5) * 140).toInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift_deg"
    )
    return drift
}

/**
 * Authentic Metro Turnstile entrance animation for tiles appearing on Start screen.
 */
@Composable
fun TurnstileTileEntrance(
    index: Int,
    durationMultiplier: Float,
    content: @Composable (Modifier) -> Unit
) {
    if (durationMultiplier <= 0f || index > 18) {
        content(Modifier)
        return
    }
    var visible by remember { mutableStateOf(false) }
    val alpha = remember { Animatable(0f) }
    val rotY = remember { Animatable(-24f) }
    val translateX = remember { Animatable(24f) }
    val density = LocalDensity.current.density

    LaunchedEffect(Unit) {
        val stagger = (index * 26L * durationMultiplier).toLong().coerceAtMost(280L)
        delay(stagger)
        visible = true
        val ms = (260 * durationMultiplier).toInt().coerceAtLeast(100)
        launch { alpha.animateTo(1f, tween(ms, easing = FastOutSlowInEasing)) }
        launch { rotY.animateTo(0f, tween(ms, easing = FastOutSlowInEasing)) }
        launch { translateX.animateTo(0f, tween(ms, easing = FastOutSlowInEasing)) }
    }

    content(
        Modifier.graphicsLayer {
            this.alpha = if (visible) alpha.value else 0f
            rotationY = rotY.value
            translationX = translateX.value
            cameraDistance = 16f * density
        }
    )
}

/**
 * Formats a clean lowercase or standard Metro header according to user typography preference.
 */
fun formatMetroHeader(text: String, lowercase: Boolean): String =
    if (lowercase) text.lowercase() else text

/**
 * Helper to smoothly oscillate a Ken Burns scale/offset inside the Photos live tile.
 */
@Composable
fun rememberKenBurnsOffset(active: Boolean): Pair<Float, Float> {
    if (!active) return 1f to 0f
    val transition = rememberInfiniteTransition(label = "ken_burns")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_progress"
    )
    return (1.03f + progress * 0.08f) to ((progress - 0.5f) * 14f)
}
