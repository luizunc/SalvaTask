package com.salva.salvatask.core.api

import com.salva.salvatask.data.SupabaseConfig
import io.github.jan.supabase.SupabaseClient

/**
 * Cliente de API centralizado
 * Gerencia todas as chamadas HTTP para o Supabase
 * 
 * Uso:
 * ```
 * ApiClient.client.from<Tarefa>("tarefas")
 * ```
 */
object ApiClient {
    
    /**
     * Retorna o cliente Supabase
     * Use este cliente para acessar os módulos (Postgrest, Auth, Realtime)
     */
    val client: SupabaseClient
        get() = SupabaseConfig.client
}

