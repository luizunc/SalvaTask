package com.salva.salvatask.feature.login

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.animation.BounceInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.salva.salvatask.R
import com.salva.salvatask.core.navigation.NavigationManager
import com.salva.salvatask.core.services.BiometricHelper
import com.salva.salvatask.core.services.EncryptionService
import com.salva.salvatask.core.services.StorageService
import com.salva.salvatask.core.utils.Constants
import com.salva.salvatask.core.utils.Validators
import com.salva.salvatask.data.repository.AutenticacaoRepository
import com.salva.salvatask.feature.registro.TelaRegistroActivity
import kotlinx.coroutines.launch

class TelaLoginActivity : AppCompatActivity() {
    
    private lateinit var emailInputLayout: TextInputLayout
    private lateinit var passwordInputLayout: TextInputLayout
    private lateinit var campoEmail: TextInputEditText
    private lateinit var campoSenha: TextInputEditText
    private lateinit var botaoEntrar: MaterialButton
    private lateinit var linkRegistrar: TextView
    private lateinit var switchLembrarMe: SwitchMaterial
    
    private val autenticacaoRepository by lazy { AutenticacaoRepository() }
    private val storageService by lazy { StorageService(this) }
    private val encryptionService by lazy { EncryptionService(this) }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tela_login)
        
        inicializarViews()
        carregarEmailSalvo()
        configurarLinkRegistrar()
        configurarBotaoEntrar()
        configurarAnimacaoSwitch()
        
        // Verificar se deve usar biometria
        verificarEUsarBiometria()
    }
    
    private fun inicializarViews() {
        emailInputLayout = findViewById(R.id.emailInputLayout)
        passwordInputLayout = findViewById(R.id.passwordInputLayout)
        campoEmail = findViewById(R.id.emailEditText)
        campoSenha = findViewById(R.id.passwordEditText)
        botaoEntrar = findViewById(R.id.signInButton)
        linkRegistrar = findViewById(R.id.signUpLink)
        switchLembrarMe = findViewById(R.id.rememberMeSwitch)
    }
    
    private fun carregarEmailSalvo() {
        val emailSalvo = storageService.getString(Constants.Prefs.USER_EMAIL)
        val lembrarMeAtivado = storageService.getBoolean(Constants.Prefs.REMEMBER_ME, false)
        
        // Carregar email se houver e se "Lembrar-me" estiver ativado
        if (emailSalvo.isNotEmpty() && lembrarMeAtivado) {
            campoEmail.setText(emailSalvo)
        }
        
        // Configurar estado do switch e cor visual baseado no estado salvo
        switchLembrarMe.isChecked = lembrarMeAtivado
        atualizarCorSwitch(switchLembrarMe, lembrarMeAtivado)
    }
    
    private fun configurarLinkRegistrar() {
        val textoCompleto = getString(R.string.dont_have_account)
        val textoFormatado = SpannableString(textoCompleto)
        
        val textoRegistrar = "Registrar"
        val indiceInicio = textoCompleto.indexOf(textoRegistrar)
        val indiceFim = indiceInicio + textoRegistrar.length
        
        if (indiceInicio >= 0) {
            val corAcento = ContextCompat.getColor(this, R.color.accent_primary)
            textoFormatado.setSpan(
                ForegroundColorSpan(corAcento),
                indiceInicio,
                indiceFim,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        
        linkRegistrar.text = textoFormatado
        linkRegistrar.setOnClickListener {
            val intent = Intent(this, TelaRegistroActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun configurarBotaoEntrar() {
        botaoEntrar.setOnClickListener {
            val email = campoEmail.text.toString().trim()
            val senha = campoSenha.text.toString()
            
            // Limpar erros anteriores
            campoEmail.error = null
            campoSenha.error = null
            
            // Validação básica
            if (email.isBlank()) {
                campoEmail.error = "Email é obrigatório"
                campoEmail.requestFocus()
                return@setOnClickListener
            }
            
            // Validação de formato de email
            if (!Validators.isValidEmail(email)) {
                campoEmail.error = "Email inválido"
                campoEmail.requestFocus()
                return@setOnClickListener
            }
            
            if (!Validators.isValidPassword(senha)) {
                campoSenha.error = "Senha deve ter no mínimo ${com.salva.salvatask.core.utils.Constants.Validation.MIN_PASSWORD_LENGTH} caracteres"
                campoSenha.requestFocus()
                return@setOnClickListener
            }
            
            // Desabilitar botão durante o login
            botaoEntrar.isEnabled = false
            botaoEntrar.text = "Entrando..."
            
            // Fazer login no Supabase
            lifecycleScope.launch {
                val resultado = autenticacaoRepository.fazerLogin(
                    email = email,
                    senha = senha
                )
                
                botaoEntrar.isEnabled = true
                botaoEntrar.text = getString(R.string.sign_in)
                
                resultado.fold(
                    onSuccess = {
                        // Salvar email se "Lembrar-me" estiver ativado
                        if (switchLembrarMe.isChecked) {
                            storageService.saveString(Constants.Prefs.USER_EMAIL, email)
                            storageService.saveBoolean(Constants.Prefs.REMEMBER_ME, true)
                            
                            // Se biometria estiver ativada, salvar senha criptografada
                            val biometriaAtivada = storageService.getBoolean(Constants.Prefs.BIOMETRIC_ENABLED, false)
                            if (biometriaAtivada) {
                                val senhaCriptografada = encryptionService.encrypt(senha)
                                if (senhaCriptografada != null) {
                                    storageService.saveString(Constants.Prefs.ENCRYPTED_PASSWORD, senhaCriptografada)
                                }
                            }
                        } else {
                            // Remover email salvo se "Lembrar-me" estiver desativado
                            storageService.remove(Constants.Prefs.USER_EMAIL)
                            storageService.remove(Constants.Prefs.ENCRYPTED_PASSWORD)
                            storageService.saveBoolean(Constants.Prefs.REMEMBER_ME, false)
                        }
                        
                        Toast.makeText(
                            this@TelaLoginActivity,
                            "Login realizado com sucesso!",
                            Toast.LENGTH_SHORT
                        ).show()
                        
                        // Redirecionar para tela principal do app usando NavigationManager
                        NavigationManager.navigateToMain(this@TelaLoginActivity)
                        finish()
                    },
                    onFailure = { erro ->
                        val mensagemErro = when {
                            erro.message?.contains("invalid", ignoreCase = true) == true -> 
                                "Email ou senha inválidos"
                            erro.message?.contains("not found", ignoreCase = true) == true -> 
                                "Email não encontrado"
                            else -> 
                                "Erro ao fazer login: ${erro.message ?: "Erro desconhecido"}"
                        }
                        
                        Toast.makeText(
                            this@TelaLoginActivity,
                            mensagemErro,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                )
            }
        }
    }
    
    private fun configurarAnimacaoSwitch() {
        // O estado e cor já foram configurados em carregarEmailSalvo()
        // Agora apenas configuramos o listener para mudanças futuras
        
        switchLembrarMe.setOnCheckedChangeListener { _, isChecked ->
            atualizarCorSwitch(switchLembrarMe, isChecked)
            
            if (isChecked) {
                // Animação quando liga (ON) - Cresce e faz bounce
                animarSwitchLigado(switchLembrarMe)
                // Salvar estado do switch imediatamente
                storageService.saveBoolean(Constants.Prefs.REMEMBER_ME, true)
            } else {
                // Animação quando desliga (OFF) - Rotaciona e encolhe
                animarSwitchDesligado(switchLembrarMe)
                // Remover email salvo quando desativar e salvar estado
                storageService.remove(Constants.Prefs.USER_EMAIL)
                storageService.saveBoolean(Constants.Prefs.REMEMBER_ME, false)
            }
        }
    }
    
    private fun atualizarCorSwitch(switch: SwitchMaterial, isChecked: Boolean) {
        val corAtiva = ContextCompat.getColor(this, R.color.accent_primary)
        val corInativa = ContextCompat.getColor(this, R.color.switch_inactive)
        
        if (isChecked) {
            // Azul quando ativo
            switch.thumbTintList = android.content.res.ColorStateList.valueOf(corAtiva)
            switch.trackTintList = android.content.res.ColorStateList.valueOf(corAtiva)
        } else {
            // Cinza quando inativo
            switch.thumbTintList = android.content.res.ColorStateList.valueOf(corInativa)
            switch.trackTintList = android.content.res.ColorStateList.valueOf(corInativa)
        }
    }
    
    private fun animarSwitchLigado(switch: SwitchMaterial) {
        val scaleX = ObjectAnimator.ofFloat(switch, View.SCALE_X, 1f, 1.2f, 1f)
        val scaleY = ObjectAnimator.ofFloat(switch, View.SCALE_Y, 1f, 1.2f, 1f)
        val rotation = ObjectAnimator.ofFloat(switch, View.ROTATION, 0f, 10f, -10f, 0f)
        
        scaleX.duration = 300
        scaleY.duration = 300
        rotation.duration = 400
        
        scaleX.interpolator = OvershootInterpolator()
        scaleY.interpolator = OvershootInterpolator()
        rotation.interpolator = BounceInterpolator()
        
        val animatorSet = AnimatorSet()
        animatorSet.playTogether(scaleX, scaleY, rotation)
        animatorSet.start()
    }
    
    private fun animarSwitchDesligado(switch: SwitchMaterial) {
        val scaleX = ObjectAnimator.ofFloat(switch, View.SCALE_X, 1f, 0.8f, 1f)
        val scaleY = ObjectAnimator.ofFloat(switch, View.SCALE_Y, 1f, 0.8f, 1f)
        val alpha = ObjectAnimator.ofFloat(switch, View.ALPHA, 1f, 0.6f, 1f)
        
        scaleX.duration = 250
        scaleY.duration = 250
        alpha.duration = 250
        
        val animatorSet = AnimatorSet()
        animatorSet.playTogether(scaleX, scaleY, alpha)
        animatorSet.start()
    }
    
    private fun verificarEUsarBiometria() {
        val biometriaAtivada = storageService.getBoolean(Constants.Prefs.BIOMETRIC_ENABLED, false)
        val emailSalvo = storageService.getString(Constants.Prefs.USER_EMAIL)
        
        // Só usar biometria se estiver ativada, houver email salvo e dispositivo suportar
        if (biometriaAtivada && emailSalvo.isNotEmpty() && 
            BiometricHelper.isBiometricAvailable(this)) {
            
            // Aguardar um pouco para a tela carregar completamente
            campoEmail.postDelayed({
                BiometricHelper.showBiometricPrompt(
                    activity = this,
                    title = "Login com Biometria",
                    subtitle = "Use sua biometria para fazer login",
                    onSuccess = {
                        // Buscar senha salva (se houver) ou fazer login direto
                        // Como não salvamos senha por segurança, vamos apenas preencher o email
                        // O usuário ainda precisa digitar a senha ou podemos usar token
                        fazerLoginComBiometria(emailSalvo)
                    },
                    onError = { erro ->
                        // Se falhar, apenas não faz nada - usuário pode fazer login manual
                    }
                )
            }, 500)
        }
    }
    
    private fun fazerLoginComBiometria(email: String) {
        // Recuperar senha criptografada
        val senhaCriptografada = storageService.getString(Constants.Prefs.ENCRYPTED_PASSWORD)
        
        if (senhaCriptografada.isEmpty()) {
            // Se não houver senha salva, apenas preencher email
            campoEmail.setText(email)
            campoSenha.requestFocus()
            Toast.makeText(
                this,
                "Autenticação biométrica confirmada. Digite sua senha.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        
        // Descriptografar senha
        val senha = encryptionService.decrypt(senhaCriptografada)
        
        if (senha == null || senha.isEmpty()) {
            // Se falhar ao descriptografar, apenas preencher email
            campoEmail.setText(email)
            campoSenha.requestFocus()
            Toast.makeText(
                this,
                "Erro ao recuperar senha. Digite sua senha manualmente.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        
        // Fazer login automático com email e senha descriptografada
        lifecycleScope.launch {
            botaoEntrar.isEnabled = false
            botaoEntrar.text = "Entrando..."
            
            val resultado = autenticacaoRepository.fazerLogin(
                email = email,
                senha = senha
            )
            
            botaoEntrar.isEnabled = true
            botaoEntrar.text = getString(R.string.sign_in)
            
            resultado.fold(
                onSuccess = {
                    Toast.makeText(
                        this@TelaLoginActivity,
                        "Login realizado com sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()
                    
                    // Redirecionar para tela principal do app
                    NavigationManager.navigateToMain(this@TelaLoginActivity)
                    finish()
                },
                onFailure = { erro ->
                    // Se falhar, preencher email e pedir senha manualmente
                    campoEmail.setText(email)
                    campoSenha.requestFocus()
                    
                    val mensagemErro = when {
                        erro.message?.contains("invalid", ignoreCase = true) == true -> 
                            "Erro ao fazer login automático. Digite sua senha."
                        else -> 
                            "Erro ao fazer login: ${erro.message ?: "Erro desconhecido"}"
                    }
                    
                    Toast.makeText(
                        this@TelaLoginActivity,
                        mensagemErro,
                        Toast.LENGTH_LONG
                    ).show()
                }
            )
        }
    }
}

