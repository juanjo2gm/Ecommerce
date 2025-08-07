package com.jjromeroapp.ecommerceapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen; // Importa la nueva API de Splash Screen

import com.jjromeroapp.ecommerceapp.ui.user.LoginActivity;

// Actividad de presentación (Splash Screen) de la aplicación
public class SplashActivity extends AppCompatActivity {
    private static final int SPLASH_DELAY = 2000; // Duración en milisegundos del splash

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Instala el Splash Screen (API de Android 12+ y compatibilidad)
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        // Espera el tiempo configurado y luego va a la actividad de login
        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish(); // Cierra la SplashActivity para que no se pueda volver atrás
        }, SPLASH_DELAY);
    }
}
