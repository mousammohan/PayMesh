package com.mousammohan.paymesh.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.domain.PayMeshIdentity
import com.mousammohan.paymesh.domain.Rails
import com.mousammohan.paymesh.qr.QrEncoder
import com.mousammohan.paymesh.ui.components.DarkBorderedCard
import com.mousammohan.paymesh.ui.components.PayMeshCapsuleButton
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.BentoCream
import com.mousammohan.paymesh.ui.theme.BentoInk
import com.mousammohan.paymesh.ui.theme.BentoLavender
import com.mousammohan.paymesh.ui.theme.BentoMint
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.InterFamily
import com.mousammohan.paymesh.ui.theme.JetBrainsMono
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * PayMesh-to-PayMesh QR Receiving screen (offline identity & autofill only).
 * Never exposes UPI PIN, OTP, bank account numbers, or credentials.
 */
@Composable
fun PayMeshReceiveScreen(
    identity: PayMeshIdentity,
    onUpdateProfile: (name: String, optionalMobile: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }

    val qrPayload = remember(identity) { identity.encodeQrPayload() }
    val qrBitmap = remember(qrPayload) { QrEncoder.encodeBitmap(qrPayload, sizePx = 560) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2000L)
            copied = false
        }
    }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Receive",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                letterSpacing = (-0.7).sp,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "Your PayMesh identity QR",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    Surface(
                        onClick = { editing = true },
                        shape = RoundedCornerShape(50),
                        color = CardSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.testTag("receive_edit_profile")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = AmberPeach, modifier = Modifier.size(15.dp))
                            Text(
                                text = "Edit",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = TextPrimary,
                                    letterSpacing = 0.sp,
                                    fontSize = 12.5.sp
                                )
                            )
                        }
                    }
                }

                // Warm Cream Bento QR Card (matches Stitch high-contrast receipt/QR language)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(BentoCream)
                        .padding(horizontal = 22.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BentoInk
                    ) {
                        Text(
                            text = "PAYMESH QR · OFFLINE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp,
                                color = BentoCream
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Text(
                        text = identity.displayName,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = BentoInk
                        ),
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFEDE2D6)
                    ) {
                        Text(
                            text = identity.receiveId,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                letterSpacing = 0.8.sp,
                                color = BentoInk
                            ),
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("receive_id_text")
                        )
                    }

                    if (qrBitmap != null) {
                        Box(
                            modifier = Modifier
                                .size(230.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(BentoCream)
                                .padding(6.dp)
                                .testTag("receive_qr_image"),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "PayMesh receiving QR code for ${identity.displayName}",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFEDE2D6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("QR unavailable", color = BentoInk)
                        }
                    }

                    if (identity.mobileDigits.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = BentoMint
                        ) {
                            Text(
                                text = "Call to Pay: +91 ${identity.mobileDigits}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp,
                                    letterSpacing = 0.sp,
                                    color = BentoInk
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Text(
                        text = "Let another PayMesh user scan your QR to receive your details.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = BentoInk.copy(alpha = 0.78f)
                        ),
                        textAlign = TextAlign.Center
                    )
                }

                // Action Pills: Copy Receiving Number + Share QR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText("PayMesh Receiving Number", identity.receiveId))
                            copied = true
                        },
                        shape = RoundedCornerShape(50),
                        color = if (copied) BentoMint else CardSurface,
                        border = if (copied) null else BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("receive_copy_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                contentDescription = null,
                                tint = if (copied) BentoInk else AmberPeach,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (copied) "Copied" else "Copy number",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (copied) BentoInk else TextPrimary,
                                    letterSpacing = 0.sp
                                )
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            val shareText = buildString {
                                append("PayMesh Receiving Details\n")
                                append("Name: ${identity.displayName}\n")
                                append("Receiving ID: ${identity.receiveId}\n")
                                if (identity.mobileDigits.isNotBlank()) {
                                    append("Mobile (for 123PAY): +91 ${identity.mobileDigits}\n")
                                }
                                append("QR Payload: $qrPayload")
                            }
                            runCatching {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(send, "Share PayMesh QR details"))
                            }
                        },
                        shape = RoundedCornerShape(50),
                        color = AmberPeach,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("receive_share_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, tint = BentoInk, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Share QR",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = BentoInk,
                                    letterSpacing = 0.sp
                                )
                            )
                        }
                    }
                }

                // Honest Security & Scope Note (Lavender Bento card)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(BentoLavender)
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(BentoInk),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = BentoCream, modifier = Modifier.size(17.dp))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Identity & autofill only",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = BentoInk
                            )
                        )
                        Text(
                            text = "Your QR contains only your PayMesh name, receiving ID, and optional mobile number. Never shares UPI PIN, OTP, or bank account credentials. Bank transfers require an authorised payment rail like 123PAY.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                color = BentoInk.copy(alpha = 0.82f)
                            )
                        )
                    }
                }
            }
        }
    }

    if (editing) {
        var nameInput by remember { mutableStateOf(identity.displayName) }
        var mobileInput by remember { mutableStateOf(identity.mobileDigits) }
        var mobileError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("Edit receiving profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it.take(40) },
                        label = { Text("PayMesh display name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = mobileInput,
                        onValueChange = {
                            mobileInput = it.filter { ch -> ch.isDigit() }.take(10)
                            mobileError = null
                        },
                        label = { Text("Optional 10-digit mobile (for 123PAY)") },
                        singleLine = true,
                        isError = mobileError != null,
                        supportingText = mobileError?.let { msg -> { Text(msg) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanedMobile = if (mobileInput.isBlank()) "" else {
                            Rails.normaliseIndianMobile(mobileInput) ?: run {
                                mobileError = "Enter a valid 10-digit Indian mobile number"
                                return@Button
                            }
                        }
                        onUpdateProfile(nameInput.trim().ifBlank { "PayMesh User" }, cleanedMobile)
                        editing = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberPeach,
                        contentColor = BentoInk
                    )
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editing = false }) { Text("Cancel") }
            }
        )
    }
}
