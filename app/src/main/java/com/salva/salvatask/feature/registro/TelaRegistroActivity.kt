package com.salva.salvatask.feature.registro

import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.salva.salvatask.R
import com.salva.salvatask.data.repository.AutenticacaoRepository
import com.salva.salvatask.feature.login.TelaLoginActivity
import kotlinx.coroutines.launch

class TelaRegistroActivity : AppCompatActivity() {
    
    private lateinit var emailInputLayout: TextInputLayout
    private lateinit var passwordInputLayout: TextInputLayout
    private lateinit var confirmPasswordInputLayout: TextInputLayout
    private lateinit var campoEmail: TextInputEditText
    private lateinit var campoSenha: TextInputEditText
    private lateinit var campoConfirmarSenha: TextInputEditText
    private lateinit var botaoRegistrar: MaterialButton
    private lateinit var linkEntrar: TextView
    
    private val autenticacaoRepository by lazy { AutenticacaoRepository() }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tela_registro)
        
        inicializarViews()
        configurarLinkEntrar()
        configurarBotaoRegistrar()
        configurarValidacaoSenha()
    }
    
    private fun inicializarViews() {
        emailInputLayout = findViewById(R.id.emailInputLayout)
        passwordInputLayout = findViewById(R.id.passwordInputLayout)
        confirmPasswordInputLayout = findViewById(R.id.confirmPasswordInputLayout)
        campoEmail = findViewById(R.id.emailEditText)
        campoSenha = findViewById(R.id.passwordEditText)
        campoConfirmarSenha = findViewById(R.id.confirmPasswordEditText)
        botaoRegistrar = findViewById(R.id.signUpButton)
        linkEntrar = findViewById(R.id.signInLink)
    }
    
    private fun configurarLinkEntrar() {
        val textoCompleto = getString(R.string.already_have_account)
        val textoFormatado = SpannableString(textoCompleto)
        
        val textoEntrar = "Entrar"
        val indiceInicio = textoCompleto.indexOf(textoEntrar)
        val indiceFim = indiceInicio + textoEntrar.length
        
        if (indiceInicio >= 0) {
            val corAcento = ContextCompat.getColor(this, R.color.accent_primary)
            textoFormatado.setSpan(
                ForegroundColorSpan(corAcento),
                indiceInicio,
                indiceFim,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        
        linkEntrar.text = textoFormatado
        linkEntrar.setOnClickListener {
            val intent = Intent(this, TelaLoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
    
    private fun configurarBotaoRegistrar() {
        botaoRegistrar.setOnClickListener {
            val email = campoEmail.text.toString().trim()
            val senha = campoSenha.text.toString()
            val confirmarSenha = campoConfirmarSenha.text.toString()
            
            // Limpar erros anteriores
            campoEmail.error = null
            campoSenha.error = null
            campoConfirmarSenha.error = null
            
            // Validação básica
            if (email.isBlank()) {
                campoEmail.error = "Email é obrigatório"
                campoEmail.requestFocus()
                return@setOnClickListener
            }
            
            // Validação de formato de email
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                campoEmail.error = "Email inválido"
                campoEmail.requestFocus()
                return@setOnClickListener
            }
            
            if (senha.isBlank()) {
                campoSenha.error = "Senha é obrigatória"
                campoSenha.requestFocus()
                return@setOnClickListener
            }
            
            if (confirmarSenha.isBlank()) {
                campoConfirmarSenha.error = "Confirmação de senha é obrigatória"
                campoConfirmarSenha.requestFocus()
                return@setOnClickListener
            }
            
            // Validar se as senhas coincidem
            if (senha != confirmarSenha) {
                campoConfirmarSenha.error = "As senhas não coincidem"
                campoConfirmarSenha.requestFocus()
                return@setOnClickListener
            }
            
            // Validar tamanho mínimo da senha
            if (senha.length < 6) {
                campoSenha.error = "A senha deve ter pelo menos 6 caracteres"
                campoSenha.requestFocus()
                return@setOnClickListener
            }
            
            // Desabilitar botão durante o registro
            botaoRegistrar.isEnabled = false
            botaoRegistrar.text = "Registrando..."
            
            // Registrar no Supabase
            lifecycleScope.launch {
                val resultado = autenticacaoRepository.registrarUsuario(
                    email = email,
                    senha = senha,
                    nomeUsuario = email.substringBefore("@") // Usa a parte antes do @ como nome de usuário
                )
                
                botaoRegistrar.isEnabled = true
                botaoRegistrar.text = getString(R.string.sign_up)
                
                resultado.fold(
                    onSuccess = {
                        Toast.makeText(
                            this@TelaRegistroActivity,
                            "Registro realizado com sucesso!",
                            Toast.LENGTH_SHORT
                        ).show()
                        
                        // Redirecionar para tela de login
                        val intent = Intent(this@TelaRegistroActivity, TelaLoginActivity::class.java)
                        startActivity(intent)
                        finish()
                    },
                    onFailure = { erro ->
                        val mensagemErro = when {
                            erro.message?.contains("already registered", ignoreCase = true) == true -> 
                                "Este email já está cadastrado"
                            erro.message?.contains("invalid", ignoreCase = true) == true -> 
                                "Email ou senha inválidos"
                            else -> 
                                "Erro ao registrar: ${erro.message ?: "Erro desconhecido"}"
                        }
                        
                        Toast.makeText(
                            this@TelaRegistroActivity,
                            mensagemErro,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                )
            }
        }
    }
    
    private fun configurarValidacaoSenha() {
        // Limpar erro quando o usuário começar a digitar
        campoConfirmarSenha.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                campoConfirmarSenha.error = null
            }
        }
        
        // Validar em tempo real quando o usuário digitar
        campoConfirmarSenha.setOnEditorActionListener { _, _, _ ->
            validarSenhas()
            false
        }
    }
    
    private fun validarSenhas(): Boolean {
        val senha = campoSenha.text.toString()
        val confirmarSenha = campoConfirmarSenha.text.toString()
        
        return if (senha.isNotEmpty() && confirmarSenha.isNotEmpty() && senha != confirmarSenha) {
            campoConfirmarSenha.error = "As senhas não coincidem"
            false
        } else {
            campoConfirmarSenha.error = null
            true
        }
    }
}

