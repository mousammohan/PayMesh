package com.mousammohan.paymesh.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.ui.components.PayMeshBackButton
import com.mousammohan.paymesh.ui.components.PayMeshCapsuleButton
import com.mousammohan.paymesh.ui.components.PayMeshLogoMark
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBg
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBorder
import com.mousammohan.paymesh.ui.theme.CardSurfaceInset
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.HairlineBorderStrong
import com.mousammohan.paymesh.ui.theme.InterFamily
import com.mousammohan.paymesh.ui.theme.JetBrainsMono
import com.mousammohan.paymesh.ui.theme.MintPillBg
import com.mousammohan.paymesh.ui.theme.MintPillBorder
import com.mousammohan.paymesh.ui.theme.MintReady
import com.mousammohan.paymesh.ui.theme.ObsidianBg
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextOnAmber
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary
import com.mousammohan.paymesh.ui.viewmodel.PayMeshUiState
import kotlinx.coroutines.launch

private val WarmAmberHeadline = Color(0xFFEA8E4C)
private val ButtonGradStart = Color(0xFFF9BF8F)
private val ButtonGradEnd = Color(0xFFF39754)
private val DotCream = Color(0xFFF0E4DA)
private val CardMeshBorder = Color(0xFF564234)
private val CardDotColor = Color(0x22C8A58C)
private val BottomCopperGlow = Color(0xFF8C481E)
private val TopRightWarmGlow = Color(0xFF5D4635)

