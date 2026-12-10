package ca.uqac.cours.moodsic_projetlibre_2026.screens

import android.Manifest
import android.graphics.drawable.Icon
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import ca.uqac.cours.moodsic_projetlibre_2026.R
import ca.uqac.cours.moodsic_projetlibre_2026.components.SkeletonBox
import ca.uqac.cours.moodsic_projetlibre_2026.data.SupabaseClientProvider
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.HomeScreenViewModel
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.NewShareMusicPlayerViewModel
import coil.compose.SubcomposeAsyncImage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.debounce
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.rememberUserLocationState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.ClickResult
import org.maplibre.spatialk.geojson.Position
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person


@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    vm: HomeScreenViewModel,
    onGoToSeeMoodClicked :() -> Unit
) {
    HomeScreenContent(
        modifier = modifier,
        vm,
        onGoToSeeMoodClicked = onGoToSeeMoodClicked
    )
}

/*
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview(){
    ScaffoldApp(){
        innerPadding -> HomeScreenContent(modifier = Modifier.padding(innerPadding))
    }
}
*/

@Composable
fun HomeScreenContent(
    modifier: Modifier = Modifier,
    vm: HomeScreenViewModel,
    onGoToSeeMoodClicked :() -> Unit
) {
    MapScreen(vm, onGoToSeeMoodClicked  )
}

