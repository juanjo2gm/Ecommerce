package com.jjromeroapp.ecommerceapp.ui;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.jjromeroapp.ecommerceapp.R;

// Actividad principal de la aplicación
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Habilita el modo edge-to-edge para que la app ocupe toda la pantalla
        EdgeToEdge.enable(this);
        // Establece el layout de la actividad
        setContentView(R.layout.activity_main);

        // Configura el listener para gestionar los insets (espacios de las barras del sistema)
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    // Obtiene los insets de las barras del sistema (status bar, navigation bar)
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    // Aplica el padding correspondiente para evitar que el contenido se solape con las barras
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });
    }
}
