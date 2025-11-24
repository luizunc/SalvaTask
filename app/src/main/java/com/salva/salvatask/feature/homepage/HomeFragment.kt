package com.salva.salvatask.feature.homepage

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.content.Intent
import com.salva.salvatask.R
import com.salva.salvatask.core.model.Tarefa
import com.salva.salvatask.data.repository.TarefaRepository
import com.salva.salvatask.feature.tarefas.DetalhesTarefaActivity
import com.salva.salvatask.feature.tarefas.TarefaAdapter
import com.salva.salvatask.feature.tarefas.TarefaItem
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    
    private lateinit var recyclerViewTarefas: RecyclerView
    private lateinit var tarefaAdapter: TarefaAdapter
    
    private val tarefaRepository by lazy { TarefaRepository() }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        recyclerViewTarefas = view.findViewById(R.id.recyclerViewTarefas)
        
        // Configurar RecyclerView
        tarefaAdapter = TarefaAdapter { tarefa ->
            abrirDetalhesTarefa(tarefa.id)
        }
        
        recyclerViewTarefas.layoutManager = LinearLayoutManager(requireContext())
        recyclerViewTarefas.adapter = tarefaAdapter
        
        // Carregar dados reais
        carregarDadosReais()
    }
    
    private fun carregarDadosReais() {
        lifecycleScope.launch {
            // Carregar estatísticas
            tarefaRepository.buscarEstatisticas().fold(
                onSuccess = { estatisticas ->
                    atualizarEstatisticas(estatisticas)
                },
                onFailure = { erro ->
                    // Em caso de erro, definir valores padrão
                    atualizarEstatisticas(
                        TarefaRepository.EstatisticasTarefas(
                            totalTarefas = 0,
                            tarefasConcluidas = 0,
                            progresso = 0,
                            tarefasHoje = 0
                        )
                    )
                }
            )
            
            // Carregar tarefas de hoje
            tarefaRepository.buscarTarefasHoje().fold(
                onSuccess = { tarefas ->
                    val tarefasItem = tarefas.map { it.toTarefaItem() }
                    tarefaAdapter.submitList(tarefasItem)
                },
                onFailure = { erro ->
                    // Em caso de erro, lista vazia
                    tarefaAdapter.submitList(emptyList())
                }
            )
        }
    }
    
    private fun atualizarEstatisticas(estatisticas: TarefaRepository.EstatisticasTarefas) {
        view?.let {
            // Atualizar texto de total de tarefas
            val textTotal = it.findViewById<TextView>(R.id.textTotalTarefas)
            textTotal?.text = "${estatisticas.tarefasHoje} Tarefas"
            
            // Atualizar progresso
            val textProgresso = it.findViewById<TextView>(R.id.textProgresso)
            textProgresso?.text = "${estatisticas.progresso}%"
            
            // Atualizar barra de progresso
            val progressBar = it.findViewById<ProgressBar>(R.id.progressBar)
            progressBar?.progress = estatisticas.progresso
        }
    }
    
    private fun Tarefa.toTarefaItem(): TarefaItem {
        val horario = when {
            horarioInicio != null && horarioFim != null -> "$horarioInicio - $horarioFim"
            horarioInicio != null -> horarioInicio ?: ""
            else -> ""
        }
        
        return TarefaItem(
            id = id,
            titulo = titulo,
            descricao = descricao ?: "",
            horario = horario,
            concluida = concluida,
            categoria = categoria ?: "Geral"
        )
    }
    
    private fun abrirDetalhesTarefa(tarefaId: String) {
        val intent = Intent(requireContext(), DetalhesTarefaActivity::class.java)
        intent.putExtra("TAREFA_ID", tarefaId)
        startActivity(intent)
    }
    
    override fun onResume() {
        super.onResume()
        // Recarregar tarefas quando voltar para o fragment
        carregarDadosReais()
    }
}

