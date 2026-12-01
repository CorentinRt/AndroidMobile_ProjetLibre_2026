package ca.uqac.cours.moodsic_projetlibre_2026.ui.theme.viewmodels

import android.app.Application
import android.content.Context
import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.DpOffset
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uqac.cours.moodsic_projetlibre_2026.ui.theme.datas.mood.MoodDto
import ca.uqac.cours.moodsic_projetlibre_2026.ui.theme.repositories.MoodRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.json.JSONObject
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraState
import org.maplibre.compose.util.ClickResult
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position
import java.net.URL

class HomeScreenViewModel(application: Application) : AndroidViewModel(application) {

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

    var isShowingAMusic :Boolean by mutableStateOf(false)
    var musicShown by mutableStateOf<MoodDto?>(null)

    private var musicPlayer: MediaPlayer? = null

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
            Log.e("MUSIC", "lecture de : $url")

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
    //=====================
}

