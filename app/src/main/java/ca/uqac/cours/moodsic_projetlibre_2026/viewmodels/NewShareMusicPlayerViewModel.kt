package ca.uqac.cours.moodsic_projetlibre_2026.viewmodels

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

class NewShareMusicPlayerViewModel(context: Context): ViewModel() {

    val player = ExoPlayer.Builder(context).build().apply {
        repeatMode = Player.REPEAT_MODE_ONE
    }

    fun play() {
        if (player.mediaItemCount > 0) {
            player.play()
        }
    }

    var isPlaying by mutableStateOf(false)
        private set

    var isFetchingTrack by mutableStateOf(false)
        private set

    var currentTrackPreviewUrl: String? = null

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(playing: Boolean) {
            isPlaying = playing
        }
    }

    init {
        player.addListener(listener)
    }

    fun pause() {
        player.pause()
    }

    fun loadTrack(trackPreviewUrl: String){
        if (trackPreviewUrl.isBlank())
            return

        if (currentTrackPreviewUrl == trackPreviewUrl && player.mediaItemCount > 0)
            return

        player.pause()
        player.clearMediaItems()

        currentTrackPreviewUrl = trackPreviewUrl

        player.setMediaItem(MediaItem.fromUri(trackPreviewUrl))
        player.prepare()
    }

    override fun onCleared() {
        player.removeListener(listener)
        player.release()
        super.onCleared()
    }

    private suspend fun fetchFreshPreview(trackId: Long): String? = withContext(Dispatchers.IO) {
        try {
            val json = URL("https://api.deezer.com/track/$trackId").readText()
            JSONObject(json).optString("preview").takeIf {
                it.isNotBlank()
            }

        } catch (e: Exception) {
            Log.e("MUSIC", "échec Deezer : $e")
            null
        }
    }

    fun fetchUrlAndLoadAndPlay(trackId: Long?) {
        if (trackId == null)
            return

        viewModelScope.launch {
            isFetchingTrack = true

            val url = fetchFreshPreview(trackId)

            isFetchingTrack = false

            if (url == null){
                return@launch
            }

            loadTrack(url)
            play()
        }
    }
}