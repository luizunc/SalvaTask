package com.salva.salvatask.core.utils

/**
 * Constantes globais da aplicação
 */
object Constants {
    
    // SharedPreferences Keys
    object Prefs {
        const val REMEMBER_ME = "remember_me"
        const val USER_EMAIL = "user_email"
        const val USER_TOKEN = "user_token"
        const val BIOMETRIC_ENABLED = "biometric_enabled"
        const val ENCRYPTED_PASSWORD = "encrypted_password"
    }
    
    // Request Codes
    object RequestCode {
        const val CREATE_TASK = 1001
        const val EDIT_TASK = 1002
    }
    
    // Date Formats
    object DateFormat {
        const val DISPLAY = "dd/MM/yyyy"
        const val DISPLAY_WITH_TIME = "dd/MM/yyyy HH:mm"
        const val API = "yyyy-MM-dd'T'HH:mm:ss"
    }
    
    // Validation
    object Validation {
        const val MIN_PASSWORD_LENGTH = 6
        const val MAX_EMAIL_LENGTH = 255
    }
    
    // Pagination
    object Pagination {
        const val PAGE_SIZE = 20
        const val INITIAL_PAGE = 1
    }
}



