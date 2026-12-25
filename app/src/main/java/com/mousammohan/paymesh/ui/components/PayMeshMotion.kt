package com.mousammohan.paymesh.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.AmberPeachBright
import com.mousammohan.paymesh.ui.theme.MintReady
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared Apple-style fluid motion tokens:
 * - Strong exponential ease-out (never ease-in)
 * - Critically damped house spring (damping 1.0, response ~0.35s)
 * - Gently under-damped spring reserved for rare physical settles
 */
object PayMeshMotion {
    val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
    val EaseInOut = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)
    val EaseDrawer = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

    fun <T> fluidSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 380f
    )

    fun <T> settleSpring() = spring<T>(
        dampingRatio = 0.82f,
        stiffness = 340f
    )
}

/** Reads Android Accessibility animator duration scale to honor reduced motion. */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

/**
 * Signature PayMesh choreographed splash logo animation (icon only — NO border, NO box, NO frame):
 * 1. Center hub settles in (0ms, scale 0.82 -> 1.0, fade)
 * 2. 6 spokes radiate outward (70ms overlap)
 * 3. 6 outer nodes pop cleanly into place (180ms overlap, damped 0.82 settle)
 * 4. Hex-star webbing draws in (260ms overlap)
 * 5. Subtle one-shot breath pulse (680ms -> 1080ms) before handing off smoothly
 */
@Composable
fun PayMeshAnimatedLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 92.dp,
    onAnimationComplete: () -> Unit = {}
) {
    val reduceMotion = rememberReduceMotion()
    val hubAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val hubScale = remember { Animatable(if (reduceMotion) 1f else 0.82f) }
    val spokeProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val nodeScale = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val webAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val breathScale = remember { Animatable(1f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            delay(360L)
            onAnimationComplete()
            return@LaunchedEffect
        }
        coroutineScope {
            // Beat 1: Center hub (Lead)
            launch {
                hubAlpha.animateTo(1f, tween(260, easing = PayMeshMotion.EaseOut))
            }
            launch {
                hubScale.animateTo(1f, PayMeshMotion.settleSpring())
            }
            // Beat 2: 6 spokes draw radially outward
            launch {
                delay(70L)
                spokeProgress.animateTo(1f, tween(420, easing = PayMeshMotion.EaseOut))
            }
            // Beat 3: 6 outer nodes settle
            launch {
                delay(180L)
                nodeScale.animateTo(1f, PayMeshMotion.settleSpring())
            }
            // Beat 4: Hex webbing locks in
            launch {
                delay(270L)
                webAlpha.animateTo(1f, tween(380, easing = PayMeshMotion.EaseOut))
            }
        }
        // Beat 5: Subtle breath settle before handoff
        breathScale.animateTo(1.04f, tween(200, easing = PayMeshMotion.EaseOut))
        breathScale.animateTo(1f, PayMeshMotion.fluidSpring())
        delay(80L)
        onAnimationComplete()
    }

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = breathScale.value
                scaleY = breathScale.value
            }
    ) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val center = Offset(cx, cy)
        val outerR = this.size.minDimension * 0.39f
        val nodeR = this.size.minDimension * 0.088f
        val spokeW = this.size.minDimension * 0.07f
        val webW = this.size.minDimension * 0.055f

        val nodes = List(6) { i ->
            val angle = (i * 60.0 - 90.0) * PI / 180.0
            Offset(
                x = cx + (outerR * cos(angle)).toFloat(),
                y = cy + (outerR * sin(angle)).toFloat()
            )
        }

        // Hex-star webbing
        val wAlpha = webAlpha.value
        if (wAlpha > 0.01f) {
            for (i in 0 until 6) {
                val next = nodes[(i + 1) % 6]
                val mid = Offset((nodes[i].x + next.x) * 0.5f, (nodes[i].y + next.y) * 0.5f)
                val innerMid = Offset(
                    mid.x + (cx - mid.x) * 0.24f,
                    mid.y + (cy - mid.y) * 0.24f
                )
                drawLine(
                    color = AmberPeach.copy(alpha = wAlpha),
                    start = nodes[i],
                    end = innerMid,
                    strokeWidth = webW,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = AmberPeach.copy(alpha = wAlpha),
                    start = innerMid,
                    end = next,
                    strokeWidth = webW,
                    cap = StrokeCap.Round
                )
            }
        }

        // Six spokes extending outward from hub
        val sProg = spokeProgress.value
        val nScale = nodeScale.value
        nodes.forEachIndexed { idx, pt ->
            val end = Offset(
                x = cx + (pt.x - cx) * sProg,
                y = cy + (pt.y - cy) * sProg
            )
            if (sProg > 0.01f) {
                drawLine(
                    color = AmberPeach.copy(alpha = sProg.coerceIn(0f, 1f)),
                    start = center,
                    end = end,
                    strokeWidth = spokeW,
                    cap = StrokeCap.Round
                )
            }
            if (nScale > 0.01f) {
                drawCircle(
                    color = (if (idx == 1 || idx == 4) AmberPeachBright else AmberPeach)
                        .copy(alpha = nScale.coerceIn(0f, 1f)),
                    radius = nodeR * (0.6f + 0.4f * nScale),
                    center = pt
                )
            }
        }

        // Center hub node
        drawCircle(
            color = AmberPeach.copy(alpha = hubAlpha.value.coerceIn(0f, 1f)),
            radius = nodeR * 1.48f * hubScale.value,
            center = center
        )
    }
}

