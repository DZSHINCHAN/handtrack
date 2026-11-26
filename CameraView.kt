package com.handvision.app.camera

import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Size
import androidx.camera.core.AspectRatio
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.handvision.app.settings.TrackingQuality
import java.util.concurrent.Executors

/**
 * Live camera preview + frame analysis, built on CameraX.
 *
 * - Binds to the screen's lifecycle, so the camera is released automatically when the
 *   app is paused, the screen is left, or the camera is interrupted.
 * - Delivers every analysed frame as an upright [Bitmap] (mirrored for the front camera,
 *   exactly like the preview) through [onFrame].
 */
@Composable
fun CameraView(
    useFrontCamera: Boolean,
    quality: TrackingQuality,
    onFrame: (Bitmap) -> Unit,
    onCameraError: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnFrame by rememberUpdatedState(onFrame)
    val currentOnError by rememberUpdatedState(onCameraError)

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(useFrontCamera, quality, lifecycleOwner) {
        var disposed = false
        var provider: ProcessCameraProvider? = null
        val future = ProcessCameraProvider.getInstance(context)

        future.addListener({
            if (disposed) return@addListener
            try {
                val cameraProvider = future.get()
                provider = cameraProvider
                val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA
                else CameraSelector.DEFAULT_BACK_CAMERA

                if (!cameraProvider.hasCamera(selector)) {
                    currentOnError(
                        if (useFrontCamera) "This phone has no front camera. Choose the rear camera in Settings."
                        else "This phone has no rear camera. Choose the front camera in Settings."
                    )
                    return@addListener
                }

                val aspect = AspectRatioStrategy(
                    AspectRatio.RATIO_4_3, AspectRatioStrategy.FALLBACK_RULE_AUTO
                )
                val previewSelector = ResolutionSelector.Builder().setAspectRatioStrategy(aspect).build()
                val analysisSelector = ResolutionSelector.Builder()
                    .setAspectRatioStrategy(aspect)
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            Size(quality.cameraWidth, quality.cameraHeight),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    ).build()

                val preview = Preview.Builder()
                    .setResolutionSelector(previewSelector)
                    .build()
                    .also { it.setSurfaceProvider(previewView.surfaceProvider) }

                val analysis = ImageAnalysis.Builder()
                    .setResolutionSelector(analysisSelector)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .build()
                    .also { ia ->
                        ia.setAnalyzer(analysisExecutor) { proxy ->
                            try {
                                currentOnFrame(proxy.toUprightBitmap(mirror = useFrontCamera))
                            } catch (_: Exception) {
                                // A dropped frame is harmless; the next one will arrive.
                            } finally {
                                proxy.close()
                            }
                        }
                    }

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                currentOnError(null)
            } catch (e: Exception) {
                currentOnError("Camera unavailable: ${e.message ?: "unknown error"}. Is another app using it?")
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed = true
            try { provider?.unbindAll() } catch (_: Exception) { }
        }
    }

    DisposableEffect(Unit) {
        onDispose { analysisExecutor.shutdown() }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

/** Converts a CameraX RGBA frame into an upright (and optionally mirrored) Bitmap. */
private fun ImageProxy.toUprightBitmap(mirror: Boolean): Bitmap {
    val plane = planes[0]
    val buffer = plane.buffer
    buffer.rewind()
    val rowPixels = plane.rowStride / plane.pixelStride
    val raw = Bitmap.createBitmap(rowPixels, height, Bitmap.Config.ARGB_8888)
    raw.copyPixelsFromBuffer(buffer)
    val matrix = Matrix().apply {
        postRotate(imageInfo.rotationDegrees.toFloat())
        if (mirror) postScale(-1f, 1f)
    }
    val upright = Bitmap.createBitmap(raw, 0, 0, width, height, matrix, true)
    if (upright !== raw) raw.recycle()
    return upright
}