@Composable
fun OnboardingScreen(
    state: PayMeshUiState,
    onComplete: (userName: String, selectedAccountId: Long?) -> Unit,
    modifier: Modifier = Modifier
) {

    val pageCount = 5
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val isLastPage = currentPage == pageCount - 1

    val footerTag = when (currentPage) {
        0 -> "NO DATA · NO WIFI"
        1 -> "10+ BANKS"
        2 -> "QR · PHONE · UPI ID"
        3 -> "FAST · SIMPLE"
        else -> "READY TO SETUP"
    }

    Box(
        modifier = modifier
            .testTag("screen_0" + (currentPage + 1))
            .fillMaxSize()
            .background(ObsidianBg)
            .drawBehind {
                // Signature warm copper sweep from lower center-left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BottomCopperGlow.copy(alpha = 0.58f),
                            BottomCopperGlow.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.36f, size.height * 0.86f),
                        radius = size.width * 1.15f
                    ),
                    radius = size.width * 1.15f,
                    center = Offset(size.width * 0.36f, size.height * 0.86f)
                )
                // Soft warm ambient glow at top-right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            TopRightWarmGlow.copy(alpha = 0.42f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.14f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.92f, size.height * 0.14f)
                )
                // Deep dark upper-left vignette
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.72f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.08f, size.height * 0.16f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.08f, size.height * 0.16f)
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // 1. Top Navigation Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (currentPage == 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PayMeshLogoMark(size = 38.dp)
                        Text(
                            text = "PayMesh",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = TextPrimary
                            )
                        )
                    }
                } else {
                    PayMeshBackButton(
                        onClick = { scope.launch { pagerState.animateScrollToPage(currentPage - 1) } },
                        contentDescription = "Previous page",
                        testTag = "onboarding_back_button"
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${(currentPage + 1).toString().padStart(2, '0')}  /  05",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontSize = 12.5.sp,
                            color = TextSecondary.copy(alpha = 0.85f)
                        )
                    )
                    if (!isLastPage) {
                        Surface(
                            onClick = {
                                onComplete(state.settings.userName, state.selectedAccount?.id)
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("onboarding_skip_button"),
                            shape = RoundedCornerShape(50),
                            color = Color(0x881A1410),
                            border = BorderStroke(1.dp, CardMeshBorder.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = "Skip",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = InterFamily,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary,
                                    fontSize = 12.5.sp
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // 2. Swipeable Welcome Pager Content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.Center
                    ) {
                        when (page) {
                            0 -> Page01WelcomeZeroData()
                            1 -> Page02BankAndSim()
                            2 -> Page03QrAndContact()
                            3 -> Page04AutoRoute()
                            4 -> Page05SecurityVault()
                        }
                    }
                }
            }

            // 3. Indicator Dots + Right Meta Tag
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pageCount) { index ->
                        val active = index == currentPage
                        val width by animateDpAsState(
                            targetValue = if (active) 30.dp else 7.dp,
                            animationSpec = spring(),
                            label = "welcomeDotWidth"
                        )
                        val color by animateColorAsState(
                            targetValue = if (active) AmberPeach else Color(0xFF6B5B4E),
                            label = "welcomeDotColor"
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(width)
                                .clip(RoundedCornerShape(50))
                                .background(color)
                        )
                    }
                }

                Text(
                    text = footerTag,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.8.sp,
                        color = TextPrimary.copy(alpha = 0.78f)
                    )
                )
            }

            // 4. Full-Width Signature Amber Gradient Pill Button with Black Arrow Circle
            PayMeshCapsuleButton(
                label = if (isLastPage) "Get started" else "Next",
                onClick = {
                    if (isLastPage) {
                        onComplete(state.settings.userName, state.selectedAccount?.id)
                    } else {
                        scope.launch { pagerState.animateScrollToPage(currentPage + 1) }
                    }
                },
                testTag = "onboarding_next_button"
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun DotMatrixHeroCard(
    badgeText: String,
    rightMeta: String,
    badgeColor: Color = AmberPeach,
    showGreenDot: Boolean = false,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1D1510),
                        Color(0xFF332014),
                        Color(0xFF422716)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 700f)
                )
            )
            .drawBehind {
                // Fine repeating dot-matrix background texture matching designs 01-05
                val step = 12.dp.toPx()
                val radius = 1.15.dp.toPx()
                var y = step / 2f
                while (y < size.height) {
                    var x = step / 2f
                    while (x < size.width) {
                        drawCircle(
                            color = CardDotColor,
                            radius = radius,
                            center = Offset(x, y)
                        )
                        x += step
                    }
                    y += step
                }
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        CardMeshBorder.copy(alpha = 0.7f),
                        CardMeshBorder.copy(alpha = 0.95f),
                        Color(0xFF7B573C).copy(alpha = 0.6f)
                    )
                ),
                shape = shape
            )
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xAA0C0907),
                    border = BorderStroke(
                        1.dp,
                        if (showGreenDot) MintPillBorder.copy(alpha = 0.8f) else CardMeshBorder.copy(alpha = 0.8f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        if (showGreenDot) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MintReady)
                            )
                        }
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp,
                                letterSpacing = 0.7.sp,
                                color = badgeColor
                            ),
                            maxLines = 1
                        )
                    }
                }
                Text(
                    text = rightMeta,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        letterSpacing = 0.7.sp,
                        color = TextSecondary.copy(alpha = 0.85f)
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(22.dp))
            content()
        }
    }
}

@Composable
private fun TwoToneHeadline(
    firstLine: String,
    secondLine: String,
    subtitle: String
) {
    Spacer(modifier = Modifier.height(28.dp))
    Text(
        text = firstLine,
        style = MaterialTheme.typography.displayLarge.copy(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 37.sp,
            lineHeight = 42.sp,
            letterSpacing = (-0.9).sp,
            color = TextPrimary
        )
    )
    Text(
        text = secondLine,
        style = MaterialTheme.typography.displayLarge.copy(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 37.sp,
            lineHeight = 42.sp,
            letterSpacing = (-0.9).sp,
            color = WarmAmberHeadline
        )
    )
    Spacer(modifier = Modifier.height(14.dp))
    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = InterFamily,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = TextSecondary.copy(alpha = 0.92f)
        )
    )
}

/* ── PAGE 01: Pay without internet. ──────────────────────────────────────────── */

