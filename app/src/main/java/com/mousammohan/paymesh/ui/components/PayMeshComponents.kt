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
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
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

/** Flat matte primary CTA button (#F7944A solid, zero glow halo, crisp press feedback). */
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
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .iosPressScale(interactionSource, 0.97f)
            .clip(shape)
            .background(if (enabled) AmberPeach else Color(0xFF28201A))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(start = 20.dp, end = if (showArrow) 10.dp else 20.dp)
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
                    fontSize = 15.sp,
                    letterSpacing = 0.1.sp,
                    color = if (enabled) TextOnAmber else TextMuted
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (showArrow) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (enabled) ObsidianBg else Color(0xFF1A1410)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = label,
                        tint = if (enabled) AmberPeach else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/** Secondary flat matte dark button with crisp 1dp hairline border. */
@Composable
fun PayMeshOutlinedPillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = TextPrimary,
    borderColor: Color = HairlineBorderStrong,
    backgroundColor: Color = CardSurface,
    height: Dp = 50.dp,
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
        shape = RoundedCornerShape(14.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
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
    size: Dp = 38.dp
) {
    // Icon only: exact 6-node PayMesh mesh mark, no border, no box, no frame.
    Canvas(modifier = modifier.size(size)) {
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
        // Subtle hex perimeter segments for the exact mesh silhouette
        for (i in 0 until 6) {
            val next = nodes[(i + 1) % 6]
            val mid = Offset(
                (nodes[i].x + next.x) * 0.5f,
                (nodes[i].y + next.y) * 0.5f
            )
            // Pull midpoint slightly inward toward center for the signature hex-star shape
            val innerMid = Offset(
                mid.x + (cx - mid.x) * 0.24f,
                mid.y + (cy - mid.y) * 0.24f
            )
            drawLine(
                color = AmberPeach,
                start = nodes[i],
                end = innerMid,
                strokeWidth = webW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = AmberPeach,
                start = innerMid,
                end = next,
                strokeWidth = webW,
                cap = StrokeCap.Round
            )
        }
        // Six spokes from hub to outer nodes
        nodes.forEachIndexed { idx, pt ->
            drawLine(
                color = AmberPeach,
                start = center,
                end = pt,
                strokeWidth = spokeW,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = if (idx == 1 || idx == 4) Color(0xFFFAB888) else AmberPeach,
                radius = nodeR,
                center = pt
            )
        }
        // Solid center hub
        drawCircle(
            color = AmberPeach,
            radius = nodeR * 1.48f,
            center = center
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
    val cardShape = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = cardShape,
        color = CardSurface,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            // Top Row: Bank/SIM Selector + LOCAL badge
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
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianBg,
                    border = BorderStroke(1.dp, HairlineBorderStrong)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = "Selected bank account",
                            tint = AmberPeach,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = bankShortLabel.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                color = TextPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Switch account",
                            tint = TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                ReadyStatusPill(
                    label = "LOCAL",
                    isRefreshing = isRefreshing
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "RECORDED THIS WEEK",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.0.sp,
                    color = TextMuted
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = if (isMasked) "₹••,•••" else wholeAmount,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            letterSpacing = (-1.0).sp,
                            fontFeatureSettings = "tnum",
                            color = TextPrimary
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = if (isMasked) ".••" else decimalAmount,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 19.sp,
                            fontFeatureSettings = "tnum",
                            color = TextMuted
                        ),
                        modifier = Modifier.padding(bottom = 4.dp, start = 1.dp),
                        maxLines = 1
                    )
                }

                Surface(
                    onClick = onRefreshClick,
                    enabled = !isRefreshing,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("refresh_balance_button"),
                    shape = RoundedCornerShape(10.dp),
                    color = BronzeBadgeBg,
                    border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.5f))
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = AmberPeach,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "CHECK BALANCE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSans,
                                    color = AmberPeach,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.7.sp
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
    cornerRadius: Dp = 16.dp,
    backgroundColor: Color = CardSurface,
    borderColor: Color = HairlineBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.coerceAtMost(18.dp))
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
    HISTORY("history", "History", Icons.Filled.History, Icons.Outlined.History),

    SETTINGS("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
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
            modifier = Modifier.fillMaxWidth().height(68.dp)
        ) {
            // Draw the pill behind the row so it never clips the raised scanner.
            // Translucent Apple-style dark chrome with crisp top specular hairline
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xE00C0907),
                border = BorderStroke(
                    width = 0.85.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.16f),
                            HairlineBorder
                        )
                    )
                )
            ) {}
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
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
                    tab = PayMeshTab.HISTORY,
                    selected = currentRoute == PayMeshTab.HISTORY.route,
                    onClick = { onNavigate(PayMeshTab.HISTORY.route) },
                    modifier = Modifier.weight(1f)
                )

                // Solid flat amber QR action (zero halo glow)
                Box(
                    modifier = Modifier
                        .offset(y = (-10).dp).iosPressScale(scanInteraction, 0.93f)
                        .size(52.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(AmberPeach)
                        .clickable(
                            interactionSource = scanInteraction,
                            indication = ripple(bounded = true),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onScanQrClick()
                            }
                        )
                        .semantics { contentDescription = "Scan QR to pay" }
                        .testTag("nav_scan_qr_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = "Scan QR",
                        tint = TextOnAmber,
                        modifier = Modifier.size(24.dp)
                    )
                }


                BottomNavItem(
                    tab = PayMeshTab.SETTINGS,
                    selected = currentRoute == PayMeshTab.SETTINGS.route,
                    onClick = { onNavigate(PayMeshTab.SETTINGS.route) },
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
        animationSpec = tween(durationMillis = 180, easing = PayMeshMotion.EaseOut),
        label = "navItemColor"
    )
    val pillAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = PayMeshMotion.fluidSpring(),
        label = "navPillAlpha"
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
            .clip(RoundedCornerShape(12.dp))
            .background(AmberPeach.copy(alpha = 0.12f * pillAlpha))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 28.dp),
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
                .size(21.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = tab.label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = InterFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 10.sp,
                letterSpacing = 0.7.sp,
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

@Suppress("unused")
private val unusedDotEmpty = DotEmpty
