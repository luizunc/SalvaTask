package com.salva.salvatask.core.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Utilitário para formatação de datas
 */
object DateFormatter {
    
    private val brazilLocale = Locale.Builder().setLanguage("pt").setRegion("BR").build()
    private val displayFormat = SimpleDateFormat(Constants.DateFormat.DISPLAY, brazilLocale)
    private val displayWithTimeFormat = SimpleDateFormat(Constants.DateFormat.DISPLAY_WITH_TIME, brazilLocale)
    private val apiFormat = SimpleDateFormat(Constants.DateFormat.API, brazilLocale)
    
    /**
     * Formata data para exibição (dd/MM/yyyy)
     */
    fun formatDisplay(date: Date): String {
        return displayFormat.format(date)
    }
    
    /**
     * Formata data com hora para exibição (dd/MM/yyyy HH:mm)
     */
    fun formatDisplayWithTime(date: Date): String {
        return displayWithTimeFormat.format(date)
    }
    
    /**
     * Formata data para API (yyyy-MM-dd'T'HH:mm:ss)
     */
    fun formatApi(date: Date): String {
        return apiFormat.format(date)
    }
    
    /**
     * Formata horário (HH:mm)
     */
    fun formatTime(date: Date): String {
        return SimpleDateFormat("HH:mm", brazilLocale).format(date)
    }
    
    /**
     * Formata intervalo de horário (HH:mm - HH:mm)
     */
    fun formatTimeRange(start: Date, end: Date): String {
        return "${formatTime(start)} - ${formatTime(end)}"
    }
    
    /**
     * Formata string de data para exibição
     */
    fun formatarData(dataString: String, formato: String = DISPLAY): String {
        return try {
            val formatoEntrada = when {
                dataString.contains("T") -> SimpleDateFormat("yyyy-MM-dd", brazilLocale)
                dataString.contains("/") -> SimpleDateFormat("dd/MM/yyyy", brazilLocale)
                else -> SimpleDateFormat("yyyy-MM-dd", brazilLocale)
            }
            val date = formatoEntrada.parse(dataString)
            if (date != null) {
                when (formato) {
                    DISPLAY -> displayFormat.format(date)
                    DISPLAY_WITH_TIME -> displayWithTimeFormat.format(date)
                    else -> displayFormat.format(date)
                }
            } else {
                dataString
            }
        } catch (e: Exception) {
            dataString
        }
    }
    
    const val DISPLAY = "DISPLAY"
    const val DISPLAY_WITH_TIME = "DISPLAY_WITH_TIME"
}

