package com.salva.salvatask.core.model

import kotlinx.serialization.Serializable

/**
 * Modelo de Mensagem
 */
@Serializable
data class Mensagem(
    override val id: String,
    val remetenteId: String,
    val remetenteNome: String,
    val conteudo: String,
    val dataEnvio: String,
    val lida: Boolean = false
) : BaseModel







