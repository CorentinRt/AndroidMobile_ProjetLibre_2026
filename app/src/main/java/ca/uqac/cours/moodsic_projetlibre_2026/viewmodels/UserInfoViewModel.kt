package ca.uqac.cours.moodsic_projetlibre_2026.viewmodels

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Log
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
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter


class UserInfoViewModel : ViewModel() {

    val userRepository = UserRepository()

    val userId : String? by mutableStateOf( SupabaseClientProvider.client.auth.currentUserOrNull()?.id)
    var user : UserDto? by mutableStateOf(null)

    var userPhotoUri by mutableStateOf<Uri?>(null)
    var selectedImageUri by mutableStateOf<Uri?>(null)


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

    suspend fun squareBytesFromUri(context: Context, uri: Uri): ByteArray? =
        withContext(Dispatchers.IO) {
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            } ?: return@withContext null

            val side = minOf(bitmap.width, bitmap.height)
            val x = (bitmap.width - side) / 2
            val y = (bitmap.height - side) / 2
            val square = Bitmap.createBitmap(bitmap, x, y, side, side)

            ByteArrayOutputStream().use { out ->
                square.compress(Bitmap.CompressFormat.JPEG, 85, out)
                out.toByteArray()
            }
        }

    private fun openInputStream(uri: Uri?) {}


    fun ModifyPdp(context: Context) {
        val uri = selectedImageUri ?: return
        val id = userId ?: return
        val path = "${id}avatar.jpg"

        viewModelScope.launch {
            try {
                val bytes = squareBytesFromUri(context, uri)
                if (bytes == null) { return@launch }

                val bucket = SupabaseClientProvider.client.storage.from("GroupPictureBucket")
                bucket.upload(path, bytes) { upsert = true }

                val publicUrl = bucket.publicUrl(path) + "?t=${System.currentTimeMillis()}"

                userPhotoUri = publicUrl.toUri()
                user = user?.copy(profil_picture_url = publicUrl)

                SupabaseClientProvider.client.from("Users").update({ set("profil_picture_url", publicUrl) })
                    {
                        filter { eq("id", id) }
                    }
            } catch (e: Exception) {
                Log.e("modifyPdp", "Erreur", e)
            }
        }
    }
}