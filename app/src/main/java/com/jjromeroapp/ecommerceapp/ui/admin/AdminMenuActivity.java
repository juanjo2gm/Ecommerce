package com.jjromeroapp.ecommerceapp.ui.admin;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.jjromeroapp.ecommerceapp.ui.catalog.CategoriesActivity;
import com.jjromeroapp.ecommerceapp.R;

// Actividad que muestra el menú principal de administración
public class AdminMenuActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Asocia el layout de la actividad
        setContentView(R.layout.activity_admin_menu);

        // Configura el listener del botón para gestionar productos
        findViewById(R.id.btn_manage_products).setOnClickListener(v ->
                // Inicia la actividad de gestión de productos
                startActivity(new Intent(this, ManageProductsActivity.class)));

        // Configura el listener del botón para gestionar categorías
        findViewById(R.id.btn_manage_categories).setOnClickListener(v ->
                // Inicia la actividad de gestión de categorías
                startActivity(new Intent(this, CategoriesActivity.class)));
    }
}
