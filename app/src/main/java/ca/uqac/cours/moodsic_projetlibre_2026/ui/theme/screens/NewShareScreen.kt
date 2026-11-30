package ca.uqac.cours.moodsic_projetlibre_2026.ui.theme.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import ca.uqac.cours.moodsic_projetlibre_2026.R
import ca.uqac.cours.moodsic_projetlibre_2026.ui.theme.components.ScaffoldApp
import ca.uqac.cours.moodsic_projetlibre_2026.ui.theme.datas.mood.MoodLocation
import ca.uqac.cours.moodsic_projetlibre_2026.ui.theme.utilities.CustomAppButton
import ca.uqac.cours.moodsic_projetlibre_2026.ui.theme.utilities.getCurrentLocation
import coil.compose.AsyncImage
import io.github.jan.supabase.realtime.Column
import java.io.File

@Composable
fun NewShareScreen(
    modifier: Modifier = Modifier,
    onNewShareTakePhotoConfirmed: (Uri, MoodLocation?) -> Unit = {_, _ -> }
) {
    NewShareContent(
        modifier = modifier,
        onNewShareTakePhotoConfirmed = { uri, photoLocation ->
            onNewShareTakePhotoConfirmed(uri, photoLocation)
        }
    )
}

@Preview(showBackground = true)
@Composable
fun NewShareScreenPreview() {
    ScaffoldApp() { innerPadding ->
        NewShareContent(
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NewShareContent(
    modifier: Modifier = Modifier,
    onNewShareTakePhotoConfirmed: (Uri, MoodLocation?) -> Unit = {_, _ -> }
) {
    val context = LocalContext.current

    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var photoLocation by remember { mutableStateOf<MoodLocation?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {
                getCurrentLocation(context) { latitude, longitude ->

                    if (latitude != null && longitude != null) {
                        photoLocation = MoodLocation(
                            latitude = latitude,
                            longitude = longitude)
                    }

                }
            }
        }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->

        if (success) {
            photoUri = cameraUri

            photoLocation = null

            val fineGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            val coarseGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (fineGranted || coarseGranted) {
                getCurrentLocation(context) { lat, lon ->
                    if (lat != null && lon != null) {
                        photoLocation = MoodLocation(lat, lon)
                    }
                }
            } else {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    fun openCamera() {
        try {
            val file = File.createTempFile(
                "moodsic_photo_",
                ".jpg",
                context.cacheDir
            )

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            cameraUri = uri
            cameraLauncher.launch(uri)

        } catch (e: Exception) {
            Log.d("NEW_SHARE_SCREEN", e.message, e);
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        PhotoTakenPrevisualisation(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            photoUri = photoUri
        )

        if (photoUri != null) {

            PhotoTakenActionsButtons(
                modifier = Modifier.fillMaxWidth(),
                onRestartPhotoClicked = {
                    photoUri?.let { uri ->
                        photoUri = null
                        photoLocation = null
                        openCamera()
                    }
                },
                onConfirmPhotoClicked = {
                    photoUri?.let { uri ->
                        onNewShareTakePhotoConfirmed(uri, photoLocation)
                    }
                }
            )

        } else {

            PhotoNotTakenYetActionsButtons(
                modifier = Modifier.fillMaxWidth(),
                onOpenCameraClicked = {
                    openCamera()
                }
            )

        }
    }
}

@Preview(showBackground = true)
@Composable
fun PhotoTakenPrevisualisation(
    modifier: Modifier = Modifier,
    photoUri: Uri? = null
){
    Card(
        modifier = modifier.aspectRatio(0.8f),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center
        ) {
            if (photoUri != null) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = "Recap Photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = stringResource(R.string.new_share_screen_nopicturetook),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PhotoTakenActionsButtons(
    modifier: Modifier = Modifier,
    onRestartPhotoClicked: () -> Unit = {},
    onConfirmPhotoClicked: () -> Unit = {}
) {
    Column(
        modifier = modifier.height(160.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        CustomAppButton(
            onClick = {
                onRestartPhotoClicked()
            },
            modifier = Modifier.height(60.dp).fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            Icon(
                painter = painterResource(id = R.drawable.new_photo),
                contentDescription = "Restart Photo"
            )
        }

        CustomAppButton(
            onClick = {
                onConfirmPhotoClicked()
            },
            modifier = Modifier.height(60.dp).fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Confirm Photo"
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PhotoNotTakenYetActionsButtons(
    modifier: Modifier = Modifier,
    onOpenCameraClicked: () -> Unit = {}
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CustomAppButton(
                onClick = {
                    onOpenCameraClicked()
                },
                modifier = Modifier.height(60.dp).fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.new_photo),
                    contentDescription = "Capture"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.new_share_screen_starttakingpicture),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}