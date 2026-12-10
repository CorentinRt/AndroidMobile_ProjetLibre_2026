package ca.uqac.cours.moodsic_projetlibre_2026.data.mood

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id : String? = null,
    var pseudo : String = "",
    val nb_created_mood : Long? = 0,
    val created_at: String? = null,
    var profil_picture_url : String? = "",

    )