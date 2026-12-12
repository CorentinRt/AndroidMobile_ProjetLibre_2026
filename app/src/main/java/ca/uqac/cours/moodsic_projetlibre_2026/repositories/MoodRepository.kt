package ca.uqac.cours.moodsic_projetlibre_2026.repositories

import android.content.Context
import android.net.Uri
import io.github.jan.supabase.postgrest.query.Columns
import ca.uqac.cours.moodsic_projetlibre_2026.data.SupabaseClientProvider
import ca.uqac.cours.moodsic_projetlibre_2026.data.mood.MoodDto
import ca.uqac.cours.moodsic_projetlibre_2026.data.mood.MoodLocation
import ca.uqac.cours.moodsic_projetlibre_2026.deezer.DeezerTrack
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class MoodRepository(
    private val context: Context
){
    suspend fun createMood(
        photoUri: Uri,
        track: DeezerTrack,
        location: MoodLocation
    ) = withContext(Dispatchers.IO) {
        val bytes = context.contentResolver
            .openInputStream(photoUri)
            ?.use {
                it.readBytes()
            } ?: throw Exception("Error : Photo Lecture Impossible !")

        val fileName = "${UUID.randomUUID()}.jpg"

        SupabaseClientProvider.client.storage
            .from("mood-photos")
            .upload(fileName, bytes)

        val mood = MoodDto(
            id = null,
            user_id = SupabaseClientProvider.client.auth.currentUserOrNull()?.id ?: "",
            photo_url = fileName,
            track_id = track.id,
            track_title = track.title,
            artist_name = track.artist.name,
            album_cover_url = track.album.cover,
            preview_url = track.preview,
            latitude = location.latitude,
            longitude = location.longitude
        )

        SupabaseClientProvider.client
            .from("moods")
            .insert(mood)
    }



    suspend fun GetMusicIn(south: Double, north: Double, west: Double, east: Double): List<MoodDto> {
        return SupabaseClientProvider.client.from("moods")
            .select(columns = Columns.list("id", "user_id", "photo_url", "track_id", "track_title", "artist_name", "album_cover_url", "preview_url" , "latitude", "longitude", )) {
                filter {
                    gte("latitude", south)
                    lte("latitude", north)
                    gte("longitude", west)
                    lte("longitude", east)
                }
                limit(50)
            }
            .decodeList<MoodDto>()
    }
}