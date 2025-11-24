package com.salva.salvatask.core.components

import android.content.Context
import android.util.AttributeSet
import com.google.android.material.button.MaterialButton

/**
 * Botão customizado reutilizável
 * Mantém consistência visual em toda a aplicação
 */
class CustomButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : MaterialButton(context, attrs, defStyleAttr) {
    
    init {
        // Configurações padrão do botão
        cornerRadius = 12
        textSize = 16f
        isAllCaps = false
    }
}







