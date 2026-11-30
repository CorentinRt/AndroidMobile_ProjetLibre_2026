package ca.uqac.cours.moodsic_projetlibre_2026.ui.theme.viewmodels

import android.app.Application
import android.content.Context
import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraState
import org.maplibre.spatialk.geojson.Position

class HomeScreenViewModel(application: Application) : AndroidViewModel(application) {

    val context: Context = application.applicationContext

    var hasPermission by mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)

    var userPosition by  mutableStateOf<Position?>(null)

    var southCorner by mutableStateOf(0.0)
    var westCorner by mutableStateOf(0.0)
    var northCorner by mutableStateOf(0.0)
    var eastCorner by mutableStateOf(0.0)


    @SuppressLint("MissingPermission")
    suspend fun GetPosition(){
        if (hasPermission) {

            LocationServices.getFusedLocationProviderClient(context)
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { loc ->
                    Log.d("LOC", "position reçue : $loc")
                    loc?.let { userPosition = Position(longitude = it.longitude, latitude = it.latitude) }
                }
                .addOnFailureListener { Log.e("LOC", "échec localisation", it) }
            }
        }

    suspend fun CenterCamera(cameraState : CameraState){
        userPosition?.let { cameraState.animateTo(CameraPosition(target = it, zoom = 16.0)) }
    }



    //suspend :fun GetAllMusicOnM
}
