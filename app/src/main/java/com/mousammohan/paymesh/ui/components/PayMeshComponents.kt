package com.mousammohan.paymesh.ui.components
import androidx.compose.foundation.layout.offset
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.AmberPeachBright
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBg
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBorder
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.DotActive
import com.mousammohan.paymesh.ui.theme.DotEmpty
import com.mousammohan.paymesh.ui.theme.DotInactive
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.HairlineBorderStrong
import com.mousammohan.paymesh.ui.theme.HeroBurntAmber
import com.mousammohan.paymesh.ui.theme.HeroCardBorder
import com.mousammohan.paymesh.ui.theme.HeroCopperGlow
import com.mousammohan.paymesh.ui.theme.HeroEspresso
import com.mousammohan.paymesh.ui.theme.HeroTaupeSheen
import com.mousammohan.paymesh.ui.theme.InterFamily
import com.mousammohan.paymesh.ui.theme.MintPillBg
import com.mousammohan.paymesh.ui.theme.MintPillBorder
import com.mousammohan.paymesh.ui.theme.MintReady
import com.mousammohan.paymesh.ui.theme.ObsidianBg
import com.mousammohan.paymesh.ui.theme.PillSurfaceDark
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextOnAmber
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary
import com.mousammohan.paymesh.ui.theme.WaitingDotAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val ButtonGradStart = Color(0xFFFAB888)
val ButtonGradEnd = Color(0xFFF7944A)
val SunsetCopperGlow = Color(0xFF8C481E)
val SunsetTaupeGlow = Color(0xFF5D4635)

/** Crisp Apple-style press feedback (instant down, critically damped release). */
@Composable
fun Modifier.iosPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = if (pressed) {
            tween(durationMillis = 90, easing = PayMeshMotion.EaseOut)
        } else {
            PayMeshMotion.fluidSpring()
        },
        label = "applePressScale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Circular frosted dark back button matching Stitch 02–10 designs with 48.dp touch target. */
@Composable
fun PayMeshBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Back",
    testTag: String = "back_button"
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interactionSource,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .iosPressScale(interactionSource, 0.92f)
            .size(40.dp)
            .testTag(testTag),
        shape = CircleShape,
        color = Color(0x701A130E),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.16f),
                    HeroCardBorder.copy(alpha = 0.65f)
                )
            )
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = contentDescription,
                tint = TextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** Signature PayMesh Bento capsule CTA (56dp pill, Amber-Peach gradient, circular dark arrow badge). */
@Composable
fun PayMeshCapsuleButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showArrow: Boolean = true,
    testTag: String = "capsule_cta_button"
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(50)
    val bgBrush = if (enabled) {
        Brush.horizontalGradient(listOf(ButtonGradStart, ButtonGradEnd))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF1B1815), Color(0xFF1B1815)))
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .iosPressScale(interactionSource, 0.97f)
            .clip(shape)
            .background(bgBrush)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(start = 24.dp, end = if (showArrow) 10.dp else 24.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (showArrow) Arrangement.SpaceBetween else Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    letterSpacing = (-0.1).sp,
                    color = if (enabled) TextOnAmber else TextMuted
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (showArrow) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (enabled) Color(0xFF120E0B) else Color(0xFF24201C)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = label,
                        tint = if (enabled) Color(0xFFF6EFE7) else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/** Secondary Bento pill button with crisp 1dp hairline border. */
@Composable
fun PayMeshOutlinedPillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = TextPrimary,
    borderColor: Color = HairlineBorderStrong,
    backgroundColor: Color = CardSurface,
    height: Dp = 52.dp,
    testTag: String = "outlined_pill_button"
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .iosPressScale(interactionSource, 0.97f)
            .testTag(testTag),
        shape = RoundedCornerShape(50),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    color = textColor
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Crisp matte #050403 obsidian background (no muddy AI radial blobs). */
@Composable
fun PayMeshBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        content()
    }
}

