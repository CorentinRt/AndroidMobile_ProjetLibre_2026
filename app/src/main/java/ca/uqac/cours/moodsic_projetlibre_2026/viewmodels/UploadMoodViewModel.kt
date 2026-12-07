package ca.uqac.cours.moodsic_projetlibre_2026.viewmodels

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.uqac.cours.moodsic_projetlibre_2026.data.SupabaseClientProvider
import ca.uqac.cours.moodsic_projetlibre_2026.data.mood.MoodLocation
import ca.uqac.cours.moodsic_projetlibre_2026.deezer.DeezerTrack
import ca.uqac.cours.moodsic_projetlibre_2026.repositories.MoodRepository
import ca.uqac.cours.moodsic_projetlibre_2026.repositories.UserRepository
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

class UploadMoodViewModel(
    context: Context
): ViewModel() {

    val userRepository = UserRepository();

    private val repository = MoodRepository(context)

    var isLoading = mutableStateOf(false)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    var isUploaded = mutableStateOf(false)
        private set

    fun uploadMood(
        photoUri: Uri,
        track: DeezerTrack,
        location: MoodLocation
    ){
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            isUploaded.value = false
            val userId = SupabaseClientProvider.client.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("Pas d'user connecté après authentification")

            try {
                repository.createMood(
                    photoUri = photoUri,
                    track = track,
                    location = location
                )
                userRepository.incrementCreatedMood(userId);
                isUploaded.value = true

            } catch (e: Exception) {
                Log.e("UploadMood", "Erreur", e)
                errorMessage.value = e.message ?: "Error : ..."
            } finally {
                isLoading.value = false

            }
        }
    }
}