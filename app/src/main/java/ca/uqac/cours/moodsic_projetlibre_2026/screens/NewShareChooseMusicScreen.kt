package ca.uqac.cours.moodsic_projetlibre_2026.screens

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ca.uqac.cours.moodsic_projetlibre_2026.R
import ca.uqac.cours.moodsic_projetlibre_2026.components.ScaffoldApp
import ca.uqac.cours.moodsic_projetlibre_2026.data.mood.MoodLocation
import ca.uqac.cours.moodsic_projetlibre_2026.deezer.DeezerTrack
import ca.uqac.cours.moodsic_projetlibre_2026.utilities.CustomAppButton
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.NewShareChooseMusicViewModel
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.NewShareGlobalViewModel
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.NewShareMusicPlayerViewModel
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraState
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

@Composable
fun NewShareChooseMusicScreen(
    modifier: Modifier = Modifier,
    photoUri: Uri? = null,
    onConfirmChooseMusicClicked: (DeezerTrack) -> Unit = {},
    newShareMusicPlayerViewModel: NewShareMusicPlayerViewModel,
    newShareGlobalViewModel: NewShareGlobalViewModel
) {
    val context: Context = LocalContext.current

    val chooseMusicScreenViewModel: NewShareChooseMusicViewModel =
        viewModel(
            factory = viewModelFactory {
                initializer {
                    NewShareChooseMusicViewModel(
                        context = context.applicationContext
                    )
                }
            }
        )

    val cameraState = rememberCameraState(
        firstPosition = CameraPosition(
            target = Position(
                longitude = 2.3522,
                latitude = 48.8566
            ), zoom = 13.0
        )
    )

    val photoLocation = newShareGlobalViewModel.currentPhotoLocation

    LaunchedEffect(chooseMusicScreenViewModel.mapLoaded, photoLocation) {
        if (chooseMusicScreenViewModel.mapLoaded && photoLocation != null) {
            chooseMusicScreenViewModel.centerCameraToPosition(
                cameraState = cameraState,
                position = Position(
                    photoLocation.longitude,
                    photoLocation.latitude
                )
            )
        }
    }

    NewShareChooseMusicContent(
        modifier = modifier,
        photoUri = photoUri,
        isLoading = chooseMusicScreenViewModel.isLoading,
        errorMessage = chooseMusicScreenViewModel.errorMessage,
        tracks = chooseMusicScreenViewModel.tracks,
        selectedTrack = chooseMusicScreenViewModel.selectedTrack,
        onReceiveUpdateSearchText = { newText ->
            chooseMusicScreenViewModel.defineSearchText(newText)
        },
        searchText = chooseMusicScreenViewModel.searchText,
        onConfirmChooseMusicClicked = {
            if (chooseMusicScreenViewModel.selectedTrack != null){
                onConfirmChooseMusicClicked(chooseMusicScreenViewModel.selectedTrack!!)
            }
        },
        onSelectTrack = {
            val wasAlreadySelected =  chooseMusicScreenViewModel.selectedTrack?.id == it.id

            chooseMusicScreenViewModel.defineSelectedTrack(it)

            if (wasAlreadySelected){
                if (newShareMusicPlayerViewModel.isPlaying){
                    newShareMusicPlayerViewModel.pause()
                }
                else{
                    newShareMusicPlayerViewModel.play()
                }
            }
            else{
                newShareMusicPlayerViewModel.loadTrack(it.preview)
                newShareMusicPlayerViewModel.play()
            }
        },
        moodLocation = newShareGlobalViewModel.currentPhotoLocation,
        cameraState = cameraState,
        hasPermission = chooseMusicScreenViewModel.hasPermission,
        onMapLoadFinished = {
            chooseMusicScreenViewModel.defineMapLoaded(true)
        }
    )
}

