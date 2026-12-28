package com.mousammohan.paymesh.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.mousammohan.paymesh.domain.*
import com.mousammohan.paymesh.qr.QrDecoder
import com.mousammohan.paymesh.ui.CameraPreview
import kotlinx.coroutines.*
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.mousammohan.paymesh.ui.components.OfflineModeBadge
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBg
import com.mousammohan.paymesh.ui.theme.CardSurfaceElevated
import com.mousammohan.paymesh.ui.theme.CardSurfaceInset
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.HairlineBorderStrong
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextOnAmber
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary

/** Screen 13: QR Scanner (safe CameraX live preview + permission flow + gallery + enter UPI ID) */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanQrScreen(
    manual: Boolean,
    onScanned: (UpiQrPayment, PaymentSource) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onPayMeshQrScanned: ((PayMeshIdentity) -> Unit)? = null,
    onOpenReceiveQr: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var control by remember { mutableStateOf<androidx.camera.core.CameraControl?>(null) }
    var torchOn by remember { mutableStateOf(false) }
    var cameraErrorFallback by remember { mutableStateOf(false) }
    var showManualUpiSheet by remember { mutableStateOf(manual) }
    var galleryStatus by remember { mutableStateOf<String?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val scope = rememberCoroutineScope()
    var filling by remember { mutableStateOf(false) }
    var delivered by remember { mutableStateOf(false) }
    var detectedPayMesh by remember { mutableStateOf<PayMeshIdentity?>(null) }
    fun handle(value: String?, source: PaymentSource) {
        if (delivered || detectedPayMesh != null || (filling && source == PaymentSource.QR_CAMERA)) return
        if (value == null) {
            galleryStatus = "Could not read a QR code in this image. Try a sharper, brighter, uncropped photo."
            return
        }
        // Check PayMesh Receive QR FIRST so PayMesh-to-PayMesh QR always scans cleanly.
        when (val pm = PayMeshIdentity.parse(value)) {
            is PayMeshIdentity.ParseResult.Valid -> {
                galleryStatus = null
                if (onPayMeshQrScanned != null) {
                    detectedPayMesh = pm.identity
                } else {
                    delivered = true
                    onScanned(UpiQrPayment(pm.identity.mobileDigits.ifBlank { pm.identity.receiveId }, pm.identity.displayName), source)
                }
                return
            }
            is PayMeshIdentity.ParseResult.OrdinaryUpiQr -> {
                if (!FeatureFlags.ORDINARY_UPI_QR_ENABLED) {
                    galleryStatus = "Ordinary UPI QR Scan & Pay is Coming Soon. Scan a PayMesh Receive QR instead."
                    return
                }
            }
            is PayMeshIdentity.ParseResult.Invalid -> {
                // Fall through to UpiQrParser if it's not a paymesh:// URI
            }
        }
        when (val parsed = UpiQrParser.parse(value)) {
            is QrParseResult.Error -> galleryStatus = parsed.reason.userMessage()
            is QrParseResult.Ok -> {
                if (!FeatureFlags.ORDINARY_UPI_QR_ENABLED) {
                    galleryStatus = "Ordinary UPI QR Scan & Pay is Coming Soon. Scan a PayMesh Receive QR instead."
                } else {
                    delivered = true
                    onScanned(parsed.payment, source)
                }
            }
        }
    }
    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            filling = true
            val value = withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.openInputStream(uri)?.use(QrDecoder::decodeStream) }.getOrNull()
            }
            filling = false
            handle(value, PaymentSource.QR_GALLERY)
        }
    }
    LaunchedEffect(control, torchOn) { runCatching { control?.enableTorch(torchOn) } }
    if (filling) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = AmberPeach)
            Spacer(Modifier.height(20.dp))
            Text("Filling details", style = MaterialTheme.typography.headlineSmall)
            Text("Reading the selected QR image on this device.")
        }
        return
    }
    detectedPayMesh?.let { identity ->
        AlertDialog(
            onDismissRequest = { detectedPayMesh = null },
            title = { Text("PayMesh user found") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(identity.displayName, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text("Receiving ID: ${identity.receiveId}", style = MaterialTheme.typography.bodyMedium, color = AmberPeach)
                    if (identity.mobileDigits.isNotBlank()) {
                        Text("Mobile (for 123PAY): +91 ${identity.mobileDigits}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "Local QR format verified offline. This autofills recipient details — it does not move money automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    detectedPayMesh = null
                    delivered = true
                    onPayMeshQrScanned?.invoke(identity)
                }) { Text(if (identity.mobileDigits.isNotBlank()) "Continue to Call to Pay" else "Done", color = AmberPeach) }
            },
            dismissButton = {
                TextButton(onClick = { detectedPayMesh = null }) { Text("Scan again") }
            }
        )
    }
    if (showManualUpiSheet) {
        var upi by remember { mutableStateOf("") }
        AlertDialog(onDismissRequest = { showManualUpiSheet = false },
            title = { Text("Enter UPI ID") },
            text = { OutlinedTextField(upi, { upi = it.trim().take(101) }, singleLine = true) },
            confirmButton = { TextButton(enabled = UpiQrParser.isValidVpa(upi), onClick = {
                onScanned(UpiQrPayment(upi), PaymentSource.MANUAL)
            }) { Text("Continue") } })
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("scan_qr_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                OfflineModeBadge(label = "No internet needed")
                IconButton(
                    onClick = { torchOn = !torchOn },
                    modifier = Modifier.testTag("scan_qr_torch_button")
                ) {
                    Icon(
                        imageVector = if (torchOn) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
                        contentDescription = if (torchOn) "Turn off flashlight" else "Turn on flashlight",
                        tint = if (torchOn) AmberPeach else TextSecondary
                    )
                }
            }
            Text("Scan PayMesh QR", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(30.dp))
                        .background(if (torchOn) Color(0xFF1F1711) else CardSurfaceInset)
                        .border(1.dp, HairlineBorder, RoundedCornerShape(30.dp))
                ) {
                    if (hasCameraPermission && !cameraErrorFallback && !showManualUpiSheet) {
                        CameraPreview({ handle(it, PaymentSource.QR_CAMERA) }, { control = it },
                            { galleryStatus = it; cameraErrorFallback = true })
                    } else if (!hasCameraPermission) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(BronzeBadgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(26.dp))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Allow camera to scan QR", style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Fast offline scanning for normal, inverted, and rotated UPI codes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                shape = RoundedCornerShape(50),
                                color = AmberPeach,
                                modifier = Modifier.testTag("grant_camera_button")
                            ) {
                                Text(
                                    text = "Enable camera",
                                    style = MaterialTheme.typography.labelLarge.copy(color = TextOnAmber, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    // Always overlay crisp rounded amber scan brackets
                    ScanOverlayFrame(modifier = Modifier.fillMaxSize().padding(22.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = galleryStatus ?: "Point at any PayMesh Receive QR code",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (galleryStatus != null) AmberPeach else TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Two action pills: Gallery scan | Enter UPI ID instead
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(50),
                        color = CardSurfaceElevated,
                        border = BorderStroke(1.dp, HairlineBorderStrong),
                        modifier = Modifier.testTag("pick_qr_gallery_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(17.dp))
                            Text("Gallery", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Surface(
                        onClick = { showManualUpiSheet = true },
                        shape = RoundedCornerShape(50),
                        color = CardSurfaceElevated,
                        border = BorderStroke(1.dp, HairlineBorderStrong),
                        modifier = Modifier.testTag("enter_upi_instead_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(Icons.Filled.AlternateEmail, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(17.dp))
                            Text("Enter UPI ID", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
        }
    }
}

@Composable
private fun ScanOverlayFrame(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanLine")
    val lineFraction by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(1850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLineFraction"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val corner = 34.dp.toPx()
        val stroke = 4.dp.toPx()

        drawLine(AmberPeach, Offset(0f, corner), Offset(0f, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(0f, 0f), Offset(corner, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(w - corner, 0f), Offset(w, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(w, 0f), Offset(w, corner), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(0f, h - corner), Offset(0f, h), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(0f, h), Offset(corner, h), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(w - corner, h), Offset(w, h), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(w, h - corner), Offset(w, h), strokeWidth = stroke, cap = StrokeCap.Round)

        val y = h * lineFraction
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, AmberPeach.copy(alpha = 0.2f), Color.Transparent),
                startY = y - 22.dp.toPx(),
                endY = y + 22.dp.toPx()
            ),
            topLeft = Offset(8.dp.toPx(), y - 22.dp.toPx()),
            size = Size(w - 16.dp.toPx(), 44.dp.toPx())
        )
        drawLine(
            color = AmberPeach,
            start = Offset(10.dp.toPx(), y),
            end = Offset(w - 10.dp.toPx(), y),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
