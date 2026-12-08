package com.example.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseConfig {
    const val SUPABASE_URL = "https://urufzbipweojcyotpvpz.supabase.co"
    const val SUPABASE_PUBLISHABLE_KEY = "sb_publishable_kBa1OQx0hhC69xZOxxJ9Fg_lnX2p10m"

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Auth) {
                autoLoadFromStorage = true
                alwaysAutoRefresh = true
                scheme = "parkflow"
                host = "auth"
            }
            install(Postgrest)
        }
    }
}
