package com.mousammohan.paymesh.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.ui.components.DarkBorderedCard
import com.mousammohan.paymesh.ui.components.iosPressScale
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.BentoCream
import com.mousammohan.paymesh.ui.theme.BentoInk
import com.mousammohan.paymesh.ui.theme.BentoLavender
import com.mousammohan.paymesh.ui.theme.BentoMint
import com.mousammohan.paymesh.ui.theme.BentoSky
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.JetBrainsMono
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary
import com.mousammohan.paymesh.ui.viewmodel.PayMeshUiState

/** Screen 27 (route 28): PayMesh Dark-Canvas Color-Block Bento Settings Hub (Stitch 1:1). */
@Composable
fun SettingsScreen(
    state: PayMeshUiState,
    onProfile: () -> Unit,
    onOpenBankSim: () -> Unit,
    onOpenLanguageAlerts: () -> Unit,
    onOpenSecurityPrivacy: () -> Unit,
    onOpenHelpAbout: () -> Unit,
    onOpenNotifications: () -> Unit,
    onReplayWelcomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        letterSpacing = (-0.7).sp,
                        color = TextPrimary
                    )
                )

                // Profile Bento Card
                DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        com.mousammohan.paymesh.ui.ProfileAvatar(54.dp, onProfile)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = settings.userName,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF221E1B),
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Text(
                                    text = (state.selectedAccount?.shortChipLabel ?: "SELECT BANK").uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        letterSpacing = 0.6.sp,
                                        color = TextPrimary
                                    ),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "Tap photo to change",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontSize = 11.5.sp,
                                    color = AmberPeach
                                )
                            )
                        }
                    }
                }

                // Asymmetric 2-Column Color-Block Bento Quick Tiles (Sky + Lavender matching Stitch 27)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SettingsBentoTile(
                        title = "Bank & network",
                        icon = Icons.Filled.AccountBalance,
                        backgroundColor = BentoSky,
                        onClick = onOpenBankSim,
                        testTag = "settings_nav_bank_sim",
                        modifier = Modifier.weight(1f)
                    )
                    SettingsBentoTile(
                        title = "Security & privacy",
                        icon = Icons.Filled.Shield,
                        backgroundColor = BentoLavender,
                        onClick = onOpenSecurityPrivacy,
                        testTag = "settings_nav_security",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Grouped Rounded List Rows with Colored Circular Icon Badges
                SettingsColoredRow(
                    icon = Icons.Filled.Language,
                    badgeColor = BentoMint,
                    title = "Bank messages",
                    subtitle = settings.confirmationMode.title,
                    onClick = onOpenLanguageAlerts,
                    testTag = "settings_nav_language"
                )
                SettingsColoredRow(
                    icon = Icons.Filled.Notifications,
                    badgeColor = AmberPeach,
                    title = "Notifications",
                    subtitle = if (state.unreadNotificationCount > 0) "${state.unreadNotificationCount} unread alerts" else "All caught up",
                    onClick = onOpenNotifications,
                    testTag = "settings_nav_notifications"
                )
                SettingsColoredRow(
                    icon = Icons.Filled.HelpOutline,
                    badgeColor = BentoCream,
                    title = "Help & about",
                    subtitle = "FAQs, troubleshooting · v1.0",
                    onClick = onOpenHelpAbout,
                    testTag = "settings_nav_help"
                )

                Spacer(modifier = Modifier.height(4.dp))

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    OutlinedButton(
                        onClick = onReplayWelcomeClick,
                        modifier = Modifier
                            .height(46.dp)
                            .testTag("replay_welcome_button"),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text(
                            text = "Replay welcome pages",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.sp,
                                color = TextPrimary
                            )
                        )
                    }
                }

                Text(
                    text = "PayMesh v1.0",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 0.4.sp
                    ),
                    color = TextMuted,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun SettingsBentoTile(
    title: String,
    icon: ImageVector,
    backgroundColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .height(126.dp)
            .iosPressScale(interactionSource, 0.96f)
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(16.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = BentoInk,
                    modifier = Modifier.size(22.dp)
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(BentoInk),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.NorthEast,
                        contentDescription = title,
                        tint = BentoCream,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = BentoInk
                ),
                maxLines = 2
            )
        }
    }
}

@Composable
private fun SettingsColoredRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .iosPressScale(interactionSource, 0.98f)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = BentoInk, modifier = Modifier.size(19.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = TextMuted
                        ),
                        maxLines = 1
                    )
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
