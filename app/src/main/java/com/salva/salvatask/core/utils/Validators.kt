package com.salva.salvatask.core.utils

import android.util.Patterns

/**
 * Utilitários para validação de dados
 */
object Validators {
    
    /**
     * Valida formato de email
     */
    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && 
               Patterns.EMAIL_ADDRESS.matcher(email).matches() &&
               email.length <= Constants.Validation.MAX_EMAIL_LENGTH
    }
    
    /**
     * Valida senha (mínimo de caracteres)
     */
    fun isValidPassword(password: String): Boolean {
        return password.length >= Constants.Validation.MIN_PASSWORD_LENGTH
    }
    
    /**
     * Valida se as senhas coincidem
     */
    fun passwordsMatch(password: String, confirmPassword: String): Boolean {
        return password == confirmPassword
    }
    
    /**
     * Valida se o campo não está vazio
     */
    fun isNotEmpty(value: String?): Boolean {
        return !value.isNullOrBlank()
    }
    
    /**
     * Valida comprimento mínimo
     */
    fun hasMinLength(value: String, minLength: Int): Boolean {
        return value.length >= minLength
    }
}