@Composable
fun PayMeshLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    // Icon only: Bold Voice P mark — NO text, NO border, NO box, NO frame.
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension / 108f
        val ox = (this.size.width - 108f * s) / 2f - 4f * s
        val oy = (this.size.height - 108f * s) / 2f

        val pPath = androidx.compose.ui.graphics.Path().apply {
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
            moveTo(ox + 39.2f * s, oy + 43.2f * s)
            lineTo(ox + 39.2f * s, oy + 65.2f * s)
            lineTo(ox + 50.8f * s, oy + 65.2f * s)
            cubicTo(ox + 58.2f * s, oy + 65.2f * s, ox + 63.0f * s, oy + 60.8f * s, ox + 63.0f * s, oy + 54.2f * s)
            cubicTo(ox + 63.0f * s, oy + 47.6f * s, ox + 58.2f * s, oy + 43.2f * s, ox + 50.8f * s, oy + 43.2f * s)
            close()
        }
        drawPath(pPath, color = AmberPeach)
        drawCircle(
            color = AmberPeachBright,
            radius = 7.4f * s,
            center = Offset(ox + 50.2f * s, oy + 54.2f * s)
        )
        val rIn = 27.5f * s
        drawArc(
            color = AmberPeachBright,
            startAngle = -90f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = Offset(ox + 52f * s - rIn, oy + 54f * s - rIn),
            size = androidx.compose.ui.geometry.Size(rIn * 2f, rIn * 2f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6.8f * s, cap = StrokeCap.Round)
        )
        val rOut = 39.2f * s
        drawArc(
            color = AmberPeach,
            startAngle = -90f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = Offset(ox + 52f * s - rOut, oy + 54f * s - rOut),
            size = androidx.compose.ui.geometry.Size(rOut * 2f, rOut * 2f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6.8f * s, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun OfflineModeBadge(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = PillSurfaceDark.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(MintReady)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = TextPrimary.copy(alpha = 0.92f)
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun ReadyStatusPill(
    label: String = "Ready",
    isRefreshing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val dotColor by animateColorAsState(
        targetValue = if (isRefreshing) AmberPeach else MintReady,
        label = "readyDotColor"
    )
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (isRefreshing) BronzeBadgeBg.copy(alpha = 0.9f) else MintPillBg.copy(alpha = 0.85f),
        border = BorderStroke(
            1.dp,
            if (isRefreshing) AmberPeach.copy(alpha = 0.45f) else MintPillBorder.copy(alpha = 0.85f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = if (isRefreshing) "Syncing" else label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = dotColor
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun MonogramAvatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    filledAmber: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val baseModifier = modifier
        .let { if (onClick != null) it.minimumInteractiveComponentSize() else it }
        .size(size)
        .clip(CircleShape)
        .background(if (filledAmber) AmberPeach else BronzeBadgeBg)
        .border(
            width = if (filledAmber) 0.dp else 1.dp,
            color = if (filledAmber) Color.Transparent else BronzeBadgeBorder,
            shape = CircleShape
        )
        .let {
            if (onClick != null) {
                it.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = onClick
                )
            } else it
        }

    Box(modifier = baseModifier, contentAlignment = Alignment.Center) {
        Text(
            text = initials.take(2).uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 42.dp) 14.sp else 13.sp,
                color = if (filledAmber) TextOnAmber else AmberPeach.copy(alpha = 0.85f)
            )
        )
    }
}

@Composable
fun HeroBalanceCard(
    bankShortLabel: String,
    wholeAmount: String,
    decimalAmount: String,
    isMasked: Boolean,
    isRefreshing: Boolean,
    onAccountClick: () -> Unit,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFFCE4CF), Color(0xFFFAB888), Color(0xFFF7944A)),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 520f)
                )
            )
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Row: Dark Bank/SIM pill selector + dark LOCAL badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onAccountClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("account_switcher_pill"),
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF120E0B)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = bankShortLabel.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                letterSpacing = 0.4.sp,
                                color = Color(0xFFF6EFE7)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Switch account",
                            tint = Color(0xFFF6EFE7),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF120E0B)
                ) {
                    Text(
                        text = if (isRefreshing) "SYNCING" else "LOCAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFFF6EFE7)
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Recorded this week",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    letterSpacing = 0.sp,
                    color = Color(0xFF120E0B).copy(alpha = 0.78f)
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = if (isMasked) "₹•••" else wholeAmount,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        letterSpacing = (-1.1).sp,
                        fontFeatureSettings = "tnum",
                        color = Color(0xFF120E0B)
                    ),
                    maxLines = 1
                )

                Surface(
                    onClick = onRefreshClick,
                    enabled = !isRefreshing,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("refresh_balance_button"),
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF120E0B)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color(0xFFF6EFE7),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Check balance",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = InterFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    letterSpacing = 0.sp,
                                    color = Color(0xFFF6EFE7)
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DarkBorderedCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    backgroundColor: Color = CardSurface,
    borderColor: Color = HairlineBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .let { if (onClick != null) it.iosPressScale(interactionSource, 0.985f) else it }
            .clip(shape)
            .let {
                if (onClick != null) {
                    it.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClick()
                        }
                    )
                } else it
            },
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        content()
    }
}

