package ca.uqac.cours.moodsic_projetlibre_2026.viewmodels

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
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
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter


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


    @RequiresApi(Build.VERSION_CODES.O)
    fun formatDate(createdAt: String?): String? {
        if (createdAt == null) return null
        return try {
            OffsetDateTime.parse(createdAt)
                .toLocalDate()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        } catch (e: Exception) {
            null
        }
    }


    fun ModifyPdp(){

    }


}