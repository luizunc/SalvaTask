package com.salva.salvatask.feature.tarefas

import android.os.Build
import android.os.Bundle
import android.view.WindowInsetsController
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.salva.salvatask.R
import com.salva.salvatask.core.model.Tarefa
import com.salva.salvatask.core.utils.DateFormatter
import com.salva.salvatask.data.repository.TarefaRepository
import kotlinx.coroutines.launch

class DetalhesTarefaActivity : AppCompatActivity() {
    
    private lateinit var textTitulo: TextView
    private lateinit var textDescricao: TextView
    private lateinit var textData: TextView
    private lateinit var textHorario: TextView
    private lateinit var textCategoria: TextView
    private lateinit var chipStatus: Chip
    private lateinit var botaoConcluir: MaterialButton
    private lateinit var botaoPendente: MaterialButton
    
    private val tarefaRepository by lazy { TarefaRepository() }
    private var tarefaAtual: Tarefa? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes_tarefa)
        
        // Configurar status bar
        configurarStatusBar()
        
        val tarefaId = intent.getStringExtra("TAREFA_ID")
        if (tarefaId == null) {
            Toast.makeText(this, "Tarefa não encontrada", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        inicializarViews()
        configurarBotaoVoltar()
        carregarTarefa(tarefaId)
    }
    
    private fun configurarStatusBar() {
        @Suppress("DEPRECATION")
        window.statusBarColor = ContextCompat.getColor(this, R.color.card_white)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            )
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = window.decorView.systemUiVisibility or 
                android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }
    }
    
    private fun inicializarViews() {
        textTitulo = findViewById(R.id.textTitulo)
        textDescricao = findViewById(R.id.textDescricao)
        textData = findViewById(R.id.textData)
        textHorario = findViewById(R.id.textHorario)
        textCategoria = findViewById(R.id.textCategoria)
        chipStatus = findViewById(R.id.chipStatus)
        botaoConcluir = findViewById(R.id.botaoConcluir)
        botaoPendente = findViewById(R.id.botaoPendente)
        
        botaoConcluir.setOnClickListener {
            atualizarStatusTarefa(true)
        }
        
        botaoPendente.setOnClickListener {
            atualizarStatusTarefa(false)
        }
    }
    
    private fun configurarBotaoVoltar() {
        findViewById<android.view.View>(R.id.botaoVoltar).setOnClickListener {
            finish()
        }
    }
    
    private fun carregarTarefa(tarefaId: String) {
        lifecycleScope.launch {
            tarefaRepository.buscarTarefasUsuario().fold(
                onSuccess = { tarefas ->
                    val tarefa = tarefas.find { it.id == tarefaId }
                    if (tarefa != null) {
                        tarefaAtual = tarefa
                        exibirTarefa(tarefa)
                    } else {
                        Toast.makeText(this@DetalhesTarefaActivity, "Tarefa não encontrada", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                },
                onFailure = { erro ->
                    Toast.makeText(this@DetalhesTarefaActivity, "Erro ao carregar tarefa: ${erro.message}", Toast.LENGTH_SHORT).show()
                    finish()
                }
            )
        }
    }
    
    private fun exibirTarefa(tarefa: Tarefa) {
        textTitulo.text = tarefa.titulo
        textDescricao.text = tarefa.descricao ?: "Sem descrição"
        textCategoria.text = tarefa.categoria ?: "Geral"
        
        // Data
        if (tarefa.dataVencimento != null) {
            textData.text = DateFormatter.formatarData(tarefa.dataVencimento, DateFormatter.DISPLAY)
        } else {
            textData.text = "Data não definida"
        }
        
        // Horário
        when {
            tarefa.horarioInicio != null && tarefa.horarioFim != null -> {
                textHorario.text = "${tarefa.horarioInicio} - ${tarefa.horarioFim}"
            }
            tarefa.horarioInicio != null -> {
                textHorario.text = tarefa.horarioInicio
            }
            else -> {
                textHorario.text = "Horário não definido"
            }
        }
        
        // Status
        atualizarUIStatus(tarefa.concluida)
    }
    
    private fun atualizarUIStatus(concluida: Boolean) {
        if (concluida) {
            chipStatus.text = "Concluída"
            chipStatus.setChipBackgroundColorResource(R.color.accent_primary)
            botaoConcluir.visibility = android.view.View.GONE
            botaoPendente.visibility = android.view.View.VISIBLE
        } else {
            chipStatus.text = "Pendente"
            chipStatus.setChipBackgroundColorResource(R.color.accent_secondary)
            botaoConcluir.visibility = android.view.View.VISIBLE
            botaoPendente.visibility = android.view.View.GONE
        }
    }
    
    private fun atualizarStatusTarefa(concluida: Boolean) {
        val tarefa = tarefaAtual ?: return
        
        lifecycleScope.launch {
            tarefaRepository.atualizarStatusTarefa(tarefa.id, concluida).fold(
                onSuccess = {
                    tarefaAtual = tarefa.copy(concluida = concluida)
                    atualizarUIStatus(concluida)
                    Toast.makeText(this@DetalhesTarefaActivity, 
                        if (concluida) "Tarefa marcada como concluída!" else "Tarefa marcada como pendente!",
                        Toast.LENGTH_SHORT).show()
                },
                onFailure = { erro ->
                    Toast.makeText(this@DetalhesTarefaActivity, 
                        "Erro ao atualizar tarefa: ${erro.message}", 
                        Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

