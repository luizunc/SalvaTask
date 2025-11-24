package com.salva.salvatask.feature.inbox

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.salva.salvatask.R

class InboxFragment : Fragment() {
    
    private lateinit var recyclerViewMensagens: RecyclerView
    private lateinit var mensagemAdapter: MensagemAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_inbox, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        recyclerViewMensagens = view.findViewById(R.id.recyclerViewMensagens)
        
        mensagemAdapter = MensagemAdapter { mensagem ->
            // TODO: Abrir conversa
        }
        
        recyclerViewMensagens.layoutManager = LinearLayoutManager(requireContext())
        recyclerViewMensagens.adapter = mensagemAdapter
        
        // Carregar mensagens
        carregarMensagens()
    }
    
    private fun carregarMensagens() {
        // Mock data - será substituído por dados reais
        val mensagens = listOf(
            MensagemItem(
                id = "1",
                nome = "Jane Cooper",
                mensagem = "Me conte sobre seu projeto.",
                horario = "10 minutos atrás",
                dataGrupo = "Hoje"
            ),
            MensagemItem(
                id = "2",
                nome = "Wade Warren",
                mensagem = "Vamos agendar uma reunião.",
                horario = "11:45",
                dataGrupo = "Hoje"
            ),
            MensagemItem(
                id = "3",
                nome = "Esther Howard",
                mensagem = "Último projeto está completo.",
                horario = "10:15",
                dataGrupo = "Hoje"
            ),
            MensagemItem(
                id = "4",
                nome = "Robert Fox",
                mensagem = "Vou pesquisar este tópico.",
                horario = "12:15",
                dataGrupo = "Ontem"
            )
        )
        
        mensagemAdapter.submitList(mensagens)
    }
}

