package com.salva.salvatask.feature.perfil

import android.os.Build
import android.os.Bundle
import android.view.WindowInsetsController
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.salva.salvatask.R
import com.salva.salvatask.core.utils.Constants
import com.salva.salvatask.core.utils.Validators
import com.salva.salvatask.data.repository.AutenticacaoRepository
import kotlinx.coroutines.launch

class AlterarSenhaActivity : AppCompatActivity() {
    
    private lateinit var campoSenhaAtual: TextInputEditText
    private lateinit var campoNovaSenha: TextInputEditText
    private lateinit var campoConfirmarSenha: TextInputEditText
    private lateinit var botaoAlterarSenha: MaterialButton
    
    private val autenticacaoRepository by lazy { AutenticacaoRepository() }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alterar_senha)
        
        // Configurar status bar para combinar com o header colorido
        configurarStatusBar()
        
        inicializarViews()
        configurarListeners()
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
        campoSenhaAtual = findViewById(R.id.campoSenhaAtual)
        campoNovaSenha = findViewById(R.id.campoNovaSenha)
        campoConfirmarSenha = findViewById(R.id.campoConfirmarSenha)
        botaoAlterarSenha = findViewById(R.id.botaoAlterarSenha)
        
        findViewById<android.view.View>(R.id.botaoVoltar).setOnClickListener {
            finish()
        }
    }
    
    private fun configurarListeners() {
        botaoAlterarSenha.setOnClickListener {
            alterarSenha()
        }
    }
    
    private fun alterarSenha() {
        val senhaAtual = campoSenhaAtual.text.toString()
        val novaSenha = campoNovaSenha.text.toString()
        val confirmarSenha = campoConfirmarSenha.text.toString()
        
        // Limpar erros anteriores
        campoSenhaAtual.error = null
        campoNovaSenha.error = null
        campoConfirmarSenha.error = null
        
        // Validações
        if (senhaAtual.isBlank()) {
            campoSenhaAtual.error = "Senha atual é obrigatória"
            campoSenhaAtual.requestFocus()
            return
        }
        
        if (novaSenha.isBlank()) {
            campoNovaSenha.error = "Nova senha é obrigatória"
            campoNovaSenha.requestFocus()
            return
        }
        
        if (!Validators.isValidPassword(novaSenha)) {
            campoNovaSenha.error = "Senha deve ter no mínimo ${Constants.Validation.MIN_PASSWORD_LENGTH} caracteres"
            campoNovaSenha.requestFocus()
            return
        }
        
        if (confirmarSenha.isBlank()) {
            campoConfirmarSenha.error = "Confirmação de senha é obrigatória"
            campoConfirmarSenha.requestFocus()
            return
        }
        
        if (novaSenha != confirmarSenha) {
            campoConfirmarSenha.error = "As senhas não coincidem"
            campoConfirmarSenha.requestFocus()
            return
        }
        
        if (senhaAtual == novaSenha) {
            campoNovaSenha.error = "A nova senha deve ser diferente da senha atual"
            campoNovaSenha.requestFocus()
            return
        }
        
        // Desabilitar botão durante alteração
        botaoAlterarSenha.isEnabled = false
        botaoAlterarSenha.text = "Alterando..."
        
        lifecycleScope.launch {
            autenticacaoRepository.alterarSenha(
                senhaAtual = senhaAtual,
                novaSenha = novaSenha
            ).fold(
                onSuccess = {
                    Toast.makeText(
                        this@AlterarSenhaActivity,
                        "Senha alterada com sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    finish()
                },
                onFailure = { erro ->
                    botaoAlterarSenha.isEnabled = true
                    botaoAlterarSenha.text = "Alterar Senha"
                    
                    val mensagemErro = when {
                        erro.message?.contains("invalid", ignoreCase = true) == true ||
                        erro.message?.contains("incorrect", ignoreCase = true) == true ->
                            "Senha atual incorreta"
                        else ->
                            "Erro ao alterar senha: ${erro.message ?: "Erro desconhecido"}"
                    }
                    
                    Toast.makeText(
                        this@AlterarSenhaActivity,
                        mensagemErro,
                        Toast.LENGTH_LONG
                    ).show()
                }
            )
        }
    }
}

