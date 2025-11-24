package com.salva.salvatask.core.services

import android.content.Context
import android.content.SharedPreferences

/**
 * Serviço para gerenciamento de armazenamento local
 * Usa SharedPreferences para persistência de dados simples
 */
class StorageService(private val context: Context) {
    
    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("SalvaTaskPrefs", Context.MODE_PRIVATE)
    }
    
    /**
     * Salva um valor string
     */
    fun saveString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }
    
    /**
     * Recupera um valor string
     */
    fun getString(key: String, defaultValue: String = ""): String {
        return prefs.getString(key, defaultValue) ?: defaultValue
    }
    
    /**
     * Salva um valor booleano
     */
    fun saveBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }
    
    /**
     * Recupera um valor booleano
     */
    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return prefs.getBoolean(key, defaultValue)
    }
    
    /**
     * Remove uma chave
     */
    fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }
    
    /**
     * Limpa todos os dados
     */
    fun clear() {
        prefs.edit().clear().apply()
    }
}







