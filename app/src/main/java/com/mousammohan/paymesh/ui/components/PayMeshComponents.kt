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

/** Soft iOS-like spring press scale animation driven by interaction source. */
@Composable
fun Modifier.iosPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.965f
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "iosPressScale"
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

/** Signature peach-amber gradient capsule button with circular black arrow badge. */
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .iosPressScale(interactionSource, 0.97f)
            .shadow(
                elevation = if (enabled) 16.dp else 0.dp,
                shape = RoundedCornerShape(50),
                ambientColor = AmberPeach.copy(alpha = 0.35f),
                spotColor = AmberPeach.copy(alpha = 0.3f)
            )
            .clip(RoundedCornerShape(50))
            .background(
                brush = Brush.horizontalGradient(
                    colors = if (enabled) {
                        listOf(ButtonGradStart, ButtonGradEnd)
                    } else {
                        listOf(Color(0xFF3E3026), Color(0xFF35281F))
                    }
                )
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(start = 26.dp, end = if (showArrow) 9.dp else 26.dp)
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
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.5.sp,
                    color = if (enabled) TextOnAmber else TextMuted
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (showArrow) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (enabled) Color(0xFF0A0705) else Color(0xFF1E1712)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = label,
                        tint = if (enabled) AmberPeach else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/** Secondary frosted dark pill button for paired dual CTAs (e.g. "It isn't working"). */
@Composable
fun PayMeshOutlinedPillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = TextPrimary,
    borderColor: Color = HairlineBorderStrong,
    backgroundColor: Color = Color(0x99120D09),
    height: Dp = 56.dp,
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
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp,
                    color = textColor
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Shared blurred black/orange sunset ambient gradient backdrop across PayMesh. */
@Composable
fun PayMeshBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .drawBehind {
                // Warm copper/orange sunset sweep from bottom-left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SunsetCopperGlow.copy(alpha = 0.42f),
                            HeroBurntAmber.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.28f, size.height * 0.88f),
                        radius = size.width * 1.1f
                    ),
                    radius = size.width * 1.1f,
                    center = Offset(size.width * 0.28f, size.height * 0.88f)
                )
                // Soft warm ambient glow at top-right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SunsetTaupeGlow.copy(alpha = 0.34f),
                            HeroCopperGlow.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.14f),
                        radius = size.width * 0.78f
                    ),
                    radius = size.width * 0.78f,
                    center = Offset(size.width * 0.92f, size.height * 0.14f)
                )
                // Deep obsidian vignette upper-left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.65f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.08f, size.height * 0.12f),
                        radius = size.width * 0.62f
                    ),
                    radius = size.width * 0.62f,
                    center = Offset(size.width * 0.08f, size.height * 0.12f)
                )
            }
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
    val cardShape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(HeroEspresso)
            .drawBehind {
                // Warm copper/amber bloom from bottom-left behind the balance figure
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            HeroCopperGlow.copy(alpha = 0.72f),
                            HeroBurntAmber.copy(alpha = 0.42f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.24f, size.height * 0.86f),
                        radius = size.width * 0.62f
                    ),
                    radius = size.width * 0.62f,
                    center = Offset(size.width * 0.24f, size.height * 0.86f)
                )
                // Dusty taupe metallic sheen from top-right behind Ready pill
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            HeroTaupeSheen.copy(alpha = 0.62f),
                            HeroTaupeSheen.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.08f),
                        radius = size.width * 0.56f
                    ),
                    radius = size.width * 0.56f,
                    center = Offset(size.width * 0.88f, size.height * 0.08f)
                )
                // Soft dark vignette on right edge for crisp Refresh button legibility
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            ObsidianBg.copy(alpha = 0.28f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        HeroCardBorder.copy(alpha = 0.9f),
                        HeroTaupeSheen.copy(alpha = 0.65f),
                        HeroCopperGlow.copy(alpha = 0.5f)
                    )
                ),
                shape = cardShape
            )
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Row: Account/SIM Pill + Ready Status Pill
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
                    color = ObsidianBg.copy(alpha = 0.52f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.13f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = "Selected bank account",
                            tint = AmberPeach,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = bankShortLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = TextPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Switch account",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                ReadyStatusPill(
                    label = "Local",
                    isRefreshing = isRefreshing
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Recorded this week",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextSecondary.copy(alpha = 0.92f),
                    fontSize = 13.5.sp
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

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
                            letterSpacing = (-1.2).sp,
                            color = TextPrimary
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = if (isMasked) ".••" else decimalAmount,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = TextMuted.copy(alpha = 0.95f)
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
                    shape = RoundedCornerShape(50),
                    color = ObsidianBg.copy(alpha = 0.52f),
                    border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.35f))
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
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
                                text = "Bank",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = AmberPeach,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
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
    cornerRadius: Dp = 26.dp,
    backgroundColor: Color = CardSurface.copy(alpha = 0.86f),
    borderColor: Color = HairlineBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .let { if (onClick != null) it.iosPressScale(interactionSource, 0.98f) else it }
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
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.11f),
                    borderColor.copy(alpha = 0.9f),
                    borderColor.copy(alpha = 0.45f)
                )
            )
        )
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
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(36.dp),
                color = Color(0xF0120D0A),
                border = BorderStroke(1.dp, HairlineBorderStrong),
                shadowElevation = 18.dp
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

                // Prominent Center Amber QR FAB inside capsule pill with spring press & glow
                Box(
                    modifier = Modifier
                        .offset(y = (-13).dp).iosPressScale(scanInteraction, 0.91f)
                        .shadow(
                            elevation = 12.dp,
                            shape = CircleShape,
                            ambientColor = AmberPeach.copy(alpha = 0.5f),
                            spotColor = AmberPeach.copy(alpha = 0.5f)
                        )
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(ButtonGradStart, AmberPeach)
                            )
                        )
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
        label = "navItemColor"
    )
    val iconSize by animateDpAsState(
        targetValue = if (selected) 23.dp else 21.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navIconSize"
    )

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .iosPressScale(interactionSource, 0.92f)
            .clip(RoundedCornerShape(20.dp))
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
            modifier = Modifier.size(iconSize)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = InterFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 11.sp,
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