@Composable
fun MapScreen(
    vm: HomeScreenViewModel,
    onGoToSeeMoodClicked :() -> Unit
) {
    val cameraState = rememberCameraState(
        firstPosition = CameraPosition(
            target = Position(
                longitude = 2.3522,
                latitude = 48.8566
            ), zoom = 13.0
        )
    )
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        vm.hasPermission = result.values.any { it }
    }



    LaunchedEffect(Unit) {
        if (!vm.hasPermission) {
            launcher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }



    LaunchedEffect(cameraState) {
        snapshotFlow { cameraState.position }
            .debounce(500).collect {
                val bounds = cameraState.projection?.queryVisibleBoundingBox()
                if (bounds != null) {
                    vm.south = bounds.southwest.latitude
                    vm.north = bounds.northeast.latitude
                    vm.west = bounds.southwest.longitude
                    vm.east = bounds.northeast.longitude
                    vm.GetAllMusicOnScreen()
                }
            }
    }

    LaunchedEffect(vm.hasPermission) { vm.GetPosition(); }
    LaunchedEffect(vm.userPosition != null) { vm.CenterCamera(cameraState) }

    Box(modifier = Modifier.fillMaxSize()) {


        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty"),
            cameraState = cameraState,

            onMapClick = { _, _ ->
                vm.isShowingAMusic = false
                ClickResult.Pass
            }

        ) {
            if (vm.hasPermission) {
                val locationProvider = rememberDefaultLocationProvider()
                val locationState = rememberUserLocationState(locationProvider)


                /*
            LocationPuck(
                idPrefix = "user-location",
                locationState = locationState,
                cameraState = cameraState
            )
             */


                //Fuck les versions de librairie, ca fait un truc etrange, dcp faut faire passer en JSON direct, sinon fatal crash
                val geoJson = buildString {
                    append("""{"type":"FeatureCollection","features":[""")
                    append(vm.musicsAround.joinToString(",") { m ->
                        """{"type":"Feature","properties":{"id":"${m.id}"},"geometry":{"type":"Point","coordinates":[${m.longitude},${m.latitude}]}}"""                    })
                    append("]}")
                }


                val userGeoJson = """{"type":"FeatureCollection","features":[{"type":"Feature","properties":{},"geometry":{"type":"Point","coordinates":[${vm.userPosition?.longitude},${vm.userPosition?.latitude}]}}]}"""
                val source = rememberGeoJsonSource(data = GeoJsonData.JsonString(geoJson))
                val userSource = rememberGeoJsonSource(data = GeoJsonData.JsonString(userGeoJson))

                //Cercle invisible pr cliquer + gros que le bouton

                CircleLayer(
                    id = "musics-hitbox-layer",
                    source = source,
                    radius = const(26.dp),
                    color = const(Color.Transparent),
                    onClick = { features ->
                        vm.onMusicCliked(features.firstOrNull())
                    }
                )


                CircleLayer(
                    id = "musics-layer",
                    source = source,
                    radius = const(12.dp),
                    color = const(Color(0xFFBA2C73))    // flashy Rose
                )

                SymbolLayer(
                    id = "musics-icon-layer",
                    source = source,
                    iconImage = image(rememberVectorPainter(Icons.Default.MusicNote)),
                    iconSize = const(1f),
                    iconAllowOverlap = const(true),
                )


                CircleLayer(
                    id = "user-layer",
                    source = userSource,
                    radius = const(10.dp),
                    color = const(Color(0xFF6D3B47))    // purple
                )

                SymbolLayer(
                    id = "character-user-layer",
                    source = userSource,
                    iconImage = image(rememberVectorPainter(Icons.Default.Person)),
                    iconSize = const(0.8f),
                    iconAllowOverlap = const(true),
                )
            }
        }

        if (vm.isShowingAMusic){

            //Bulle d'info sur musique
            val cameraPosition = cameraState.position

            val music = vm.musicShown
            if (music != null) {
                val dpOffset = remember(cameraPosition, music) {
                    vm.GetScreenPositionWithWorldPosition(
                        Position(longitude = music.longitude, latitude = music.latitude),
                        cameraState
                    )
                }
                if (dpOffset != null) MapBubble(
                    dpOffset,
                    vm,
                    onBubbleClicked = {
                        onGoToSeeMoodClicked()
                    }
                )
            }

            Box(
                modifier = Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        MaterialTheme.colorScheme.surface,
                        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    )
                    .padding(16.dp)
            )
            {
                SimpleTrackPrevisualisation(
                    modifier = Modifier.fillMaxSize(),
                    title = vm.musicShown?.track_title ?: stringResource(R.string.NoMusic),
                    artistName = vm.musicShown?.artist_name ?: stringResource(R.string.NoMusic),
                    albumCover = vm.musicShown?.album_cover_url ?: "",
                    isPlaying = false,
                    onTogglePlayTrack = {
                        onGoToSeeMoodClicked()
                    },
                    onClickTrackPrevisualisation = {
                        onGoToSeeMoodClicked()
                    }
                )

                LaunchedEffect(vm.musicShown?.photo_url) {
                    vm.musicShown?.photo_url?.let { url ->
                        vm.stockPictureUrl(url)
                    }
                }
            }
        }
    }
}
@Composable
fun MapBubble(position: DpOffset, vm : HomeScreenViewModel, onBubbleClicked: () -> Unit) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.onSizeChanged { size = it }.offset(
            x = position.x - with(density) { (size.width / 2).toDp() },
            y = position.y - with(density) { size.height.toDp() } - 12.dp
        )
    ) {
        Box(
            Modifier
                .background(
                MaterialTheme.colorScheme.surface,
                RoundedCornerShape(12.dp)
                )
                .padding(8.dp)
        ) {
            when {
                vm.isStockingPictureUrl -> {
                    SkeletonBox(
                        modifier = Modifier
                            .width(96.dp)
                            .height(120.dp)
                    )
                }

                vm.PictureUrl.isNotBlank() -> {
                    SubcomposeAsyncImage(
                        model = vm.PictureUrl,
                        contentDescription = "Photo du mood",
                        modifier = Modifier
                            .width(96.dp)
                            .height(120.dp)
                            .clickable{
                                onBubbleClicked()
                            },
                        contentScale = ContentScale.Crop,

                        loading = {
                            SkeletonBox(
                                modifier = Modifier.fillMaxSize()
                            )
                        },

                        error = {
                            Image(
                                painter = painterResource(R.drawable.placeholder),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        },

                        onError = {
                            Log.e(
                                "IMG",
                                "Erreur Coil : ${it.result.throwable}"
                            )
                        },

                        onSuccess = {
                            Log.d("IMG", "Photo chargée !")
                        }
                    )
                }
            }
        }
    }
}
