package com.mousammohan.paymesh.ui

import android.Manifest
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import com.mousammohan.paymesh.domain.PaymentSource
import com.mousammohan.paymesh.domain.UpiQrParser
import com.mousammohan.paymesh.domain.QrParseResult
import com.mousammohan.paymesh.qr.Luma
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.mousammohan.paymesh.qr.QrDecoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors

@Composable
fun ScannerScreen(onScanned: (String, PaymentSource) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var hasCamera by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var error by remember { mutableStateOf<String?>(null) }
    var torch by remember { mutableStateOf(false) }
    var cameraControl by remember { mutableStateOf<androidx.camera.core.CameraControl?>(null) }
    var delivered by remember { mutableStateOf(false) }

    fun deliver(text: String, source: PaymentSource) {
        if (UpiQrParser.parse(text) !is QrParseResult.Ok) {
            error = "Unsupported QR. Scan a valid UPI code or try the gallery."
            return
        }
        if (!delivered) { delivered = true; onScanned(text, source) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCamera = granted
        if (!granted) error = "Camera permission is needed to scan. You can still pick a QR image from your gallery."
    }
    LaunchedEffect(Unit) { if (!hasCamera) permissionLauncher.launch(Manifest.permission.CAMERA) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { QrDecoder.decodeStream(it) }
                    }.getOrNull()
                }
                if (text != null) deliver(text, PaymentSource.QR_GALLERY)
                else error = "No QR code found in that image. Try a clearer, closer photo."
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Scan UPI QR", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(enabled = cameraControl != null, onClick = {
                torch = !torch
                cameraControl?.enableTorch(torch)
            }) {
                Icon(if (torch) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff, contentDescription = "Torch")
            }
            IconButton(onClick = onBack) { Icon(Icons.Outlined.Close, contentDescription = "Close scanner") }
        }
        Text("Point the camera at a UPI QR code. PayMesh reads the payee and amount, " +
            "then guides you to payment. Nothing is paid by scanning alone.")
        Box(Modifier.fillMaxWidth().weight(1f)) {
            if (hasCamera) {
                CameraPreview(
                    onText = { deliver(it, PaymentSource.QR_CAMERA) },
                    onControl = { cameraControl = it },
                    onError = { error = it },
                )
                val running by androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
                val beam = if (LocalMotion.current && running.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED))
                    rememberInfiniteTransition(label="Camera").animateFloat(0f,1f,
                        infiniteRepeatable(tween(1900),RepeatMode.Reverse),label="Scan line").value else .5f
                Canvas(Modifier.fillMaxSize()) {
                    val side = size.minDimension*.76f
                    val start = center - Offset(side/2,side/2)
                    drawRect(Peach,start,Size(side,side),style=Stroke(2.dp.toPx()))
                    val line = start + Offset(0f,side*beam)
                    drawLine(Amber,line,line+Offset(side,0f),2.dp.toPx())
                }
            } else {
                Text("Camera is off. Allow camera access, or pick a QR image below.")
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedButton(
            onClick = {
                runCatching {
                    galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }.onFailure { error = "Image picker unavailable. Try the camera or enter a UPI ID." }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
            Text("  Pick QR from gallery")
        }
        if (!hasCamera) {
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                modifier = Modifier.fillMaxWidth()) { Text("Allow camera") }
        }
    }
}

@Composable
private fun CameraPreview(
    onText: (String) -> Unit,
    onControl: (androidx.camera.core.CameraControl) -> Unit,
    onError: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember(context) { PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE; scaleType = PreviewView.ScaleType.FILL_CENTER } }
    AndroidView(factory = { previewView },modifier = Modifier.fillMaxSize())
    DisposableEffect(lifecycleOwner, previewView) {
        val executor = Executors.newSingleThreadExecutor()
        val main = ContextCompat.getMainExecutor(context)
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        val analysis = ImageAnalysis.Builder().setTargetResolution(android.util.Size(1280, 720)).setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
        var provider: ProcessCameraProvider? = null
        var disposed = false
        analysis.setAnalyzer(executor) { frame ->
            try {
                val plane = frame.planes.firstOrNull() ?: return@setAnalyzer
                val crop = frame.cropRect
                val degrees = frame.imageInfo.rotationDegrees
                val bytes = Luma.unpack(plane.buffer,plane.rowStride,plane.pixelStride,crop.left,crop.top,
                    crop.width(),crop.height(),degrees) ?: return@setAnalyzer
                val swap = degrees == 90 || degrees == 270
                val text = QrDecoder.decodeYuv(bytes, if(swap) crop.height() else crop.width(),
                    if(swap) crop.width() else crop.height())
                if (text != null) main.execute { if (!disposed) onText(text) }
            } finally { frame.close() }
        }
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            if (!disposed) try {
                val ready = future.get()
                provider = ready
                val camera = ready.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                onControl(camera.cameraControl)
            } catch (_: Exception) { onError("Camera unavailable. Try a gallery image.") }
        }, main)
        onDispose {
            disposed = true
            analysis.clearAnalyzer()
            provider?.unbind(preview,analysis)
            executor.shutdown()
        }
    }
}
