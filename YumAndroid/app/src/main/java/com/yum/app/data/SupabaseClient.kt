package com.yum.app.data

import com.yum.app.BuildConfig
import io.github.jan_tennert.supabase.gotrue.GoTrue
import io.github.jan_tennert.supabase.postgrest.Postgrest
import io.github.jan_tennert.supabase.realtime.Realtime
import io.github.jan_tennert.supabase.createSupabaseClient

/**
 * Single shared Supabase client for the whole app.
 * Talks directly to the SAME backend the YUM website uses — no separate mobile backend.
 * Uses the public anon key only; RLS on the Postgres side enforces what this key can do
 * (see YUM_PROJECT_SPEC.md §4). Never embed the service-role key here.
 */
object SupabaseClientProvider {
    val client by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY,
        ) {
            install(Postgrest)
            install(Realtime)
            install(GoTrue) {
                alwaysAutoRefresh = true
                autoLoadFromStorage = true
            }
        }
    }
}
