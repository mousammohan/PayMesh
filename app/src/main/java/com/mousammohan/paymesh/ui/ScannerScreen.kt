package com.mousammohan.paymesh.ui

import androidx.compose.animation.core.*
import androidx.compose.ui.geometry.Size
import com.mousammohan.paymesh.qr.Luma
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.mousammohan.paymesh.qr.QrDecoder
import java.util.concurrent.Executors

@Composable
internal fun CameraPreview(
    onText: (String) -> Unit,
    onControl: (androidx.camera.core.CameraControl) -> Unit,
    onError: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember(context) { PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE; scaleType = PreviewView.ScaleType.FILL_CENTER } }
    AndroidView(factory = { previewView },modifier = Modifier.fillMaxSize())
    DisposableEffect(lifecycleOwner, previewView) {
        val future = try {
            ProcessCameraProvider.getInstance(context.applicationContext)
        } catch (_: RuntimeException) {
            onError("Camera could not start. Pick a QR image or enter a UPI ID from Home.")
            return@DisposableEffect onDispose { }
        }
        val executor = Executors.newSingleThreadExecutor()
        val main = ContextCompat.getMainExecutor(context)
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        val analysis = ImageAnalysis.Builder().setTargetResolution(android.util.Size(1280, 720)).setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
        var provider: ProcessCameraProvider? = null
        var disposed = false
        var lastFrame = 0L
        analysis.setAnalyzer(executor) { frame ->
            try {
                val now = android.os.SystemClock.elapsedRealtime()
                if (now - lastFrame < 150) return@setAnalyzer
                lastFrame = now
                val plane = frame.planes.firstOrNull() ?: return@setAnalyzer
                val crop = frame.cropRect
                val degrees = frame.imageInfo.rotationDegrees
                val bytes = Luma.unpack(plane.buffer,plane.rowStride,plane.pixelStride,crop.left,crop.top,
                    crop.width(),crop.height(),degrees) ?: return@setAnalyzer
                val swap = degrees == 90 || degrees == 270
                val text = QrDecoder.decodeYuv(bytes, if(swap) crop.height() else crop.width(),
                    if(swap) crop.width() else crop.height())
                if (text != null) main.execute { if (!disposed) onText(text) }
            } catch (_: RuntimeException) {
                // Camera closed during a frame read.
            } finally { frame.close() }
        }
        future.addListener({
            if (!disposed) try {
                val ready = future.get()
                provider = ready
                val lens = if (ready.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA))
                    CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                val camera = ready.bindToLifecycle(lifecycleOwner, lens, preview, analysis)
                onControl(camera.cameraControl)
            } catch (_: Exception) { onError("Camera unavailable. Try a gallery image.") }
        }, main)
        onDispose {
            disposed = true
            analysis.clearAnalyzer()
            runCatching { provider?.unbind(preview,analysis) }
            executor.shutdown()
        }
    }
}
