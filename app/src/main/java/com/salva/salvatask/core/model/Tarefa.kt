package com.salva.salvatask.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Modelo de Tarefa
 */
@Serializable
data class Tarefa(
    override val id: String,
    val titulo: String,
    val descricao: String? = null,
    val concluida: Boolean = false,
    val prioridade: Prioridade = Prioridade.NORMAL,
    val categoria: String? = null,
    @SerialName("data_criacao")
    val dataCriacao: String? = null,
    @SerialName("data_atualizacao")
    val dataAtualizacao: String? = null,
    @SerialName("data_vencimento")
    val dataVencimento: String? = null,
    @SerialName("horario_inicio")
    val horarioInicio: String? = null,
    @SerialName("horario_fim")
    val horarioFim: String? = null,
    @SerialName("user_id")
    val userId: String? = null
) : BaseModel {
    
    @Serializable
    enum class Prioridade {
        BAIXA,
        NORMAL,
        ALTA,
        URGENTE
    }
}



