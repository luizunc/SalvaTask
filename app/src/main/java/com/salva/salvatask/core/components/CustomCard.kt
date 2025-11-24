package com.salva.salvatask.core.components

import android.content.Context
import android.util.AttributeSet
import androidx.cardview.widget.CardView
import com.salva.salvatask.R

/**
 * Card customizado reutilizável
 * Mantém consistência visual em toda a aplicação
 */
class CustomCard @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : CardView(context, attrs, defStyleAttr) {
    
    init {
        // Configurações padrão do card
        cardElevation = 2f
        radius = 12f
        setCardBackgroundColor(context.getColor(R.color.card_white))
    }
}







