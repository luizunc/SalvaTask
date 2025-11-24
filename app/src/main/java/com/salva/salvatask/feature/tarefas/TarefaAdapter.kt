package com.salva.salvatask.feature.tarefas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.salva.salvatask.R

class TarefaAdapter(
    private val onItemClick: (TarefaItem) -> Unit
) : ListAdapter<TarefaItem, TarefaAdapter.TarefaViewHolder>(TarefaDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TarefaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tarefa, parent, false)
        return TarefaViewHolder(view, onItemClick)
    }

    override fun onBindViewHolder(holder: TarefaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TarefaViewHolder(
        itemView: View,
        private val onItemClick: (TarefaItem) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        
        private val iconCategoria: ImageView = itemView.findViewById(R.id.iconCategoria)
        private val textTitulo: TextView = itemView.findViewById(R.id.textTitulo)
        private val textHorario: TextView = itemView.findViewById(R.id.textHorario)
        
        fun bind(tarefa: TarefaItem) {
            textTitulo.text = tarefa.titulo
            textHorario.text = tarefa.horario
            
            // Definir ícone baseado na categoria
            val iconRes = when (tarefa.categoria.lowercase()) {
                "design" -> android.R.drawable.ic_menu_gallery
                "desenvolvimento" -> android.R.drawable.ic_menu_edit
                "reunião" -> android.R.drawable.ic_menu_myplaces
                else -> android.R.drawable.ic_menu_view
            }
            iconCategoria.setImageResource(iconRes)
            
            itemView.setOnClickListener {
                onItemClick(tarefa)
            }
        }
    }

    class TarefaDiffCallback : DiffUtil.ItemCallback<TarefaItem>() {
        override fun areItemsTheSame(oldItem: TarefaItem, newItem: TarefaItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TarefaItem, newItem: TarefaItem): Boolean {
            return oldItem == newItem
        }
    }
}

