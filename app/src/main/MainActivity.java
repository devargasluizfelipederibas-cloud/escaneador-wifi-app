package com.nexus.escaneador;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        TextView texto = new TextView(this);
        texto.setText("Nexus Connect — funcionando!");
        texto.setTextSize(24);
        texto.setPadding(40, 40, 40, 40);
        
        setContentView(texto);
    }
}
