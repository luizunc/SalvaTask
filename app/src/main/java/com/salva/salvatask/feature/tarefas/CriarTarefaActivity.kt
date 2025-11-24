package com.salva.salvatask.feature.tarefas

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import android.os.Bundle
import android.view.WindowInsetsController
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.salva.salvatask.R
import com.salva.salvatask.core.model.Tarefa
import com.salva.salvatask.data.repository.TarefaRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class CriarTarefaActivity : AppCompatActivity() {
    
    private lateinit var campoNome: TextInputEditText
    private lateinit var campoDescricao: TextInputEditText
    private lateinit var campoCategoria: TextInputEditText
    private lateinit var campoData: TextInputEditText
    private lateinit var campoHorarioInicio: TextInputEditText
    private lateinit var campoHorarioFim: TextInputEditText
    private lateinit var chipGroupPrioridade: ChipGroup
    private lateinit var botaoCriar: MaterialButton
    
    private val tarefaRepository by lazy { TarefaRepository() }
    private val calendar = Calendar.getInstance()
    private var dataSelecionada: String? = null
    private var horarioInicioSelecionado: String? = null
    private var horarioFimSelecionado: String? = null
    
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
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_criar_tarefa)
        
        // Configurar status bar para combinar com o header colorido
        configurarStatusBar()
        
        inicializarViews()
        configurarListeners()
        configurarChips()
    }
    
    private fun inicializarViews() {
        campoNome = findViewById(R.id.campoNome)
        campoDescricao = findViewById(R.id.campoDescricao)
        campoCategoria = findViewById(R.id.campoCategoria)
        campoData = findViewById(R.id.campoData)
        campoHorarioInicio = findViewById(R.id.campoHorarioInicio)
        campoHorarioFim = findViewById(R.id.campoHorarioFim)
        chipGroupPrioridade = findViewById(R.id.chipGroupPrioridade)
        botaoCriar = findViewById(R.id.botaoCriar)
        
        findViewById<android.view.View>(R.id.botaoVoltar).setOnClickListener {
            finish()
        }
    }
    
    private fun configurarListeners() {
        // Seletor de Data
        campoData.setOnClickListener {
            val datePicker = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    val dataFormatada = dateFormat.format(calendar.time)
                    campoData.setText(dataFormatada)
                    
                    // Salvar data no formato yyyy-MM-dd para o banco
                    val dateFormatApi = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    dataSelecionada = dateFormatApi.format(calendar.time)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.datePicker.minDate = System.currentTimeMillis() - 1000
            datePicker.show()
        }
        
        // Seletor de Horário Início
        campoHorarioInicio.setOnClickListener {
            val timePicker = TimePickerDialog(
                this,
                { _, hourOfDay, minute ->
                    val horaFormatada = String.format("%02d:%02d", hourOfDay, minute)
                    campoHorarioInicio.setText(horaFormatada)
                    horarioInicioSelecionado = horaFormatada
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            )
            timePicker.show()
        }
        
        // Seletor de Horário Fim
        campoHorarioFim.setOnClickListener {
            val timePicker = TimePickerDialog(
                this,
                { _, hourOfDay, minute ->
                    val horaFormatada = String.format("%02d:%02d", hourOfDay, minute)
                    campoHorarioFim.setText(horaFormatada)
                    horarioFimSelecionado = horaFormatada
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            )
            timePicker.show()
        }
        
        // Botão Criar
        botaoCriar.setOnClickListener {
            criarTarefa()
        }
    }
    
    private fun configurarChips() {
        // Configurar cores iniciais dos chips de prioridade
        val chipsPrioridade = listOf(
            R.id.chipBaixa,
            R.id.chipNormal,
            R.id.chipAlta,
            R.id.chipUrgente
        )
        
        chipsPrioridade.forEach { chipId ->
            val chip = findViewById<Chip>(chipId)
            if (chipId == R.id.chipNormal) {
                chip.isChecked = true
                chip.setChipBackgroundColorResource(R.color.accent_primary)
                chip.chipStrokeColor = getColorStateList(R.color.accent_primary)
                chip.setTextColor(getColor(R.color.white))
            } else {
                chip.isChecked = false
                chip.setChipBackgroundColorResource(R.color.background_main)
                chip.chipStrokeColor = getColorStateList(R.color.border_divider)
                chip.setTextColor(getColor(R.color.text_primary))
            }
        }
        
        // Atualizar cores dos chips quando selecionados
        chipGroupPrioridade.setOnCheckedStateChangeListener { group, checkedIds ->
            atualizarCoresChipsPrioridade(group, checkedIds)
        }
    }
    
    private fun atualizarCoresChipsPrioridade(group: ChipGroup, checkedIds: List<Int>) {
        for (i in 0 until group.childCount) {
            val chip = group.getChildAt(i) as Chip
            if (checkedIds.contains(chip.id)) {
                chip.setChipBackgroundColorResource(R.color.accent_primary)
                chip.chipStrokeColor = getColorStateList(R.color.accent_primary)
                chip.setTextColor(getColor(R.color.white))
            } else {
                chip.setChipBackgroundColorResource(R.color.background_main)
                chip.chipStrokeColor = getColorStateList(R.color.border_divider)
                chip.setTextColor(getColor(R.color.text_primary))
            }
        }
    }
    
    private fun criarTarefa() {
        val titulo = campoNome.text.toString().trim()
        val descricao = campoDescricao.text.toString().trim()
        val categoria = campoCategoria.text.toString().trim()
        
        // Validação
        if (titulo.isBlank()) {
            campoNome.error = "Título da tarefa é obrigatório"
            campoNome.requestFocus()
            return
        }
        
        // Obter prioridade selecionada
        val prioridadeId = chipGroupPrioridade.checkedChipId
        val prioridade = when (prioridadeId) {
            R.id.chipBaixa -> Tarefa.Prioridade.BAIXA
            R.id.chipNormal -> Tarefa.Prioridade.NORMAL
            R.id.chipAlta -> Tarefa.Prioridade.ALTA
            R.id.chipUrgente -> Tarefa.Prioridade.URGENTE
            else -> Tarefa.Prioridade.NORMAL
        }
        
        // Criar tarefa
        val novaTarefa = Tarefa(
            id = UUID.randomUUID().toString(),
            titulo = titulo,
            descricao = if (descricao.isNotBlank()) descricao else null,
            concluida = false,
            prioridade = prioridade,
            categoria = if (categoria.isNotBlank()) categoria else null,
            dataVencimento = dataSelecionada,
            horarioInicio = horarioInicioSelecionado,
            horarioFim = horarioFimSelecionado
        )
        
        // Desabilitar botão durante criação
        botaoCriar.isEnabled = false
        botaoCriar.text = "Criando..."
        
        // Salvar no Supabase
        lifecycleScope.launch {
            tarefaRepository.criarTarefa(novaTarefa).fold(
                onSuccess = {
                    Toast.makeText(this@CriarTarefaActivity, "Tarefa criada com sucesso!", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                },
                onFailure = { erro ->
                    botaoCriar.isEnabled = true
                    botaoCriar.text = getString(R.string.create_task)
                    Toast.makeText(
                        this@CriarTarefaActivity,
                        "Erro ao criar tarefa: ${erro.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            )
        }
    }
}
