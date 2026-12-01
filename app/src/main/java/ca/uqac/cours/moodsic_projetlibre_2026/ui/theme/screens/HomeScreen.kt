package ca.uqac.cours.moodsic_projetlibre_2026.ui.theme.screens

import android.Manifest
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ca.uqac.cours.moodsic_projetlibre_2026.ui.theme.components.ScaffoldApp
import ca.uqac.cours.moodsic_projetlibre_2026.ui.theme.viewmodels.HomeScreenViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.location.LocationPuck
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.rememberUserLocationState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Position
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomeScreen(modifier: Modifier = Modifier, vm: HomeScreenViewModel) {
    HomeScreenContent(modifier = modifier, vm)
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
fun HomeScreenContent(modifier: Modifier = Modifier, vm: HomeScreenViewModel) {
    MapScreen(vm)
}

@Composable
fun MapScreen(vm: HomeScreenViewModel) {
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
        Log.d("LOC", "résultat de la demande : $result")
        vm.hasPermission = result.values.any { it }
    }



    LaunchedEffect(Unit) {
        if (!vm.hasPermission) {
            Log.d("LOC", "lancement de la demande")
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

        if (vm.isShowingAMusic)
        Box(
            modifier = Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(120.dp)
                .background(Color.White, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .padding(16.dp)
        ) {
            Text(vm.musicShown?.track_title ?: "pas de music")
        }
    }
}