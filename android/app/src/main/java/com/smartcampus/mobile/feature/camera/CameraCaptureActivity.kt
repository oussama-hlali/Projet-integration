package com.smartcampus.mobile.feature.camera

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.SmartCampusApp
import com.smartcampus.mobile.core.ui.components.AtelierButton
import com.smartcampus.mobile.core.ui.components.AtelierOutlinedButton
import com.smartcampus.mobile.core.ui.theme.SmartCampusTheme
import com.smartcampus.mobile.core.util.AppStrings
import com.smartcampus.mobile.core.util.PhotoFiles
import kotlinx.coroutines.guava.await
import java.io.File

/**
 * Deuxième Activity de l'application : aperçu caméra CameraX intégré,
 * sans lancement de l'application caméra du téléphone.
 *
 * Elle reçoit des paramètres via Intent (source + identifiant de requête),
 * les exploite dans son interface, puis les renvoie dans le résultat avec
 * l'URI de la photo.
 */
class CameraCaptureActivity : ComponentActivity() {

    companion object {
        const val ACTION_CAPTURE = "com.smartcampus.mobile.action.CAPTURE_PHOTO"
        const val EXTRA_SOURCE = "smart_camera_source"
        const val EXTRA_REQUEST_ID = "smart_camera_request_id"
        const val EXTRA_PHOTO_URI = "smart_camera_photo_uri"
    }

    private var source: String = "photo"
    private var requestId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Paramètres transmis par l'Intent explicite ou implicite.
        source = intent.getStringExtra(EXTRA_SOURCE) ?: "photo"
        requestId = intent.getStringExtra(EXTRA_REQUEST_ID).orEmpty()

        val container = (application as SmartCampusApp).container
        val photoFiles = PhotoFiles(this)
        val photoFile = photoFiles.newCameraFile()
        val photoUri = photoFiles.uriFor(photoFile)

        setContent {
            val themeMode by container.themeController.mode.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) { container.themeController.load() }
            val darkTheme = when (themeMode) {
                "LIGHT" -> false
                "DARK" -> true
                else -> isSystemInDarkTheme()
            }

            SmartCampusTheme(darkTheme = darkTheme) {
                CameraScreen(
                    source = source,
                    requestId = requestId,
                    photoFile = photoFile,
                    onClose = { finish() },
                    onCaptured = { finishWithPhoto(photoUri) },
                )
            }
        }
    }

    private fun finishWithPhoto(uri: Uri) {
        setResult(Activity.RESULT_OK, Intent().apply {
            putExtra(EXTRA_PHOTO_URI, uri.toString())
            putExtra(EXTRA_REQUEST_ID, requestId)
        })
        finish()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CameraScreen(
    source: String,
    requestId: String,
    photoFile: File,
    onClose: () -> Unit,
    onCaptured: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    val askPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { result -> granted = result }

    LaunchedEffect(Unit) {
        if (!granted) askPermission.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(granted) {
        if (!granted) return@LaunchedEffect
        try {
            val provider = ProcessCameraProvider.getInstance(context).await()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            provider.unbindAll()
            provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                capture,
            )
            imageCapture = capture
            error = null
        } catch (e: Exception) {
            error = e.message ?: AppStrings.get(R.string.camera_unavailable)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.camera_title, source)) },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (requestId.isBlank()) {
                    stringResource(R.string.camera_no_request)
                } else {
                    stringResource(R.string.camera_request, requestId)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                if (granted) {
                    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
                } else {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            stringResource(R.string.camera_permission_needed),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        AtelierButton(onClick = { askPermission.launch(Manifest.permission.CAMERA) }) {
                            Text(stringResource(R.string.camera_allow))
                        }
                    }
                }
            }

            error?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            AtelierButton(
                onClick = {
                    val capture = imageCapture ?: return@AtelierButton
                    busy = true
                    val options = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                    capture.takePicture(
                        options,
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                onCaptured()
                            }

                            override fun onError(exception: ImageCaptureException) {
                                busy = false
                                error = exception.message ?: AppStrings.get(R.string.camera_capture_failed)
                            }
                        },
                    )
                },
                enabled = granted && imageCapture != null && !busy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    stringResource(
                        if (busy) R.string.camera_capturing else R.string.camera_take_photo,
                    ),
                )
            }

            AtelierOutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.camera_back_without))
            }
        }
    }
}
