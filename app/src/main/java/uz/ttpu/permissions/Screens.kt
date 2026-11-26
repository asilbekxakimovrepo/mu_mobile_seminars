package uz.ttpu.permissions

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.location.LocationManager
import android.net.Uri
import android.widget.ImageView
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
private fun ScreenScaffold(title: String, onBack: () -> Unit, content: @Composable (Modifier) -> Unit) {
    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            TextButton(onClick = onBack) { Text("< Back") }
            Text(title, style = MaterialTheme.typography.headlineSmall)
            content(Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
fun CameraScreen(onBack: () -> Unit) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { result -> bitmap = result }

    ScreenScaffold("Camera", onBack) { modifier ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { launcher.launch(null) }) { Text("Open camera") }
            Box(Modifier.fillMaxWidth().height(320.dp)) {
                bitmap?.let {
                    Image(it.asImageBitmap(), contentDescription = "Captured photo", modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun LocationScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("Reading location...") }

    LaunchedEffect(Unit) {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val location = try {
            manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        } catch (e: SecurityException) {
            null
        }
        text = if (location != null) {
            "Latitude: ${location.latitude}\nLongitude: ${location.longitude}"
        } else {
            "No last known location yet. Open a maps app once, then come back."
        }
    }

    ScreenScaffold("Location", onBack) { modifier ->
        Text(text, modifier = modifier, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun MediaScreen(onBack: () -> Unit) {
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }

    val pickImage = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> imageUri = uri }
    val pickVideo = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> videoUri = uri }

    ScreenScaffold("Photos & Videos", onBack) { modifier ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {
                    pickImage.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }) { Text("Pick photo") }
                Button(onClick = {
                    pickVideo.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                }) { Text("Pick video") }
            }
            Box(Modifier.fillMaxWidth().height(220.dp)) {
                imageUri?.let { uri ->
                    AndroidView(
                        factory = { ctx -> ImageView(ctx) },
                        update = { view -> view.setImageURI(uri) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(220.dp)) {
                videoUri?.let { uri ->
                    AndroidView(
                        factory = { ctx -> VideoView(ctx) },
                        update = { view ->
                            view.setVideoURI(uri)
                            view.start()
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
