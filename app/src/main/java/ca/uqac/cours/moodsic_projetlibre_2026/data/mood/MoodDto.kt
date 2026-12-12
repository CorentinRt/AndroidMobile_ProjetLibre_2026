package ca.uqac.cours.moodsic_projetlibre_2026.data.mood

import kotlinx.serialization.Serializable

@Serializable
data class MoodDto(
    val id : String? = null,
    val user_id : String? = null,
    val photo_url: String,
    val track_id: Long?,
    val track_title: String,
    val artist_name: String,
    val album_cover_url: String?,
    val preview_url: String?,
    val latitude: Double,
    val longitude: Double
)