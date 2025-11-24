package com.salva.salvatask.data.repository

import com.salva.salvatask.data.SupabaseConfig
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AutenticacaoRepository {
    
    private val auth by lazy { SupabaseConfig.client.auth }
    
    suspend fun registrarUsuario(email: String, senha: String, nomeUsuario: String): Result<Unit> {
        return try {
            auth.signUpWith(Email) {
                this.email = email
                password = senha
                data = buildJsonObject {
                    put("nome_usuario", nomeUsuario)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun fazerLogin(email: String, senha: String): Result<Unit> {
        return try {
            auth.signInWith(Email) {
                this.email = email
                password = senha
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun fazerLogout(): Result<Unit> {
        return try {
            auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun alterarSenha(senhaAtual: String, novaSenha: String): Result<Unit> {
        return try {
            val usuario = auth.currentUserOrNull()
            if (usuario == null) {
                return Result.failure(Exception("Usuário não autenticado"))
            }
            
            // Verificar se a senha atual está correta tentando fazer login
            // Se o login falhar, a senha atual está incorreta
            val emailUsuario = usuario.email ?: ""
            val loginResult = try {
                auth.signInWith(Email) {
                    this.email = emailUsuario
                    password = senhaAtual
                }
                true
            } catch (e: Exception) {
                false
            }
            
            if (!loginResult) {
                return Result.failure(Exception("Senha atual incorreta"))
            }
            
            // Atualizar senha
            auth.updateUser {
                password = novaSenha
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun obterUsuarioAtual() = auth.currentUserOrNull()
    
    fun estaAutenticado(): Boolean = auth.currentUserOrNull() != null
}

