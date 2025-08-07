package com.jjromeroapp.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.jjromeroapp.ecommerceapp.ui.cart.CartActivity;
import com.jjromeroapp.ecommerceapp.ui.catalog.CategoriesActivity;
import com.jjromeroapp.ecommerceapp.ui.profile.ProfileActivity;

// Clase base abstracta para actividades que necesitan el menú inferior de navegación
public abstract class BaseActivity extends AppCompatActivity {

    protected BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Nota: No seteamos aquí un layout, lo hace cada Activity hija.
    }

    /**
     * Configura el menú inferior de navegación y maneja la navegación entre pantallas principales.
     * @param selectedItemId ID del ítem del menú que debe mostrarse seleccionado.
     */
    protected void setupBottomNavigation(int selectedItemId) {
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(selectedItemId);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            // Navegación a la pantalla de catálogo
            if (id == R.id.nav_catalog) {
                // Si NO estamos ya en la pantalla principal de categorías, navega a ella
                if (!(this instanceof CategoriesActivity)) {
                    Intent intent = new Intent(this, CategoriesActivity.class);
                    // Limpia el back stack para evitar volver atrás a pantallas hijas
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    overridePendingTransition(0, 0); // Sin animación
                    finish();
                }
                return true;
            }
            // Navegación a la pantalla del carrito
            else if (id == R.id.nav_cart) {
                if (!(this instanceof CartActivity)) {
                    Intent intent = new Intent(this, CartActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    overridePendingTransition(0, 0);
                    finish();
                }
                return true;
            }
            // Navegación a la pantalla de perfil
            else if (id == R.id.nav_profile) {
                if (!(this instanceof ProfileActivity)) {
                    Intent intent = new Intent(this, ProfileActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    overridePendingTransition(0, 0);
                    finish();
                }
                return true;
            }

            return true;
        });
    }
}
