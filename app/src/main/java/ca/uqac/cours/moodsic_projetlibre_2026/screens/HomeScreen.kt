package ca.uqac.cours.moodsic_projetlibre_2026.screens

import android.Manifest
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import ca.uqac.cours.moodsic_projetlibre_2026.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ca.uqac.cours.moodsic_projetlibre_2026.components.SkeletonBox
import ca.uqac.cours.moodsic_projetlibre_2026.data.SupabaseClientProvider
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.HomeScreenViewModel
import coil.compose.AsyncImage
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
    LaunchedEffect(vm.userPosition) { vm.CenterCamera(cameraState) }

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

                val source = rememberGeoJsonSource(
                    data = GeoJsonData.JsonString(geoJson)
                )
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
                    color = const(Color.Red)
                )
            }

        }

        if (vm.isShowingAMusic){
            Box(
                modifier = Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(Color.White, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .padding(16.dp)
            )
            {
                Column(modifier = Modifier.fillMaxSize()) {
                    Text(vm.musicShown?.track_title ?: stringResource(R.string.NoMusic))
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(modifier = Modifier.fillMaxSize()) {

                        if (vm.musicShown?.photo_url != null){
                            val url = SupabaseClientProvider.client.storage.from("mood-photos").publicUrl(
                                vm.musicShown!!.photo_url)

                            SubcomposeAsyncImage(
                                model = url,
                                contentDescription = null,
                                modifier = Modifier.weight(25f).fillMaxHeight().padding(horizontal = 4.dp, vertical = 3.dp),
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
                                modifier = Modifier.weight(25f).fillMaxHeight().padding(horizontal = 4.dp , vertical = 3.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(25f).fillMaxHeight().padding(horizontal = 4.dp , vertical = 3.dp )){
                            Text(stringResource(R.string.track_title))
                            Text(stringResource(R.string.artist))
                        }
                        Column(modifier = Modifier.weight(50f).fillMaxHeight().padding(horizontal = 4.dp , vertical = 3.dp )) {
                            Row()
                            {
                                Button(onClick = { vm.playMusic() }) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Lire l'aperçu"
                                    )
                                }
                                Button(onClick = onGoToSeeMoodClicked){
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = "ouvrir Mood"
                                    )
                                }
                            }


                            Text(stringResource(R.string.track_title))
                            Text(stringResource(R.string.artist))
                        }
                    }
                }
            }
        }
    }
}