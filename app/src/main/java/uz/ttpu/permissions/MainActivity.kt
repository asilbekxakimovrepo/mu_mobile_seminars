package uz.ttpu.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import uz.ttpu.permissions.ui.theme.PermissionsTheme

private const val MAX_TRIES = 2

enum class PermItem(val title: String, val subtitle: String) {
    CAMERA("Camera", "Take photos with the camera"),
    LOCATION("Location", "Access your coordinates"),
    MEDIA("Photos & Videos", "Read images and videos")
}

private fun permissionsFor(item: PermItem): Array<String> = when (item) {
    PermItem.CAMERA -> arrayOf(Manifest.permission.CAMERA)
    PermItem.LOCATION -> arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    PermItem.MEDIA -> when {
        Build.VERSION.SDK_INT >= 34 -> arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
        )
        Build.VERSION.SDK_INT >= 33 -> arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO
        )
        else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
}

private fun hasAccess(context: Context, item: PermItem): Boolean {
    fun granted(p: String) =
        ContextCompat.checkSelfPermission(context, p) == PackageManager.PERMISSION_GRANTED
    return when (item) {
        PermItem.CAMERA -> granted(Manifest.permission.CAMERA)
        PermItem.LOCATION ->
            granted(Manifest.permission.ACCESS_FINE_LOCATION) ||
                granted(Manifest.permission.ACCESS_COARSE_LOCATION)
        PermItem.MEDIA -> permissionsFor(item).any { granted(it) }
    }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PermissionsTheme {
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                val snackbarHostState = remember { SnackbarHostState() }
                var current by rememberSaveable { mutableStateOf<PermItem?>(null) }
                val triesLeft = remember {
                    mutableStateMapOf(
                        PermItem.CAMERA to MAX_TRIES,
                        PermItem.LOCATION to MAX_TRIES,
                        PermItem.MEDIA to MAX_TRIES
                    )
                }
                var pending by remember { mutableStateOf<PermItem?>(null) }

                val launcher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { result ->
                    val item = pending ?: return@rememberLauncherForActivityResult
                    pending = null
                    val granted = when (item) {
                        PermItem.LOCATION ->
                            result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                        PermItem.CAMERA -> result[Manifest.permission.CAMERA] == true
                        PermItem.MEDIA -> result.values.any { it }
                    }
                    if (granted) {
                        current = item
                    } else {
                        val left = ((triesLeft[item] ?: 0) - 1).coerceAtLeast(0)
                        triesLeft[item] = left
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "${item.title} permission denied. You have $left tries left."
                            )
                        }
                    }
                }

                fun onItemClick(item: PermItem) {
                    if (hasAccess(context, item)) {
                        current = item
                        return
                    }
                    if ((triesLeft[item] ?: 0) > 0) {
                        pending = item
                        launcher.launch(permissionsFor(item))
                    } else {
                        openAppSettings(context)
                    }
                }

                when (current) {
                    null -> SettingsScreen(snackbarHostState, triesLeft, ::onItemClick)
                    PermItem.CAMERA -> CameraScreen(onBack = { current = null })
                    PermItem.LOCATION -> LocationScreen(onBack = { current = null })
                    PermItem.MEDIA -> MediaScreen(onBack = { current = null })
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    snackbarHostState: SnackbarHostState,
    triesLeft: SnapshotStateMap<PermItem, Int>,
    onItemClick: (PermItem) -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Settings", style = MaterialTheme.typography.headlineSmall)
            PermItem.entries.forEach { item ->
                val left = triesLeft[item] ?: 0
                Card(modifier = Modifier.fillMaxWidth().clickable { onItemClick(item) }) {
                    Column(Modifier.padding(16.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Text(item.subtitle, style = MaterialTheme.typography.bodySmall)
                        Text("Tries left: $left", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
