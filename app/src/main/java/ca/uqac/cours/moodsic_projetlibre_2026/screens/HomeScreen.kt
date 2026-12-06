package ca.uqac.cours.moodsic_projetlibre_2026.screens

import android.Manifest
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import ca.uqac.cours.moodsic_projetlibre_2026.R
import ca.uqac.cours.moodsic_projetlibre_2026.components.SkeletonBox
import ca.uqac.cours.moodsic_projetlibre_2026.data.SupabaseClientProvider
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.HomeScreenViewModel
import coil.compose.SubcomposeAsyncImage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.debounce
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.rememberUserLocationState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.ClickResult
import org.maplibre.spatialk.geojson.Position


@Composable
fun HomeScreen(modifier: Modifier = Modifier, vm: HomeScreenViewModel, onGoToSeeMoodClicked :() -> Unit) {
    HomeScreenContent(modifier = modifier, vm , onGoToSeeMoodClicked )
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
fun HomeScreenContent(modifier: Modifier = Modifier, vm: HomeScreenViewModel,onGoToSeeMoodClicked :() -> Unit ) {
    MapScreen(vm, onGoToSeeMoodClicked  )
}

@Composable
fun MapScreen(vm: HomeScreenViewModel, onGoToSeeMoodClicked :() -> Unit) {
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
                    radius = const(24.dp),
                    color = const(Color.Transparent),
                    onClick = { features ->
                        vm.onMusicCliked(features.firstOrNull())
                    }
                )

                CircleLayer(
                    id = "musics-layer",
                    source = source,
                    radius = const(8.dp),
                    color = const(Color(0xFFBA2C73))    // flashy Rose
                )

                CircleLayer(
                    id = "user-layer",
                    source = userSource,
                    radius = const(8.dp),
                    color = const(Color(0xFF6D3B47))    // purple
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
                if (dpOffset != null) MapBubble(dpOffset, vm)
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
                Column(modifier = Modifier.fillMaxSize()) {
                    Text(
                        vm.musicShown?.track_title ?: stringResource(R.string.NoMusic),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(modifier = Modifier.fillMaxSize()) {

                        if (vm.musicShown?.photo_url != null){
                            vm.PictureUrl = SupabaseClientProvider.client.storage.from("mood-photos").publicUrl(
                                vm.musicShown!!.photo_url)

                            SubcomposeAsyncImage(
                                model = vm.musicShown!!.album_cover_url,
                                contentDescription = null,
                                modifier = Modifier.fillMaxHeight().aspectRatio(1f).padding(horizontal = 4.dp, vertical = 3.dp),
                                contentScale = ContentScale.Crop,
                                loading = { SkeletonBox(modifier = Modifier.fillMaxSize()) },
                                error = { Image(painter = painterResource(R.drawable.placeholder), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) },
                                onError = { Log.e("IMG", "erreur Coil : ${it.result.throwable}") },
                                onSuccess = { Log.d("IMG", "image chargée") }
                            )
                        }
                        else {
                            Image(
                                painter = painterResource(R.drawable.placeholder),
                                contentDescription = null,
                                modifier = Modifier.aspectRatio(1f).fillMaxHeight().padding(horizontal = 4.dp , vertical = 3.dp)
                            )
                        }


                        Column(modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = 4.dp , vertical = 3.dp )){
                            Text(
                                if (vm.musicShown != null){
                                    vm.musicShown!!.track_title
                                }
                                else{
                                    stringResource(R.string.track_title)
                                },
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                if (vm.musicShown != null){
                                    vm.musicShown!!.artist_name
                                }
                                else{
                                    stringResource(R.string.artist)
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(2f).fillMaxHeight().padding(horizontal = 4.dp , vertical = 3.dp )) {
                            Row( modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically)
                            {
                                Button(modifier = Modifier.weight(1f) , onClick = onGoToSeeMoodClicked, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary), contentPadding = PaddingValues(12.dp)) {
                                    Icon(modifier = Modifier.fillMaxSize().aspectRatio(1f) ,  imageVector = Icons.Filled.Add, contentDescription = "ouvrir Mood") }

                                Spacer(modifier = Modifier.weight(0.2f))

                                if (vm.isPlaying) LinearProgressIndicator(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                                    else Box(modifier = Modifier.weight(1f))

                                Spacer(modifier = Modifier.weight(0.2f))

                                Button(modifier = Modifier.weight(1f) , onClick = { vm.isPlaying = true ; vm.playMusic() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary), contentPadding = PaddingValues(12.dp)) {
                                    Icon(modifier = Modifier.fillMaxSize() ,imageVector = Icons.Filled.PlayArrow, contentDescription = "Lire l'aperçu") }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun MapBubble(position: DpOffset, vm : HomeScreenViewModel) {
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
            Modifier.background(
                MaterialTheme.colorScheme.surface,
                RoundedCornerShape(12.dp)).padding(8.dp)
        ) {
            SubcomposeAsyncImage(
                model = vm.PictureUrl,
                contentDescription = null,
                modifier = Modifier.size(120.dp)  .padding(horizontal = 4.dp, vertical = 3.dp),
                contentScale = ContentScale.Crop,
                loading = { SkeletonBox(modifier = Modifier.fillMaxSize()) },
                error = { Image(painter = painterResource(R.drawable.placeholder), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) },
                onError = { Log.e("IMG", "erreur Coil : ${it.result.throwable}") },
                onSuccess = { Log.d("IMG", "image chargée") }
            )
        }
    }
}
