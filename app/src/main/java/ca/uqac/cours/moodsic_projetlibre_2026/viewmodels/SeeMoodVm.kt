package ca.uqac.cours.moodsic_projetlibre_2026.viewmodels

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.uqac.cours.moodsic_projetlibre_2026.data.SupabaseClientProvider
import ca.uqac.cours.moodsic_projetlibre_2026.data.mood.UserDto
import ca.uqac.cours.moodsic_projetlibre_2026.repositories.UserRepository
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

class SeeMoodVm: ViewModel() {

    val userRepository = UserRepository()

    var userId : String? = ""
    var user : UserDto? by mutableStateOf(null)

    fun getUser(){
        viewModelScope.launch {
            try {
                user = userRepository.getUser(userId)
            } catch (e: Exception) {
                Log.e("Test", "getUser a échoué : ${e.message}", e)
                user = null
            }
        }
    }
}