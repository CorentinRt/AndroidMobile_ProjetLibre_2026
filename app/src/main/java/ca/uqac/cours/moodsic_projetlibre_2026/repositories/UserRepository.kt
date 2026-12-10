package ca.uqac.cours.moodsic_projetlibre_2026.repositories

import android.util.Log
import ca.uqac.cours.moodsic_projetlibre_2026.data.SupabaseClientProvider
import ca.uqac.cours.moodsic_projetlibre_2026.data.mood.UserDto
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

class UserRepository {

    suspend fun addUser(user : UserDto){
        SupabaseClientProvider.client.from("Users").insert(user)
    }

    suspend fun getUser(id: String?) : UserDto? {
        if (id == null) return null
       return SupabaseClientProvider.client.from("Users").select(columns = Columns.list("id" , "pseudo" , "nb_created_mood", "created_at" , "profil_picture_url") )
        {
            filter {
                eq("id", id)
            }
        }.decodeSingleOrNull<UserDto>()
    }

    suspend fun updateUser(user: UserDto) {
        if (user.id != null)
        {
            SupabaseClientProvider.client.from("Users").update(user) {
                select()
                filter { eq("id", user.id) }
            }.decodeSingle<UserDto>()
        }
    }
    suspend fun incrementCreatedMood(userId: String) {
        val user = getUser(userId)
        if (user == null) {
            Log.e("UserRepo", "getUser a renvoyé null pour $userId (RLS SELECT ? ligne absente ?)")
            return
        }
        val updated = user.copy(nb_created_mood = (user.nb_created_mood ?: 0) + 1)
        Log.d("UserRepo", "Update vers ${updated.nb_created_mood}")
        updateUser(updated)
    }
}