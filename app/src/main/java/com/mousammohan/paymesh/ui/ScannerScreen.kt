package com.mousammohan.paymesh.ui

import android.graphics.ImageFormat
import android.os.SystemClock
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mousammohan.paymesh.qr.Luma
import com.mousammohan.paymesh.qr.QrDecoder
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@Composable
internal fun CameraPreview(
    onText: (String) -> Unit,
    onControl: (androidx.camera.core.CameraControl) -> Unit,
    onError: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
    DisposableEffect(lifecycleOwner, previewView) {
        val future = try {
            ProcessCameraProvider.getInstance(context.applicationContext)
        } catch (_: RuntimeException) {
            onError("Camera could not start. Pick a QR image from Gallery.")
            return@DisposableEffect onDispose { }
        }
        val executor = Executors.newSingleThreadExecutor()
        val main = ContextCompat.getMainExecutor(context)
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        val analysis = ImageAnalysis.Builder()
            .setTargetResolution(android.util.Size(1280, 720))
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        var provider: ProcessCameraProvider? = null
        var disposed = false
        var lastFrame = 0L
        var lastText = ""
        var lastDetectedAt = 0L

        analysis.setAnalyzer(executor) { frame ->
            try {
                val now = SystemClock.elapsedRealtime()
                if (now - lastFrame < 60L) return@setAnalyzer
                lastFrame = now

                val text: String? = if (frame.format == ImageFormat.YUV_420_888) {
                    val yPlane = frame.planes.firstOrNull()
                    if (yPlane != null && yPlane.pixelStride == 1) {
                        val buf = yPlane.buffer.duplicate()
                        buf.rewind()
                        val data = ByteArray(buf.remaining())
                        buf.get(data)
                        QrDecoder.decodeYPlane(data, yPlane.rowStride, frame.width, frame.height)
                    } else if (yPlane != null) {
                        val crop = frame.cropRect
                        val degrees = frame.imageInfo.rotationDegrees
                        val bytes = Luma.unpack(
                            yPlane.buffer, yPlane.rowStride, yPlane.pixelStride,
                            crop.left, crop.top, crop.width(), crop.height(), degrees
                        )
                        val swap = degrees == 90 || degrees == 270
                        if (bytes != null) {
                            QrDecoder.decodeYuv(
                                bytes,
                                if (swap) crop.height() else crop.width(),
                                if (swap) crop.width() else crop.height()
                            )
                        } else null
                    } else null
                } else null

                if (text != null) {
                    val isDup = text == lastText && (now - lastDetectedAt) < 1500L
                    if (!isDup) {
                        lastText = text
                        lastDetectedAt = now
                        main.execute { if (!disposed) onText(text) }
                    }
                }
            } catch (_: RuntimeException) {
                // Camera closed during a frame read.
            } finally {
                frame.close()
            }
        }

        future.addListener({
            if (!disposed) try {
                val ready = future.get()
                provider = ready
                val lens = if (ready.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA))
                    CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                val camera = ready.bindToLifecycle(lifecycleOwner, lens, preview, analysis)
                onControl(camera.cameraControl)
                // Trigger continuous center auto-focus so close QR codes lock sharply.
                runCatching {
                    val factory = previewView.meteringPointFactory
                    val centerPoint = factory.createPoint(0.5f, 0.5f)
                    val action = FocusMeteringAction.Builder(centerPoint, FocusMeteringAction.FLAG_AF)
                        .setAutoCancelDuration(3, TimeUnit.SECONDS)
                        .build()
                    camera.cameraControl.startFocusAndMetering(action)
                }
            } catch (_: Exception) {
                onError("Camera unavailable. Try picking a QR image from Gallery.")
            }
        }, main)

        onDispose {
            disposed = true
            analysis.clearAnalyzer()
            runCatching { provider?.unbind(preview, analysis) }
            executor.shutdown()
        }
    }
}
