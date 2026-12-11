package com.nexus.escaneador

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val texto = TextView(this)
        texto.text = "Nexus Connect — funcionando!"
        texto.textSize = 24f
        texto.setPadding(40, 40, 40, 40)
        
        setContentView(texto)
    }
}
