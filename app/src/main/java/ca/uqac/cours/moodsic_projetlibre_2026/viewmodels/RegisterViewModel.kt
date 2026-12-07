package ca.uqac.cours.moodsic_projetlibre_2026.viewmodels

import android.content.Context
import android.util.Log


import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.credentials.CustomCredential
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.uqac.cours.moodsic_projetlibre_2026.data.SupabaseClientProvider
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import ca.uqac.cours.moodsic_projetlibre_2026.BuildConfig
import ca.uqac.cours.moodsic_projetlibre_2026.data.mood.UserDto
import ca.uqac.cours.moodsic_projetlibre_2026.repositories.UserRepository
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {
    val userRepository = UserRepository();

    var email by mutableStateOf("")
    var mdp by mutableStateOf("")

    var isLoggedIn by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun signUp(emailSaisi: String, mdpSaisi: String, onGoToHome: () -> Unit) {
        Log.d("AUTH", "signUp cliqué, email=$emailSaisi, mdp=$mdpSaisi")
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try{
                SupabaseClientProvider.client.auth.signUpWith(Email) {
                    email = emailSaisi
                    password = mdpSaisi
                }
                createUserIfNeeded()

                isLoggedIn = true
                onGoToHome()
            }
            catch (e: Exception) {
                Log.e("AUTH", "signUp failed", e)
                errorMessage = e.message
            }
            finally {
                isLoading = false
            }
        }
    }


    fun signIn(emailSaisi: String, mdpSaisi: String , onGoToHome: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try{
                SupabaseClientProvider.client.auth.signInWith(Email) {
                    email = emailSaisi
                    password = mdpSaisi
                }

                isLoggedIn = true
                onGoToHome()
            }
            catch (e: Exception) {
                errorMessage = e.message
            }
            finally {
                isLoading = false
            }
        }
    }


    fun signInWithGoogle(context: Context, onGoToHome: () -> Unit) {
        viewModelScope.launch {
            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = CredentialManager.create(context)
                    .getCredential(context = context, request = request)

                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken

                    SupabaseClientProvider.client.auth.signInWith(IDToken) {
                        this.idToken = idToken
                        provider = Google
                    }
                    createUserIfNeeded()
                    isLoggedIn = true
                    onGoToHome();
                }
            } catch (e: GetCredentialException) {
                errorMessage = "Connexion annulée ou impossible"
            } catch (e: Exception) {
                errorMessage = e.message
            }
        }
    }


    private suspend fun createUserIfNeeded() {
        val userId = SupabaseClientProvider.client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Pas d'user connecté après authentification")

        if (userRepository.getUser(userId) == null) {
            userRepository.addUser(UserDto(id = userId, nb_created_mood = 0,  pseudo = "undefined", profil_picture_url = null))
        }
    }


}