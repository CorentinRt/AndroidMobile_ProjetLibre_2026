package ca.uqac.cours.moodsic_projetlibre_2026.viewmodels

import android.net.Uri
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
import io.ktor.util.collections.getValue
import kotlinx.coroutines.launch

class UserInfoViewModel : ViewModel() {

    val userRepository = UserRepository()

    val userId : String? by mutableStateOf( SupabaseClientProvider.client.auth.currentUserOrNull()?.id)
    var user : UserDto? by mutableStateOf(null)

    var userPhotoUri : Uri? = null
    init {
        viewModelScope.launch{
            user = userRepository.getUser(userId)
            userPhotoUri = user?.profil_picture_url?.takeIf { it.isNotBlank() }?.toUri()
        }
    }

    var isModifyingPseudo : Boolean by mutableStateOf(false)
    var pseudoTyped : String by mutableStateOf("")

    fun OnConfirm(pseudoTyped : String? ){
        if (pseudoTyped != null && user != null){
            var newUser = user!!.copy()
            newUser?.pseudo = pseudoTyped
            viewModelScope.launch {
                userRepository.updateUser(newUser)
                user = userRepository.getUser(userId)
                isModifyingPseudo = false
            }
        }
    }
}