@Composable
fun DotMatrixWeeklyChart(
    dayDotCounts: List<Int>,
    peakDayIndex: Int,
    modifier: Modifier = Modifier,
    dotSize: Dp = 6.dp,
    dotSpacing: Dp = 5.dp,
    maxDots: Int = 5,
    dayLabels: List<String>? = null,
    selectedDayIndex: Int? = null,
    onDayClick: ((Int) -> Unit)? = null
) {
    val activeIdx = selectedDayIndex ?: peakDayIndex
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        dayDotCounts.forEachIndexed { index, rawCount ->
            val count = rawCount.coerceIn(0, maxDots)
            val isHighlighted = index == activeIdx
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .let {
                        if (onDayClick != null) {
                            it
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onDayClick(index) }
                                .padding(vertical = 4.dp)
                        } else it
                    }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(dotSpacing, Alignment.Bottom)
                ) {
                    for (dot in maxDots downTo 1) {
                        val visible = dot <= count
                        Box(
                            modifier = Modifier
                                .size(dotSize)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        !visible -> Color.Transparent
                                        isHighlighted -> DotActive
                                        else -> DotInactive
                                    }
                                )
                        )
                    }
                }
                if (dayLabels != null && index < dayLabels.size) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = dayLabels[index],
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFamily,
                            fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 11.5.sp,
                            color = if (isHighlighted) AmberPeach else TextMuted
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun PulsingAmberDot(
    modifier: Modifier = Modifier,
    size: Dp = 9.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waitingPulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(WaitingDotAmber.copy(alpha = alpha))
    )
}

