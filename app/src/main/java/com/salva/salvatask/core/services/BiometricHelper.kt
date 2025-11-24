package com.salva.salvatask.core.services

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity

class BiometricHelper {
    
    companion object {
        /**
         * Verifica se o dispositivo suporta autenticação biométrica
         */
        fun isBiometricAvailable(context: Context): Boolean {
            val biometricManager = BiometricManager.from(context)
            return when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK)) {
                BiometricManager.BIOMETRIC_SUCCESS -> true
                else -> false
            }
        }
        
        /**
         * Exibe o prompt de autenticação biométrica
         */
        fun showBiometricPrompt(
            activity: FragmentActivity,
            title: String = "Autenticação Biométrica",
            subtitle: String = "Use sua biometria para fazer login",
            negativeButtonText: String = "Cancelar",
            onSuccess: () -> Unit,
            onError: (String) -> Unit
        ) {
            val executor = ContextCompat.getMainExecutor(activity)
            val biometricPrompt = BiometricPrompt(
                activity,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        onSuccess()
                    }
                    
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        if (errorCode != BiometricPrompt.ERROR_USER_CANCELED && 
                            errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                            onError(errString.toString())
                        }
                    }
                    
                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        onError("Autenticação falhou. Tente novamente.")
                    }
                }
            )
            
            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setNegativeButtonText(negativeButtonText)
                .build()
            
            biometricPrompt.authenticate(promptInfo)
        }
        
        /**
         * Exibe o prompt de autenticação biométrica em um Fragment
         */
        fun showBiometricPrompt(
            fragment: Fragment,
            title: String = "Autenticação Biométrica",
            subtitle: String = "Use sua biometria para fazer login",
            negativeButtonText: String = "Cancelar",
            onSuccess: () -> Unit,
            onError: (String) -> Unit
        ) {
            val executor = ContextCompat.getMainExecutor(fragment.requireContext())
            val biometricPrompt = BiometricPrompt(
                fragment,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        onSuccess()
                    }
                    
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        if (errorCode != BiometricPrompt.ERROR_USER_CANCELED && 
                            errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                            onError(errString.toString())
                        }
                    }
                    
                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        onError("Autenticação falhou. Tente novamente.")
                    }
                }
            )
            
            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setNegativeButtonText(negativeButtonText)
                .build()
            
            biometricPrompt.authenticate(promptInfo)
        }
    }
}

