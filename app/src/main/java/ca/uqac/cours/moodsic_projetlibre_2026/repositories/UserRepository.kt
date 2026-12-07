package ca.uqac.cours.moodsic_projetlibre_2026.repositories

import ca.uqac.cours.moodsic_projetlibre_2026.data.SupabaseClientProvider
import ca.uqac.cours.moodsic_projetlibre_2026.data.mood.UserDto
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

class UserRepository {

    suspend fun addUser(user : UserDto){
        SupabaseClientProvider.client.from("Users").insert(user)
    }

    suspend fun getUser(id : String) : UserDto? {
       return SupabaseClientProvider.client.from("Users").select(columns = Columns.list("id" , "pseudo" , "nb_created_mood", "profil_picture_url") )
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
}