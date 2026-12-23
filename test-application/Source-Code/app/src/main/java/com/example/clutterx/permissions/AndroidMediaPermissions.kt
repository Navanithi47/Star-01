package com.example.clutterx.permissions

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/**
 * Runtime state and actions exposed to the onboarding screen.
 */
data class MediaPermissionUiController(
    val snapshot: MediaPermissionSnapshot,
    val accessState: MediaAccessState,
    val requestPermissions: () -> Unit,
    val openAppSettings: () -> Unit
)

object AndroidMediaPermissions {
    fun readSnapshot(
        context: Context,
        hasRequestedBefore: Boolean,
        sdkInt: Int = Build.VERSION.SDK_INT
    ): MediaPermissionSnapshot {
        val activity = context.findActivity()
        val permissions = MediaPermissionResolver.requiredPermissions(sdkInt)

        fun isGranted(permission: String): Boolean =
            ContextCompat.checkSelfPermission(context, permission) ==
                PackageManager.PERMISSION_GRANTED

        val shouldShowRationale = if (activity != null) {
            permissions.any { permission ->
                ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
            }
        } else {
            false
        }

        return MediaPermissionSnapshot(
            sdkInt = sdkInt,
            hasImages = sdkInt >= MediaPermissionResolver.SDK_ANDROID_13 &&
                isGranted(MediaPermissionResolver.PERMISSION_READ_MEDIA_IMAGES),
            hasVideos = sdkInt >= MediaPermissionResolver.SDK_ANDROID_13 &&
                isGranted(MediaPermissionResolver.PERMISSION_READ_MEDIA_VIDEO),
            hasVisualUserSelected = sdkInt >= MediaPermissionResolver.SDK_ANDROID_14 &&
                isGranted(MediaPermissionResolver.PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED),
            hasLegacyStorage = sdkInt < MediaPermissionResolver.SDK_ANDROID_13 &&
                isGranted(MediaPermissionResolver.PERMISSION_READ_EXTERNAL_STORAGE),
            shouldShowRationale = shouldShowRationale,
            hasRequestedBefore = hasRequestedBefore
        )
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

@Composable
fun rememberMediaPermissionController(): MediaPermissionUiController {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasRequestedBefore by rememberSaveable { mutableStateOf(false) }

    val permissions = remember {
        MediaPermissionResolver.requiredPermissions(Build.VERSION.SDK_INT).toTypedArray()
    }

    var snapshot by remember {
        mutableStateOf(
            AndroidMediaPermissions.readSnapshot(
                context = context,
                hasRequestedBefore = hasRequestedBefore
            )
        )
    }

    val refresh: () -> Unit = {
        snapshot = AndroidMediaPermissions.readSnapshot(
            context = context,
            hasRequestedBefore = hasRequestedBefore
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        hasRequestedBefore = true
        refresh()
    }

    DisposableEffect(lifecycleOwner, hasRequestedBefore) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    return MediaPermissionUiController(
        snapshot = snapshot,
        accessState = MediaPermissionResolver.resolveState(snapshot),
        requestPermissions = {
            hasRequestedBefore = true
            launcher.launch(permissions)
        },
        openAppSettings = { AndroidMediaPermissions.openAppSettings(context) }
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
