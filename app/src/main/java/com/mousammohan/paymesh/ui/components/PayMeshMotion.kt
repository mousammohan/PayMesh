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
 * Signature PayMesh Bold Voice P splash animation (icon only — NO text, NO border, NO box, NO frame):
 * 1. Bold geometric Amber P settles in (0ms, scale 0.85 -> 1.0, fade)
 * 2. Peach terminal dot pops into the P counter (120ms overlap)
 * 3. Inner Peach wireless arc sweeps smoothly outward (180ms)
 * 4. Outer Amber wireless arc sweeps smoothly outward (280ms)
 * 5. Subtle one-shot breath settle before handing off smoothly
 */
@Composable
fun PayMeshAnimatedLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    onAnimationComplete: () -> Unit = {}
) {
    val reduceMotion = rememberReduceMotion()
    val pAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val pScale = remember { Animatable(if (reduceMotion) 1f else 0.84f) }
    val dotScale = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val innerSweep = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val outerSweep = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val breathScale = remember { Animatable(1f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            delay(360L)
            onAnimationComplete()
            return@LaunchedEffect
        }
        coroutineScope {
            launch { pAlpha.animateTo(1f, tween(280, easing = PayMeshMotion.EaseOut)) }
            launch { pScale.animateTo(1f, PayMeshMotion.settleSpring()) }
            launch {
                delay(120L)
                dotScale.animateTo(1f, PayMeshMotion.settleSpring())
            }
            launch {
                delay(180L)
                innerSweep.animateTo(1f, tween(340, easing = PayMeshMotion.EaseOut))
            }
            launch {
                delay(280L)
                outerSweep.animateTo(1f, tween(380, easing = PayMeshMotion.EaseOut))
            }
        }
        breathScale.animateTo(1.04f, tween(180, easing = PayMeshMotion.EaseOut))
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
        val s = this.size.minDimension / 108f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        // Offset so visual mass centers optically around the P + arcs
        val ox = (this.size.width - 108f * s) / 2f - 4f * s
        val oy = (this.size.height - 108f * s) / 2f

        val pPath = Path().apply {
            fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
            moveTo(ox + 26f * s, oy + 38f * s)
            cubicTo(ox + 26f * s, oy + 34.4f * s, ox + 28.9f * s, oy + 31.5f * s, ox + 32.5f * s, oy + 31.5f * s)
            lineTo(ox + 51.5f * s, oy + 31.5f * s)
            cubicTo(ox + 65.5f * s, oy + 31.5f * s, ox + 75.5f * s, oy + 41.2f * s, ox + 75.5f * s, oy + 54.4f * s)
            cubicTo(ox + 75.5f * s, oy + 67.6f * s, ox + 65.5f * s, oy + 76.8f * s, ox + 51.5f * s, oy + 76.8f * s)
            lineTo(ox + 39.2f * s, oy + 76.8f * s)
            lineTo(ox + 39.2f * s, oy + 91.5f * s)
            cubicTo(ox + 39.2f * s, oy + 93.7f * s, ox + 37.4f * s, oy + 95.5f * s, ox + 35.2f * s, oy + 95.5f * s)
            lineTo(ox + 30.0f * s, oy + 95.5f * s)
            cubicTo(ox + 27.8f * s, oy + 95.5f * s, ox + 26.0f * s, oy + 93.7f * s, ox + 26.0f * s, oy + 91.5f * s)
            close()
            // Inner counter hole
            moveTo(ox + 39.2f * s, oy + 43.2f * s)
            lineTo(ox + 39.2f * s, oy + 65.2f * s)
            lineTo(ox + 50.8f * s, oy + 65.2f * s)
            cubicTo(ox + 58.2f * s, oy + 65.2f * s, ox + 63.0f * s, oy + 60.8f * s, ox + 63.0f * s, oy + 54.2f * s)
            cubicTo(ox + 63.0f * s, oy + 47.6f * s, ox + 58.2f * s, oy + 43.2f * s, ox + 50.8f * s, oy + 43.2f * s)
            close()
        }

        // Bold geometric Amber P
        val ps = pScale.value
        if (pAlpha.value > 0.01f) {
            drawContext.canvas.save()
            drawContext.canvas.translate(center.x, center.y)
            drawContext.canvas.scale(ps, ps)
            drawContext.canvas.translate(-center.x, -center.y)
            drawPath(pPath, color = AmberPeach.copy(alpha = pAlpha.value.coerceIn(0f, 1f)))
            drawContext.canvas.restore()
        }

        // Center solid Peach dot inside P loop
        if (dotScale.value > 0.01f) {
            drawCircle(
                color = AmberPeachBright,
                radius = 7.4f * s * dotScale.value,
                center = Offset(ox + 50.2f * s, oy + 54.2f * s)
            )
        }

        // Inner wireless arc (#FAB888)
        if (innerSweep.value > 0.01f) {
            val rIn = 27.5f * s
            drawArc(
                color = AmberPeachBright,
                startAngle = -90f,
                sweepAngle = 92f * innerSweep.value,
                useCenter = false,
                topLeft = Offset(ox + 52f * s - rIn, oy + 54f * s - rIn),
                size = androidx.compose.ui.geometry.Size(rIn * 2f, rIn * 2f),
                style = Stroke(width = 6.8f * s, cap = StrokeCap.Round)
            )
        }

        // Outer wireless arc (#F7944A)
        if (outerSweep.value > 0.01f) {
            val rOut = 39.2f * s
            drawArc(
                color = AmberPeach,
                startAngle = -90f,
                sweepAngle = 92f * outerSweep.value,
                useCenter = false,
                topLeft = Offset(ox + 52f * s - rOut, oy + 54f * s - rOut),
                size = androidx.compose.ui.geometry.Size(rOut * 2f, rOut * 2f),
                style = Stroke(width = 6.8f * s, cap = StrokeCap.Round)
            )
        }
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
