package ca.uqac.cours.moodsic_projetlibre_2026.data

import ca.uqac.cours.moodsic_projetlibre_2026.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClientProvider {

    val client = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_ANON_KEY
    ) {
        install(Auth){
            scheme = "monapp"
            host = "login"
        }
        install(Postgrest)
        install(Storage)
    }
}