@Composable
private fun Page01WelcomeZeroData() {
    val infinite = rememberInfiniteTransition(label = "signalPulse")
    val pulsePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulsePhase"
    )

    DotMatrixHeroCard(
        badgeText = "ZERO DATA NEEDED",
        rightMeta = "MOBILE SIGNAL",
        badgeColor = TextPrimary,
        showGreenDot = true
    ) {
        // Dotted "0" + 5-column ascending orange signal bars
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(
                modifier = Modifier
                    .width(214.dp)
                    .height(106.dp)
            ) {
                val r = 4.2.dp.toPx()
                val gap = 13.5.dp.toPx()

                // Dotted "0" glyph (5 columns x 7 rows rounded oval outline)
                val zeroDots = listOf(
                    1 to 0, 2 to 0, 3 to 0,
                    0 to 1, 4 to 1,
                    0 to 2, 4 to 2,
                    0 to 3, 4 to 3,
                    0 to 4, 4 to 4,
                    0 to 5, 4 to 5,
                    1 to 6, 2 to 6, 3 to 6
                )
                zeroDots.forEach { (col, row) ->
                    drawCircle(
                        color = DotCream,
                        radius = r,
                        center = Offset(col * gap + 10.dp.toPx(), row * gap + 10.dp.toPx())
                    )
                }

                // Ascending 5-column orange signal dots (2, 3, 4, 5, 6 dots)
                val signalHeights = listOf(2, 3, 4, 5, 6)
                val startX = 116.dp.toPx()
                val baseY = 6 * gap + 10.dp.toPx()
                signalHeights.forEachIndexed { colIdx, count ->
                    val alpha = if (colIdx == 4) 0.72f + 0.28f * pulsePhase else 1f
                    for (dot in 0 until count) {
                        drawCircle(
                            color = WarmAmberHeadline.copy(alpha = alpha),
                            radius = r,
                            center = Offset(startX + colIdx * (gap + 3.dp.toPx()), baseY - dot * gap)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Works even when mobile data is off",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            )
            MiniSignalBars(color = WarmAmberHeadline)
        }
    }

    TwoToneHeadline(
        firstLine = "Pay without",
        secondLine = "internet.",
        subtitle = "Send UPI payments anywhere using only your mobile signal."
    )
}

@Composable
private fun MiniSignalBars(color: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(5.dp, 8.dp, 12.dp, 16.dp).forEach { h ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

/* ── PAGE 02: Choose bank and carrier. ───────────────────────────────────────────── */

@Composable
private fun Page02BankAndSim() {
    DotMatrixHeroCard(
        badgeText = "ONE-TIME LINK",
        rightMeta = "NETWORK + BANK"
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Bank card row
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardSurfaceInset.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconTileBox(icon = Icons.Outlined.AccountBalance, size = 44.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your bank",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlusJakartaSans)
                        )
                        Text(
                            text = "Select bank",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMono,
                                color = TextSecondary
                            )
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MintPillBg,
                        border = BorderStroke(1.dp, MintPillBorder)
                    ) {
                        Text(
                            text = "Setup",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MintReady,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Connector exchange circle
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(BronzeBadgeBg)
                    .border(1.dp, AmberPeach.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.SwapHoriz,
                    contentDescription = null,
                    tint = AmberPeach,
                    modifier = Modifier.size(18.dp)
                )
            }

            // SIM card row
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardSurfaceInset.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconTileBox(icon = Icons.Outlined.SimCard, size = 44.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your carrier",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlusJakartaSans)
                        )
                        Text(
                            text = "Registered mobile number",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Network",
                        tint = AmberPeach,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }

    TwoToneHeadline(
        firstLine = "Choose bank",
        secondLine = "and carrier.",
        subtitle = "Pick your bank and the mobile network registered with it."
    )
}

/* ── PAGE 03: Scan QR or pay contact. ────────────────────────────────────────── */

@Composable
private fun Page03QrAndContact() {
    DotMatrixHeroCard(
        badgeText = "TWO WAYS TO PAY",
        rightMeta = "OFFLINE UPI"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Scan QR mini card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardSurfaceInset.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.55f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
                    ) {
                        IconTileBox(icon = Icons.Outlined.QrCode2, size = 46.dp, borderTint = AmberPeach.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Scan QR",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlusJakartaSans)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "UPI shop code",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                }

                // Pay contact mini card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardSurfaceInset.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.55f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
                    ) {
                        IconTileBox(icon = Icons.Outlined.PersonOutline, size = 46.dp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Pay contact",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlusJakartaSans)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Number or UPI ID",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                }
            }

            // Merchant sample bar
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardSurfaceInset.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.9f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Check recipient",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                    Text(
                        text = "Review",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            color = AmberPeach
                        )
                    )
                }
            }
        }
    }

    TwoToneHeadline(
        firstLine = "Scan QR or",
        secondLine = "pay contact.",
        subtitle = "Scan a UPI QR or pick a phone number or UPI ID."
    )
}

