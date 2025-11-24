package com.salva.salvatask.feature.perfil

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.WindowInsetsController
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.salva.salvatask.R
import com.salva.salvatask.data.repository.AutenticacaoRepository
import com.salva.salvatask.data.repository.UsuarioRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditarPerfilActivity : AppCompatActivity() {
    
    private lateinit var imageFotoPerfil: ImageView
    private lateinit var botaoSelecionarFoto: MaterialButton
    private lateinit var campoNome: TextInputEditText
    private lateinit var campoEmail: TextInputEditText
    private lateinit var campoDataNascimento: TextInputEditText
    private lateinit var botaoSalvar: MaterialButton
    
    private val autenticacaoRepository by lazy { AutenticacaoRepository() }
    private val usuarioRepository by lazy { UsuarioRepository() }
    private val calendar = Calendar.getInstance()
    private var dataNascimentoSelecionada: String? = null
    private var fotoUri: Uri? = null
    
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                fotoUri = uri
                imageFotoPerfil.setImageURI(uri)
                imageFotoPerfil.scaleType = ImageView.ScaleType.CENTER_CROP
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_perfil)
        
        // Configurar status bar para combinar com o header colorido
        configurarStatusBar()
        
        inicializarViews()
        configurarListeners()
        carregarDadosUsuario()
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
        imageFotoPerfil = findViewById(R.id.imageFotoPerfil)
        botaoSelecionarFoto = findViewById(R.id.botaoSelecionarFoto)
        campoNome = findViewById(R.id.campoNome)
        campoEmail = findViewById(R.id.campoEmail)
        campoDataNascimento = findViewById(R.id.campoDataNascimento)
        botaoSalvar = findViewById(R.id.botaoSalvar)
        
        findViewById<android.view.View>(R.id.botaoVoltar).setOnClickListener {
            finish()
        }
    }
    
    private fun configurarListeners() {
        // Seletor de Foto
        botaoSelecionarFoto.setOnClickListener {
            selecionarFoto()
        }
        
        imageFotoPerfil.setOnClickListener {
            selecionarFoto()
        }
        
        // Seletor de Data de Nascimento
        campoDataNascimento.setOnClickListener {
            val datePicker = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    val dataFormatada = dateFormat.format(calendar.time)
                    campoDataNascimento.setText(dataFormatada)
                    
                    // Salvar data no formato yyyy-MM-dd para o banco
                    val dateFormatApi = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    dataNascimentoSelecionada = dateFormatApi.format(calendar.time)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            // Limitar data máxima para hoje
            datePicker.datePicker.maxDate = System.currentTimeMillis()
            datePicker.show()
        }
        
        // Botão Salvar
        botaoSalvar.setOnClickListener {
            salvarAlteracoes()
        }
    }
    
    private fun selecionarFoto() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }
    
    private fun carregarDadosUsuario() {
        val usuario = autenticacaoRepository.obterUsuarioAtual()
        
        usuario?.let {
            campoNome.setText(it.userMetadata?.get("nome_usuario") as? String ?: "")
            campoEmail.setText(it.email ?: "")
            
            // Carregar data de nascimento se houver
            val dataNascimento = it.userMetadata?.get("data_nascimento") as? String
            if (!dataNascimento.isNullOrBlank()) {
                try {
                    // Converter de yyyy-MM-dd para dd/MM/yyyy para exibição
                    val dateFormatApi = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val dateFormatExibicao = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    val date = dateFormatApi.parse(dataNascimento)
                    date?.let {
                        campoDataNascimento.setText(dateFormatExibicao.format(it))
                        dataNascimentoSelecionada = dataNascimento
                    }
                } catch (e: Exception) {
                    // Se houver erro ao converter, apenas não exibir
                }
            }
            
            // Carregar foto se houver
            val fotoUrl = it.userMetadata?.get("foto_url") as? String
            if (!fotoUrl.isNullOrEmpty()) {
                // TODO: Carregar imagem da URL usando biblioteca de imagens (Glide, Coil, etc.)
            }
        }
    }
    
    private fun salvarAlteracoes() {
        val nome = campoNome.text.toString().trim()
        val email = campoEmail.text.toString().trim()
        
        // Validação
        if (nome.isBlank()) {
            campoNome.error = "Nome é obrigatório"
            campoNome.requestFocus()
            return
        }
        
        if (email.isBlank()) {
            campoEmail.error = "Email é obrigatório"
            campoEmail.requestFocus()
            return
        }
        
        // Desabilitar botão durante salvamento
        botaoSalvar.isEnabled = false
        botaoSalvar.text = "Salvando..."
        
        lifecycleScope.launch {
            usuarioRepository.atualizarPerfil(
                nome = nome,
                email = email,
                dataNascimento = dataNascimentoSelecionada,
                fotoUri = fotoUri
            ).fold(
                onSuccess = {
                    Toast.makeText(
                        this@EditarPerfilActivity,
                        "Perfil atualizado com sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    finish()
                },
                onFailure = { erro ->
                    botaoSalvar.isEnabled = true
                    botaoSalvar.text = getString(R.string.save_changes)
                    Toast.makeText(
                        this@EditarPerfilActivity,
                        "Erro ao atualizar perfil: ${erro.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            )
        }
    }
}

