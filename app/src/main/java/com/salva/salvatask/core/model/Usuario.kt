package com.salva.salvatask.core.model

import kotlinx.serialization.Serializable

/**
 * Modelo de Usuário
 */
@Serializable
data class Usuario(
    override val id: String,
    val email: String,
    val nome: String? = null,
    val fotoUrl: String? = null,
    val dataCriacao: String? = null
) : BaseModel