/* ── PAGE 04: One tap to continue. ───────────────────────────────────────────── */

@Composable
private fun Page04AutoRoute() {
    DotMatrixHeroCard(
        badgeText = "BANK GUIDE",
        rightMeta = "BANK SESSION"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            StepRowCard(
                stepNumber = "1",
                circleBg = BronzeBadgeBg,
                circleTextColor = AmberPeach,
                title = "Enter amount",
                trailing = {
                    Text(
                        text = "₹",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                }
            )
            StepRowCard(
                stepNumber = "2",
                circleBg = AmberPeach,
                circleTextColor = TextOnAmber,
                title = "Check payment details",
                trailing = {
                    Text(
                        text = "BANK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            color = AmberPeach,
                            letterSpacing = 0.8.sp
                        )
                    )
                }
            )
            StepRowCard(
                stepNumber = "3",
                circleBg = MintPillBg,
                circleTextColor = MintReady,
                title = "PIN only with your bank",
                trailing = {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Protected",
                        tint = MintReady,
                        modifier = Modifier.size(22.dp)
                    )
                }
            )
        }
    }

    TwoToneHeadline(
        firstLine = "One tap to",
        secondLine = "continue.",
        subtitle = "Use your registered number. Check the bank prompt before approving."
    )
}

@Composable
private fun StepRowCard(
    stepNumber: String,
    circleBg: Color,
    circleTextColor: Color,
    title: String,
    trailing: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurfaceInset.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(circleBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        color = circleTextColor
                    )
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = InterFamily,
                    color = TextPrimary,
                    fontSize = 14.5.sp
                ),
                modifier = Modifier.weight(1f)
            )
            trailing()
        }
    }
}

/* ── PAGE 05: Your PIN stays with your bank. ─────────────────────────────────── */

@Composable
private fun Page05SecurityVault() {
    val infinite = rememberInfiniteTransition(label = "vaultPulse")
    val ringScale by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringScale"
    )

    DotMatrixHeroCard(
        badgeText = "BANK PROTECTED",
        rightMeta = "PIN SAFETY",
        badgeColor = MintReady,
        showGreenDot = true
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Concentric mint shield rings
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .drawBehind {
                        drawCircle(
                            color = MintReady.copy(alpha = 0.25f),
                            radius = size.minDimension * 0.5f * ringScale,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Color(0x552E5D43))
                        .border(1.dp, MintReady.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = "Bank protected",
                        tint = MintReady,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 6 crisp off-white PIN dots
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(6) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(DotCream)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PayMesh never sees or stores your PIN",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                )
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = "Encrypted",
                    tint = MintReady,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

    TwoToneHeadline(
        firstLine = "Your PIN stays",
        secondLine = "with your bank.",
        subtitle = "Check the payee name carefully before entering your UPI PIN."
    )
}

@Composable
private fun IconTileBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    size: Dp,
    borderTint: Color = BronzeBadgeBorder
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(BronzeBadgeBg)
            .border(1.dp, borderTint, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AmberPeach,
            modifier = Modifier.size(size * 0.48f)
        )
    }
}