@Preview(showBackground = true)
@Composable
fun NewShareChooseMusicScreenPreview() {
    ScaffoldApp() { innerPadding ->
        NewShareChooseMusicContent(
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NewShareChooseMusicContent(
    modifier: Modifier = Modifier,
    photoUri: Uri? = null,
    isLoading: Boolean = true,
    errorMessage: Int? = null,
    tracks: List<DeezerTrack> = emptyList(),
    selectedTrack: DeezerTrack? = null,
    onReceiveUpdateSearchText: (String) -> Unit = {},
    searchText: String = "",
    onConfirmChooseMusicClicked: () -> Unit = {},
    onSelectTrack: (DeezerTrack) -> Unit = {},
    moodLocation: MoodLocation? = null,
    cameraState: CameraState? = null,
    hasPermission: Boolean = false,
    onMapLoadFinished: () -> Unit = {}
){
    Box(
        modifier = modifier
    ){
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            ChooseMusicContainer(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .weight(1.5f),
                isLoading = isLoading,
                errorMessage = errorMessage,
                tracks = tracks,
                selectedTrack = selectedTrack,
                onUpdateSearchText = onReceiveUpdateSearchText,
                searchText = searchText,
                onSelectTrack = {
                    onSelectTrack(it)
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ){
                    PhotoTakenPrevisualisation(
                        modifier = Modifier
                            .fillMaxHeight(),
                        photoUri = photoUri
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    PreviewMoodOnMap(
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(0.8f),
                        moodLocation = moodLocation,
                        cameraState = cameraState,
                        hasPermission = hasPermission,
                        onMapLoadFinished = onMapLoadFinished
                    )
                }
            }

            CustomAppButton(
                onClick = {
                    onConfirmChooseMusicClicked()
                },
                modifier = Modifier.height(60.dp).fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Confirm Music"
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChooseMusicContainer(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: Int? = null,
    tracks: List<DeezerTrack> = emptyList(),
    selectedTrack: DeezerTrack? = null,
    onUpdateSearchText: (String) -> Unit = {},
    searchText: String = "",
    onSelectTrack: (DeezerTrack) -> Unit = {}
){
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                TextField(
                    value = searchText,
                    onValueChange = onUpdateSearchText,
                    label = {
                        Text(
                            text = stringResource(R.string.choose_music_titleorartist)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        disabledContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (isLoading) {
                    GhostTrackItem(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                else {
                    errorMessage?.let {
                        Text(
                            text = stringResource(it),
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    selectedTrack?.let {
                        Text(
                            text = stringResource(R.string.choose_music_selectionprefix) + " : " + it.title + "-" + it.artist.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    MusicPropositionsList(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        tracks = tracks,
                        onSelectTrack = onSelectTrack,
                        selectedTrack = selectedTrack
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MusicPropositionsList(
    modifier: Modifier = Modifier,
    tracks: List<DeezerTrack> = emptyList(),
    onSelectTrack: (DeezerTrack) -> Unit = {},
    selectedTrack: DeezerTrack? = null
){
    LazyColumn(
        modifier = modifier
    ) {
        items(
            items = tracks,
            key = {
                it.id
            }
        ) { track ->

            TrackItem(
                modifier = Modifier.fillMaxWidth(),
                track = track,
                onClickTrackPrevisualisation = onSelectTrack,
                selectedTrack = selectedTrack,
                onTogglePlayTrack = onSelectTrack
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                thickness = 0.5.dp
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 80)
@Composable
fun TrackItem(
    modifier: Modifier = Modifier,
    track: DeezerTrack? = null,
    onClickTrackPrevisualisation: (DeezerTrack) -> Unit = {},
    selectedTrack: DeezerTrack? = null,
    onTogglePlayTrack: (DeezerTrack) -> Unit = {}
){
    TrackPrevisualisation(
        modifier = modifier
            .height(80.dp),
        track = track,
        isPlaying =
            if (selectedTrack != null && track != null)
                selectedTrack == track
            else
                false,
        onClickTrackPrevisualisation = onClickTrackPrevisualisation,
        onTogglePlayTrack = {
            if (track != null){
                onTogglePlayTrack(track)
            }
        }
    )
}

@Preview(showBackground = true, widthDp = 400, heightDp = 80)
@Composable
fun GhostTrackItem(
    modifier: Modifier = Modifier
){
    GhostTrackPrevisualisation(
        modifier = modifier
            .height(80.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewMoodOnMap(
    modifier: Modifier = Modifier,
    moodLocation: MoodLocation? = null,
    cameraState: CameraState? = null,
    hasPermission: Boolean = false,
    onMapLoadFinished: () -> Unit = {}
){
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        if (cameraState == null) {
            return@Card
        }

        MaplibreMap(
            modifier = Modifier
                .fillMaxSize(),
            baseStyle = BaseStyle.Uri(
                "https://tiles.openfreemap.org/styles/liberty"
            ),
            cameraState = cameraState,
            onMapLoadFinished = onMapLoadFinished
        ) {
            if (hasPermission && moodLocation != null) {

                val geoJson = buildString {
                    append("""{"type":"FeatureCollection","features":[""")
                    append(
                        """{"type":"Feature","properties":{},"geometry":{"type":"Point","coordinates":[${moodLocation.longitude},${moodLocation.latitude}]}}"""
                    )
                    append("]}")
                }

                val source = rememberGeoJsonSource(
                    data = GeoJsonData.JsonString(geoJson)
                )

                val markerColor = MaterialTheme.colorScheme.primary

                CircleLayer(
                    id = "musics-layer",
                    source = source,
                    radius = const(8.dp),
                    color = const(markerColor)
                )
            }
        }
    }
}