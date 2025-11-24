package com.salva.salvatask.feature.inbox

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.salva.salvatask.R

class MensagemAdapter(
    private val onItemClick: (MensagemItem) -> Unit
) : ListAdapter<MensagemItem, MensagemAdapter.MensagemViewHolder>(MensagemDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MensagemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mensagem, parent, false)
        return MensagemViewHolder(view, onItemClick)
    }

    override fun onBindViewHolder(holder: MensagemViewHolder, position: Int) {
        val item = getItem(position)
        val showHeader = position == 0 || getItem(position - 1).dataGrupo != item.dataGrupo
        holder.bind(item, showHeader)
    }

    class MensagemViewHolder(
        itemView: View,
        private val onItemClick: (MensagemItem) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        
        private val textDataGrupo: TextView = itemView.findViewById(R.id.textDataGrupo)
        private val textNome: TextView = itemView.findViewById(R.id.textNome)
        private val textMensagem: TextView = itemView.findViewById(R.id.textMensagem)
        private val textHorario: TextView = itemView.findViewById(R.id.textHorario)
        
        fun bind(mensagem: MensagemItem, showHeader: Boolean) {
            textDataGrupo.visibility = if (showHeader) View.VISIBLE else View.GONE
            if (showHeader) {
                textDataGrupo.text = mensagem.dataGrupo
            }
            
            textNome.text = mensagem.nome
            textMensagem.text = mensagem.mensagem
            textHorario.text = mensagem.horario
            
            itemView.setOnClickListener {
                onItemClick(mensagem)
            }
        }
    }

    class MensagemDiffCallback : DiffUtil.ItemCallback<MensagemItem>() {
        override fun areItemsTheSame(oldItem: MensagemItem, newItem: MensagemItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MensagemItem, newItem: MensagemItem): Boolean {
            return oldItem == newItem
        }
    }
}

