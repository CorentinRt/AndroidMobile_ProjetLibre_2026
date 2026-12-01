package ca.uqac.cours.moodsic_projetlibre_2026.viewmodels

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import ca.uqac.cours.moodsic_projetlibre_2026.datas.mood.MoodLocation
import ca.uqac.cours.moodsic_projetlibre_2026.deezer.DeezerTrack

class NewShareGlobalViewModel: ViewModel() {

    var currentPhotoTakenUri: Uri? by mutableStateOf(null)
        private set

    var currentSelectedTrack: DeezerTrack? by mutableStateOf(null)
        private set

    var currentPhotoLocation by mutableStateOf<MoodLocation?>(null)
        private set

    fun defineCurrentPhotoTakenUri(photoTakenUri: Uri){
        this.currentPhotoTakenUri = photoTakenUri
    }

    fun defineCurrentSelectedTrack(selectedTrack: DeezerTrack){
        this.currentSelectedTrack = selectedTrack
    }

    fun defineCurrentPhotoLocation(location: MoodLocation?) {
        this.currentPhotoLocation = location
    }
}