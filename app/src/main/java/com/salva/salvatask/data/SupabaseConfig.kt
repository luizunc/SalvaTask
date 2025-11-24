package com.salva.salvatask.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.gotrue.Auth

object SupabaseConfig {
    
    private const val SUPABASE_URL = "https://navmcoktxeiumkvurvjt.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im5hdm1jb2t0eGVpdW1rdnVydmp0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjM4NDM2MzQsImV4cCI6MjA3OTQxOTYzNH0.zltPY6sIwYEXzdkAIIhc8jkoZL1f7FtLe5rD7KZFS2M"
    
    val client: SupabaseClient by lazy {
        try {
            createSupabaseClient(
                supabaseUrl = SUPABASE_URL,
                supabaseKey = SUPABASE_ANON_KEY
            ) {
                install(Postgrest)
                install(Realtime)
                install(Auth)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}

