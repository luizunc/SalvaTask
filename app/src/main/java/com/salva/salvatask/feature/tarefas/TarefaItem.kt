package com.salva.salvatask.feature.tarefas

data class TarefaItem(
    val id: String,
    val titulo: String,
    val descricao: String,
    val horario: String,
    val concluida: Boolean,
    val categoria: String
)

