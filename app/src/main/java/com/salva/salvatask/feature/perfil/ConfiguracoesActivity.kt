package com.salva.salvatask.feature.perfil

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowInsetsController
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.switchmaterial.SwitchMaterial
import com.salva.salvatask.R
import com.salva.salvatask.core.services.BiometricHelper
import com.salva.salvatask.core.services.StorageService
import com.salva.salvatask.core.utils.Constants

class ConfiguracoesActivity : AppCompatActivity() {
    
    private lateinit var switchBiometria: SwitchMaterial
    private lateinit var switchNotificacoes: SwitchMaterial
    
    private val storageService by lazy { StorageService(this) }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_configuracoes)
        
        // Configurar status bar para combinar com o header colorido
        configurarStatusBar()
        
        inicializarViews()
        configurarListeners()
        carregarConfiguracoes()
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
        switchBiometria = findViewById(R.id.switchBiometria)
        switchNotificacoes = findViewById(R.id.switchNotificacoes)
        
        findViewById<android.view.View>(R.id.botaoVoltar).setOnClickListener {
            finish()
        }
        
        findViewById<android.view.View>(R.id.itemAlterarSenha).setOnClickListener {
            val intent = Intent(this, AlterarSenhaActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun configurarListeners() {
        configurarSwitchBiometria()
    }
    
    private fun carregarConfiguracoes() {
        // Carregar estado salvo do switch de biometria
        val biometriaAtivada = storageService.getBoolean(Constants.Prefs.BIOMETRIC_ENABLED, false)
        switchBiometria.isChecked = biometriaAtivada
        
        // Verificar se o dispositivo suporta biometria
        val biometriaDisponivel = BiometricHelper.isBiometricAvailable(this)
        switchBiometria.isEnabled = biometriaDisponivel
        
        if (!biometriaDisponivel) {
            switchBiometria.isChecked = false
        }
        
        // Configurar switch de notificações
        switchNotificacoes.isChecked = true
    }
    
    private fun configurarSwitchBiometria() {
        switchBiometria.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // Verificar se o dispositivo suporta biometria
                if (!BiometricHelper.isBiometricAvailable(this)) {
                    switchBiometria.isChecked = false
                    Toast.makeText(
                        this,
                        "Biometria não disponível neste dispositivo",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnCheckedChangeListener
                }
                
                // Testar autenticação biométrica antes de ativar
                BiometricHelper.showBiometricPrompt(
                    activity = this,
                    title = "Ativar Biometria",
                    subtitle = "Autentique-se para ativar o login biométrico",
                    onSuccess = {
                        // Salvar preferência
                        storageService.saveBoolean(Constants.Prefs.BIOMETRIC_ENABLED, true)
                        Toast.makeText(
                            this,
                            "Biometria ativada com sucesso!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onError = { erro ->
                        // Reverter switch se falhar
                        switchBiometria.isChecked = false
                        Toast.makeText(
                            this,
                            "Erro ao ativar biometria: $erro",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            } else {
                // Desativar biometria e remover senha criptografada
                storageService.saveBoolean(Constants.Prefs.BIOMETRIC_ENABLED, false)
                storageService.remove(Constants.Prefs.ENCRYPTED_PASSWORD)
                Toast.makeText(
                    this,
                    "Biometria desativada",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}

