package com.salva.salvatask.data.repository

import com.salva.salvatask.core.model.Tarefa
import com.salva.salvatask.data.SupabaseConfig
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class TarefaRepository {
    
    private val supabase = SupabaseConfig.client
    private val auth by lazy { supabase.auth }
    
    /**
     * Busca todas as tarefas do usuário autenticado
     */
    suspend fun buscarTarefasUsuario(): Result<List<Tarefa>> = withContext(Dispatchers.IO) {
        return@withContext try {
            val usuario = auth.currentUserOrNull()
            if (usuario == null) {
                return@withContext Result.failure(Exception("Usuário não autenticado"))
            }
            
            val tarefas = supabase.from("tarefas")
                .select {
                    filter {
                        eq("user_id", usuario.id)
                    }
                    order("data_criacao", Order.DESCENDING)
                }
                .decodeList<Tarefa>()
            
            Result.success(tarefas)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Busca tarefas do usuário para hoje
     */
    suspend fun buscarTarefasHoje(): Result<List<Tarefa>> = withContext(Dispatchers.IO) {
        return@withContext try {
            val usuario = auth.currentUserOrNull()
            if (usuario == null) {
                return@withContext Result.failure(Exception("Usuário não autenticado"))
            }
            
            // Buscar todas as tarefas do usuário e filtrar por data de hoje
            val todasTarefas = supabase.from("tarefas")
                .select {
                    filter {
                        eq("user_id", usuario.id)
                    }
                }
                .decodeList<Tarefa>()
            
            val hoje = java.time.LocalDate.now().toString()
            val tarefasHoje = todasTarefas.filter { 
                it.dataVencimento == hoje || it.dataVencimento == null 
            }.sortedBy { it.horarioInicio ?: "" }
            
            Result.success(tarefasHoje)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Busca estatísticas das tarefas do usuário
     */
    suspend fun buscarEstatisticas(): Result<EstatisticasTarefas> = withContext(Dispatchers.IO) {
        return@withContext try {
            val usuario = auth.currentUserOrNull()
            if (usuario == null) {
                return@withContext Result.failure(Exception("Usuário não autenticado"))
            }
            
            val todasTarefas = supabase.from("tarefas")
                .select {
                    filter {
                        eq("user_id", usuario.id)
                    }
                }
                .decodeList<Tarefa>()
            
            val totalTarefas = todasTarefas.size
            val tarefasConcluidas = todasTarefas.count { it.concluida }
            val progresso = if (totalTarefas > 0) {
                (tarefasConcluidas * 100) / totalTarefas
            } else {
                0
            }
            
            val hoje = java.time.LocalDate.now().toString()
            val tarefasHoje = todasTarefas.filter { 
                it.dataVencimento == hoje || it.dataVencimento == null 
            }
            
            Result.success(
                EstatisticasTarefas(
                    totalTarefas = totalTarefas,
                    tarefasConcluidas = tarefasConcluidas,
                    progresso = progresso,
                    tarefasHoje = tarefasHoje.size
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Cria uma nova tarefa
     */
    suspend fun criarTarefa(tarefa: Tarefa): Result<Tarefa> = withContext(Dispatchers.IO) {
        return@withContext try {
            val usuario = auth.currentUserOrNull()
            if (usuario == null) {
                return@withContext Result.failure(Exception("Usuário não autenticado"))
            }
            
            val tarefaCompleta = tarefa.copy(
                userId = usuario.id,
                dataCriacao = java.time.LocalDate.now().toString()
            )
            
            val tarefaCriada = supabase.from("tarefas")
                .insert(tarefaCompleta) {
                    select()
                }
                .decodeSingle<Tarefa>()
            
            Result.success(tarefaCriada)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Busca uma tarefa específica por ID
     */
    suspend fun buscarTarefaPorId(tarefaId: String): Result<Tarefa> = withContext(Dispatchers.IO) {
        return@withContext try {
            val usuario = auth.currentUserOrNull()
            if (usuario == null) {
                return@withContext Result.failure(Exception("Usuário não autenticado"))
            }
            
            val tarefas = supabase.from("tarefas")
                .select {
                    filter {
                        eq("id", tarefaId)
                        eq("user_id", usuario.id)
                    }
                }
                .decodeList<Tarefa>()
            
            if (tarefas.isEmpty()) {
                return@withContext Result.failure(Exception("Tarefa não encontrada"))
            }
            
            Result.success(tarefas.first())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Atualiza o status de uma tarefa (concluída/pendente)
     */
    suspend fun atualizarStatusTarefa(tarefaId: String, concluida: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            val usuario = auth.currentUserOrNull()
            if (usuario == null) {
                return@withContext Result.failure(Exception("Usuário não autenticado"))
            }
            
            val updateData = buildJsonObject {
                put("concluida", concluida)
                put("data_atualizacao", java.time.LocalDate.now().toString())
            }
            
            supabase.from("tarefas")
                .update(updateData) {
                    filter {
                        eq("id", tarefaId)
                        eq("user_id", usuario.id)
                    }
                }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    data class EstatisticasTarefas(
        val totalTarefas: Int,
        val tarefasConcluidas: Int,
        val progresso: Int,
        val tarefasHoje: Int
    )
}

