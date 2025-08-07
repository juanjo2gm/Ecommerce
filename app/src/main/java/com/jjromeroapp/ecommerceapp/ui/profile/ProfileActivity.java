package com.jjromeroapp.ecommerceapp.ui.profile;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import androidx.annotation.Nullable;

import com.jjromeroapp.ecommerceapp.BaseActivity;
import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.ui.user.LoginActivity;

// Actividad principal del perfil de usuario
public class ProfileActivity extends BaseActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        // Establece el menú inferior y selecciona la opción de perfil como activa
        setupBottomNavigation(R.id.nav_profile);

        Button btnHistorial = findViewById(R.id.btn_historial);
        Button btnFacturas = findViewById(R.id.btn_facturas);
        Button btnLogout = findViewById(R.id.btn_logout);

        // Configura el botón para ver el historial de pedidos
        btnHistorial.setOnClickListener(v -> {
            startActivity(new Intent(this, OrderHistoryActivity.class));
        });

        // Configura el botón para ver el historial de facturas
        btnFacturas.setOnClickListener(v -> {
            startActivity(new Intent(this, InvoicesActivity.class));
        });

        // Configura el botón para cerrar sesión
        btnLogout.setOnClickListener(v -> {
            // Limpia las preferencias compartidas (cierra la sesión)
            SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
            prefs.edit().clear().apply();

            // Redirige al usuario a la actividad de login y limpia la pila de actividades
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
