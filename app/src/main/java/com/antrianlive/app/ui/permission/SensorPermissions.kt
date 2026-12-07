package com.antrianlive.app.ui.permission

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

enum class PermissionStatus {
    /** Lokasi + mikrofon sudah diizinkan. */
    GRANTED,
    /** Belum pernah diminta. */
    NOT_REQUESTED,
    /** Pernah ditolak; sistem masih mengizinkan kita bertanya lagi dengan penjelasan. */
    SHOW_RATIONALE,
    /** Ditolak permanen: hanya bisa diubah lewat Pengaturan. */
    PERMANENTLY_DENIED,
}

class SensorPermissionState(
    val status: PermissionStatus,
    /** Nama izin yang belum diberikan, untuk ditampilkan ("Lokasi", "Mikrofon"). */
    val missing: List<String>,
    val request: () -> Unit,
    val openSettings: () -> Unit,
) {
    val granted: Boolean get() = status == PermissionStatus.GRANTED
}

private val LOCATION = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
private const val MIC = Manifest.permission.RECORD_AUDIO

/**
 * Izin runtime untuk 3 sensor. Lokasi presisi ATAU perkiraan dianggap cukup, mikrofon wajib.
 * Status dihitung ulang setiap layar kembali aktif (mis. setelah pengguna mengubah izin di Pengaturan).
 */
@Composable
fun rememberSensorPermissionState(onGranted: () -> Unit): SensorPermissionState {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnGranted by rememberUpdatedState(onGranted)
    var askedOnce by rememberSaveable { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) refresh++ }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        askedOnce = true
        refresh++
        if (hasLocation(context) && has(context, MIC)) currentOnGranted()
    }

    // Dihitung ulang saat layar aktif kembali (refresh) atau setelah dialog izin ditutup.
    val (status, missingLabels) = remember(refresh, askedOnce) {
        val missingPerms = buildList {
            if (!hasLocation(context)) addAll(LOCATION)
            if (!has(context, MIC)) add(MIC)
        }
        val s = when {
            missingPerms.isEmpty() -> PermissionStatus.GRANTED
            activity != null && missingPerms.any { ActivityCompat.shouldShowRequestPermissionRationale(activity, it) } ->
                PermissionStatus.SHOW_RATIONALE
            askedOnce -> PermissionStatus.PERMANENTLY_DENIED
            else -> PermissionStatus.NOT_REQUESTED
        }
        val labels = buildList {
            if (!hasLocation(context)) add("Lokasi")
            if (!has(context, MIC)) add("Mikrofon")
        }
        s to labels
    }
    return SensorPermissionState(
        status = status,
        missing = missingLabels,
        request = { launcher.launch((LOCATION + MIC).toTypedArray()) },
        openSettings = {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        },
    )
}

fun hasSensorPermissions(context: Context): Boolean = hasLocation(context) && has(context, MIC)

private fun hasLocation(context: Context) = LOCATION.any { has(context, it) }

private fun has(context: Context, perm: String) =
    ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
