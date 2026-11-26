package com.handvision.app.camera

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/** Observable camera-permission state. Re-checks automatically when the app is resumed. */
@Stable
class CameraPermissionState(
    private val context: Context,
    private val launch: () -> Unit
) {
    var granted by mutableStateOf(check())
        private set

    private fun check() =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED

    fun refresh() { granted = check() }
    fun request() = launch()

    /** Opens this app's page in Android settings (needed if the user chose "Don't allow"). */
    fun openAppSettings() {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

@Composable
fun rememberCameraPermission(): CameraPermissionState {
    val context = LocalContext.current
    var state: CameraPermissionState? = null
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        state?.refresh()
    }
    val s = remember { CameraPermissionState(context) { launcher.launch(Manifest.permission.CAMERA) } }
    state = s
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { s.refresh() }
    return s
}
