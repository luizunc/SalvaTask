package com.salva.salvatask.core.navigation

import android.content.Context
import android.content.Intent
import androidx.fragment.app.Fragment
import com.salva.salvatask.MainActivity
import com.salva.salvatask.feature.login.TelaLoginActivity
import com.salva.salvatask.feature.registro.TelaRegistroActivity
import com.salva.salvatask.feature.tarefas.CriarTarefaActivity

/**
 * Gerenciador centralizado de navegação do aplicativo
 * Responsável por todas as transições entre telas
 */
object NavigationManager {
    
    /**
     * Navega para a tela principal após login bem-sucedido
     */
    fun navigateToMain(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        context.startActivity(intent)
    }
    
    /**
     * Navega para a tela de login
     */
    fun navigateToLogin(context: Context) {
        val intent = Intent(context, TelaLoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        context.startActivity(intent)
    }
    
    /**
     * Navega para a tela de registro
     */
    fun navigateToRegister(context: Context) {
        val intent = Intent(context, TelaRegistroActivity::class.java)
        context.startActivity(intent)
    }
    
    /**
     * Navega para a tela de criar tarefa
     */
    fun navigateToCreateTask(context: Context) {
        val intent = Intent(context, CriarTarefaActivity::class.java)
        context.startActivity(intent)
    }
    
    /**
     * Enum para identificar os fragments principais
     */
    enum class MainFragment {
        HOME,
        TASKS,
        INBOX,
        PROFILE
    }
}