/** Calm concentric radar pulse behind the logo on the active Processing screen. */
@Composable
fun PayMeshProcessingOrb(
    modifier: Modifier = Modifier,
    size: Dp = 112.dp
) {
    val reduceMotion = rememberReduceMotion()
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        if (!reduceMotion) {
            val infinite = rememberInfiniteTransition(label = "processingPulse")
            val progress by infinite.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "ringProgress"
            )
            val progress2 by infinite.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart,
                    initialStartOffset = androidx.compose.animation.core.StartOffset(950)
                ),
                label = "ringProgress2"
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseR = this.size.minDimension * 0.28f
                val maxR = this.size.minDimension * 0.50f
                val c = Offset(this.size.width / 2f, this.size.height / 2f)
                listOf(progress, progress2).forEach { p ->
                    drawCircle(
                        color = AmberPeach.copy(alpha = (1f - p) * 0.34f),
                        radius = baseR + (maxR - baseR) * p,
                        center = c,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }
        PayMeshLogoMark(size = size * 0.48f)
    }
}

/** Drawn checkmark animation reserved for the rare payment outcome moment. */
@Composable
fun PayMeshSuccessCheckmark(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    color: Color = MintReady
) {
    val reduceMotion = rememberReduceMotion()
    val ringScale = remember { Animatable(if (reduceMotion) 1f else 0.9f) }
    val checkProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (reduceMotion) return@LaunchedEffect
        coroutineScope {
            launch { ringScale.animateTo(1f, PayMeshMotion.settleSpring()) }
            launch {
                delay(120L)
                checkProgress.animateTo(1f, tween(380, easing = PayMeshMotion.EaseOut))
            }
        }
    }

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = ringScale.value
                scaleY = ringScale.value
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = 3.5.dp.toPx()
        drawCircle(color = color.copy(alpha = 0.14f), radius = w * 0.48f)
        drawCircle(color = color.copy(alpha = 0.55f), radius = w * 0.48f, style = Stroke(width = 1.75.dp.toPx()))

        val full = Path().apply {
            moveTo(w * 0.28f, h * 0.51f)
            lineTo(w * 0.44f, h * 0.67f)
            lineTo(w * 0.73f, h * 0.35f)
        }
        val out = Path()
        val pm = PathMeasure()
        pm.setPath(full, false)
        pm.getSegment(0f, pm.length * checkProgress.value, out, true)
        drawPath(
            path = out,
            color = color,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** Single calm GPU entrance wrapper (never starts from scale(0), instant when reduced motion is on). */
@Composable
fun PayMeshEnterFade(
    modifier: Modifier = Modifier,
    delayMs: Int = 0,
    offsetYDp: Float = 10f,
    content: @Composable () -> Unit
) {
    val reduceMotion = rememberReduceMotion()
    val alpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val offsetY = remember { Animatable(if (reduceMotion) 0f else offsetYDp) }
    LaunchedEffect(Unit) {
        if (reduceMotion) return@LaunchedEffect
        if (delayMs > 0) delay(delayMs.toLong())
        coroutineScope {
            launch { alpha.animateTo(1f, tween(240, easing = PayMeshMotion.EaseOut)) }
            launch { offsetY.animateTo(0f, tween(260, easing = PayMeshMotion.EaseOut)) }
        }
    }
    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            this.translationY = offsetY.value * density
        }
    ) {
        content()
    }
}