enum class PayMeshTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    RECEIVE("receive", "Receive", Icons.Filled.QrCode2, Icons.Outlined.QrCode2),
    ACTIVITY("history", "Activity", Icons.Filled.History, Icons.Outlined.History),
    PROFILE("settings", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun FloatingBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onScanQrClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val scanInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(36.dp),
                color = Color(0xFF141210),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {}
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomNavItem(
                    tab = PayMeshTab.HOME,
                    selected = currentRoute == PayMeshTab.HOME.route,
                    onClick = { onNavigate(PayMeshTab.HOME.route) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    tab = PayMeshTab.RECEIVE,
                    selected = currentRoute == PayMeshTab.RECEIVE.route,
                    onClick = { onNavigate(PayMeshTab.RECEIVE.route) },
                    modifier = Modifier.weight(1f)
                )

                // Dead-center raised circular Amber PayMesh QR Scan FAB.
                Box(
                    modifier = Modifier
                        .offset(y = (-12).dp)
                        .iosPressScale(scanInteraction, 0.92f)
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AmberPeach)
                        .clickable(
                            interactionSource = scanInteraction,
                            indication = ripple(bounded = true),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onScanQrClick()
                            }
                        )
                        .semantics { contentDescription = "Scan PayMesh QR" }
                        .testTag("nav_scan_qr_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = "Scan QR",
                        tint = Color(0xFF120E0B),
                        modifier = Modifier.size(25.dp)
                    )
                }

                BottomNavItem(
                    tab = PayMeshTab.ACTIVITY,
                    selected = currentRoute == PayMeshTab.ACTIVITY.route,
                    onClick = { onNavigate(PayMeshTab.ACTIVITY.route) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    tab = PayMeshTab.PROFILE,
                    selected = currentRoute == PayMeshTab.PROFILE.route,
                    onClick = { onNavigate(PayMeshTab.PROFILE.route) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: PayMeshTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val contentColor by animateColorAsState(
        targetValue = if (selected) AmberPeach else TextMuted,
        animationSpec = tween(durationMillis = 160, easing = PayMeshMotion.EaseOut),
        label = "navItemColor"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = PayMeshMotion.fluidSpring(),
        label = "navIconScale"
    )

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .iosPressScale(interactionSource, 0.93f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 26.dp),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(vertical = 6.dp)
            .testTag("nav_${tab.route}_tab"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
            tint = contentColor,
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = InterFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.5.sp,
                letterSpacing = 0.sp,
                color = contentColor
            ),
            maxLines = 1
        )
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(BronzeBadgeBg)
                .border(1.dp, BronzeBadgeBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = AmberPeach,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
    }
}

@Composable
fun SectionDotLegend(
    label: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

/**
 * Rounded vertical bar chart matching Stitch 08 (striped Amber peak on dark card)
 * and Stitch 24 (solid black peak with floating amount pill on Amber card).
 */
@Composable
fun BentoWeeklyBarChart(
    dayValues: List<Long>,
    dayLabels: List<String>,
    peakDayIndex: Int,
    onAmberCard: Boolean,
    modifier: Modifier = Modifier,
    selectedDayIndex: Int? = null,
    peakPillText: String? = null,
    onDayClick: ((Int) -> Unit)? = null
) {
    val activeIdx = selectedDayIndex ?: peakDayIndex
    val maxVal = (dayValues.maxOrNull() ?: 1L).coerceAtLeast(1L)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(if (peakPillText != null) 136.dp else 98.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        dayValues.forEachIndexed { index, raw ->
            val ratio = (raw.toFloat() / maxVal.toFloat()).coerceIn(0.18f, 1f)
            val isPeak = index == activeIdx
            Column(
                modifier = Modifier
                    .weight(1f)
                    .let {
                        if (onDayClick != null) {
                            it
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onDayClick(index) }
                        } else it
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (isPeak && peakPillText != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF120E0B)
                    ) {
                        Text(
                            text = peakPillText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = Color(0xFFF6EFE7),
                                letterSpacing = 0.sp
                            ),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                }
                val barHeight = (if (onAmberCard) 76f else 66f) * ratio
                val barColor = when {
                    onAmberCard && isPeak -> Color(0xFF120E0B)
                    onAmberCard -> Color(0xFFFCE4CF).copy(alpha = 0.65f)
                    isPeak -> AmberPeach
                    else -> Color(0xFF24201C)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barHeight.dp)
                        .clip(RoundedCornerShape(if (onAmberCard) 12.dp else 10.dp))
                        .background(barColor)
                ) {
                    if (!onAmberCard && isPeak) {
                        // Crisp diagonal stripe accent matching Stitch 08 peak bar
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val step = 10.dp.toPx()
                            var x = -size.height
                            while (x < size.width + size.height) {
                                drawLine(
                                    color = Color(0xFFFCE4CF).copy(alpha = 0.45f),
                                    start = Offset(x, size.height),
                                    end = Offset(x + size.height, 0f),
                                    strokeWidth = 3.dp.toPx()
                                )
                                x += step
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = dayLabels.getOrElse(index) { "" }.take(1),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFamily,
                        fontWeight = if (isPeak) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp,
                        letterSpacing = 0.sp,
                        color = when {
                            onAmberCard -> Color(0xFF120E0B).copy(alpha = if (isPeak) 1f else 0.72f)
                            isPeak -> AmberPeach
                            else -> TextMuted
                        }
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Suppress("unused")
private val unusedDotEmpty = DotEmpty
