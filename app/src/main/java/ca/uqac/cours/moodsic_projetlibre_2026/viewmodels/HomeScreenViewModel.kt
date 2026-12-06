package ca.uqac.cours.moodsic_projetlibre_2026.viewmodels

import android.app.Application
import android.content.Context
import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.DpOffset
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ca.uqac.cours.moodsic_projetlibre_2026.Datastore.positionDS
import ca.uqac.cours.moodsic_projetlibre_2026.data.mood.MoodDto
import ca.uqac.cours.moodsic_projetlibre_2026.repositories.MoodRepository
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.json.JSONObject
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraState
import org.maplibre.compose.util.ClickResult
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.Position
import java.net.URL

class HomeScreenViewModel(application: Application) : AndroidViewModel(application) {

    val positionDataStore : positionDS = positionDS()


    val context: Context = application.applicationContext

    var hasPermission by mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)

    var userPosition by  mutableStateOf<Position?>(null)

    var south by mutableStateOf(0.0)
    var west by mutableStateOf(0.0)
    var north by mutableStateOf(0.0)
    var east by mutableStateOf(0.0)

    val moodRepo: MoodRepository = MoodRepository(context)



    //points d'interet
    var musicsAround by mutableStateOf<List<MoodDto>>(emptyList())

    //Affichage Music seleted
    var PictureUrl by mutableStateOf("")

    var isShowingAMusic :Boolean by mutableStateOf(false)
    var musicShown by mutableStateOf<MoodDto?>(null)
    var isPlaying : Boolean by mutableStateOf(false)


    private var musicPlayer: MediaPlayer? = null

    //Recup position avant première rep du GPS
    init {
        viewModelScope.launch {
            if (userPosition == null) {
                positionDataStore.getPosition(context)?.let { (lon, lat) ->
                    if (userPosition == null) {
                        userPosition = Position(longitude = lon, latitude = lat)
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun GetPosition() {
        if (!hasPermission) return
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
            .setMinUpdateDistanceMeters(1.5f) //Empeche qu'à chaque frame le position soit décalé un tout petit peu, horrible sinon
            .build()
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let {
                    userPosition = Position(longitude = it.longitude, latitude = it.latitude)
                    userPosition?.let { pos->
                        viewModelScope.launch {
                            positionDataStore.savePosition(latitude = pos.latitude, longitude = pos.longitude , context = context)
                        }
                    }
                }
            }
        }

        LocationServices.getFusedLocationProviderClient(context)
            .requestLocationUpdates(request, callback, Looper.getMainLooper())
    }

    suspend fun CenterCamera(cameraState : CameraState){
        userPosition?.let { cameraState.animateTo(CameraPosition(target = it, zoom = 16.0)) }
    }



    fun GetAllMusicOnScreen(){
        val hauteur = north - south
        val largeur = east - west
        val marge = 0.5

        val southMarged = (south - hauteur * marge).coerceAtLeast(-90.0)
        val northMarged = (north + hauteur * marge).coerceAtMost(90.0)
        val westMarged = west - largeur * marge
        val eastMarged = east + largeur * marge

        viewModelScope.launch {
            try {
                musicsAround = moodRepo.GetMusicIn(southMarged, northMarged, westMarged, eastMarged)
                Log.e("MUSIC", "reçu ${musicsAround.size} musiques")
            } catch (e: Exception) {
                Log.e("MUSIC", "échec du chargement", e)
            }
        }

    }


    fun onMusicCliked(feature: Feature<*, JsonObject?>?): ClickResult {
        Log.d("CLICK", "hitbox: feature=$feature")
        val id = feature?.properties?.get("id")?.jsonPrimitive?.content
        val music = musicsAround.firstOrNull { it.id == id }

        if (music != null) {
            musicShown = music
            isShowingAMusic = true
        }
        return ClickResult.Consume
    }

    //== A partir de là, j'ai vbe code ça, il est 3h
    //Le prob c'est que les liens preview periment après 24h, donc faut reformer une url
    //à partir de celle qu'on avait et clairement aps les connaissances pour faire ça là
    //Je reviens clean ça ensuite mais là, je dois dormir et au moins ça marche pour les test de demain ^^'

    private suspend fun fetchFreshPreview(trackId: Long): String? = withContext(Dispatchers.IO) {
        try {
            val json = URL("https://api.deezer.com/track/$trackId").readText()
            JSONObject(json).optString("preview").takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            Log.e("MUSIC", "échec Deezer : $e")
            null
        }
    }

    fun playMusic() {
        val trackId = musicShown?.track_id ?: return
        viewModelScope.launch {
            val url = fetchFreshPreview(trackId) ?: return@launch

            musicPlayer?.release()
            musicPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setOnPreparedListener { it.start() }
                setOnErrorListener { _, what, extra ->
                    Log.e("MUSIC", "erreur MediaPlayer what=$what extra=$extra")
                    true
                }
                setDataSource(url)
                prepareAsync()
            }
        }
    }

    fun GetScreenPositionWithWorldPosition(position : Position, cameraState : CameraState) : DpOffset? {
        return cameraState.projection?.screenLocationFromPosition(Position(longitude = position.longitude, latitude = position.latitude))
    }


}

