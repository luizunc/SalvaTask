package com.salva.salvatask.core.services

import android.content.Context
import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Serviço para criptografia simples de dados sensíveis
 * Usa AES para criptografar/descriptografar a senha
 */
class EncryptionService(private val context: Context) {
    
    private val algorithm = "AES/CBC/PKCS5Padding"
    private val keySize = 256
    
    /**
     * Gera ou recupera a chave de criptografia
     * A chave é salva de forma segura no SharedPreferences
     */
    private fun getOrCreateKey(): SecretKey {
        val prefs = context.getSharedPreferences("SalvaTaskPrefs", Context.MODE_PRIVATE)
        val keyString = prefs.getString("encryption_key", null)
        
        return if (keyString != null) {
            // Recuperar chave existente
            val keyBytes = Base64.decode(keyString, Base64.DEFAULT)
            SecretKeySpec(keyBytes, "AES")
        } else {
            // Gerar nova chave
            val keyGenerator = KeyGenerator.getInstance("AES")
            keyGenerator.init(keySize)
            val key = keyGenerator.generateKey()
            
            // Salvar chave
            val keyStringEncoded = Base64.encodeToString(key.encoded, Base64.DEFAULT)
            prefs.edit().putString("encryption_key", keyStringEncoded).apply()
            
            key
        }
    }
    
    /**
     * Criptografa uma string
     */
    fun encrypt(data: String): String? {
        return try {
            val key = getOrCreateKey()
            val cipher = Cipher.getInstance(algorithm)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            
            val encryptedBytes = cipher.doFinal(data.toByteArray(Charsets.UTF_8))
            val iv = cipher.iv
            
            // Combinar IV + dados criptografados
            val combined = ByteArray(iv.size + encryptedBytes.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(encryptedBytes, 0, combined, iv.size, encryptedBytes.size)
            
            Base64.encodeToString(combined, Base64.DEFAULT)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Descriptografa uma string
     */
    fun decrypt(encryptedData: String): String? {
        return try {
            val key = getOrCreateKey()
            val combined = Base64.decode(encryptedData, Base64.DEFAULT)
            
            // Extrair IV e dados criptografados
            // IV size para AES/CBC é 16 bytes (tamanho do bloco AES)
            val ivSize = 16
            if (combined.size < ivSize) {
                return null
            }
            
            val iv = ByteArray(ivSize)
            val encryptedBytes = ByteArray(combined.size - ivSize)
            
            System.arraycopy(combined, 0, iv, 0, ivSize)
            System.arraycopy(combined, ivSize, encryptedBytes, 0, encryptedBytes.size)
            
            val cipher = Cipher.getInstance(algorithm)
            val ivSpec = IvParameterSpec(iv)
            cipher.init(Cipher.DECRYPT_MODE, key, ivSpec)
            
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

