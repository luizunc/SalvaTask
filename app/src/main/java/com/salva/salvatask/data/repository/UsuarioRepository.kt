package com.salva.salvatask.data.repository

import android.net.Uri
import com.salva.salvatask.data.SupabaseConfig
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class UsuarioRepository {
    
    private val supabase = SupabaseConfig.client
    private val auth by lazy { supabase.auth }
    
    /**
     * Atualiza o perfil do usuário
     */
    suspend fun atualizarPerfil(
        nome: String,
        email: String,
        dataNascimento: String? = null,
        fotoUri: Uri? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            val usuario = auth.currentUserOrNull()
            if (usuario == null) {
                return@withContext Result.failure(Exception("Usuário não autenticado"))
            }
            
            // TODO: Implementar upload de foto para o Supabase Storage
            // Por enquanto, apenas salvar a URI localmente ou implementar depois
            var fotoUrl: String? = null
            fotoUri?.let { uri ->
                // Por enquanto, apenas armazenar a URI como string
                // Em produção, fazer upload para Supabase Storage
                fotoUrl = uri.toString()
            }
            
            // Preservar metadata existente e atualizar apenas os campos necessários
            val metadataExistente = usuario.userMetadata ?: emptyMap()
            val metadata = buildJsonObject {
                // Preservar dados existentes (exceto os que vamos atualizar)
                metadataExistente.forEach { (key, value) ->
                    // Não sobrescrever os campos que vamos atualizar
                    if (key !in listOf("nome_usuario", "data_nascimento", "foto_url")) {
                        when (value) {
                            is String -> put(key, value)
                            is Number -> put(key, value)
                            is Boolean -> put(key, value)
                            else -> put(key, value.toString())
                        }
                    }
                }
                // Atualizar campos específicos
                put("nome_usuario", nome)
                if (dataNascimento != null) {
                    put("data_nascimento", dataNascimento)
                }
                if (fotoUrl != null) {
                    put("foto_url", fotoUrl)
                }
            }
            
            // Atualizar email se mudou
            if (email != usuario.email) {
                auth.updateUser {
                    this.email = email
                    data = metadata
                }
            } else {
                // Apenas atualizar metadata
                auth.updateUser {
                    data = metadata
                }
            }
            
            // Recarregar o usuário para garantir que os dados foram salvos
            auth.refreshCurrentSession()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

