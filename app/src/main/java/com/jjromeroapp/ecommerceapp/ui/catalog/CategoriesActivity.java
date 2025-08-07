package com.jjromeroapp.ecommerceapp.ui.catalog;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.BaseActivity;
import com.jjromeroapp.ecommerceapp.model.Category;
import com.jjromeroapp.ecommerceapp.adapter.CategoryAdapter;
import com.jjromeroapp.ecommerceapp.adapter.CategoryAdapterUser;
import com.jjromeroapp.ecommerceapp.data.DatabaseHelper;
import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.ui.admin.AdminMenuActivity;

import java.util.ArrayList;
import java.util.List;

public class CategoriesActivity extends BaseActivity {

    private RecyclerView rvCategories;
    private CategoryAdapter adapter;           // Para admin
    private CategoryAdapterUser userAdapter;   // Para usuario normal
    private DatabaseHelper dbHelper;
    private Button btnAddCategory;
    private Button btnBackToAdminMenu;
    private boolean isAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);
        // Establece el menú inferior y selecciona la opción de catálogo
        setupBottomNavigation(R.id.nav_catalog);

        dbHelper = new DatabaseHelper(this);
        rvCategories = findViewById(R.id.rv_categories);
        btnAddCategory = findViewById(R.id.btn_add_category);
        btnBackToAdminMenu = findViewById(R.id.btn_back_to_admin_menu);

        // Verifica si el usuario es administrador usando las preferencias compartidas
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        String userType = prefs.getString("user_type", "cliente");
        isAdmin = "admin".equals(userType);

        // Toast de depuración para verificar el tipo de usuario (opcional)
        // Toast.makeText(this, "¿Es admin? " + isAdmin + " (userType: " + userType + ")", Toast.LENGTH_SHORT).show();

        // Configura la interfaz según el tipo de usuario
        if (isAdmin) {
            // Si es admin, muestra los botones de administración
            btnAddCategory.setVisibility(View.VISIBLE);
            btnBackToAdminMenu.setVisibility(View.VISIBLE);

            btnBackToAdminMenu.setOnClickListener(v -> {
                // Vuelve al menú de administración
                Intent intent = new Intent(CategoriesActivity.this, AdminMenuActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });

            btnAddCategory.setOnClickListener(v -> showAddEditCategoryDialog(null));

            // Configura el RecyclerView con un LinearLayoutManager
            rvCategories.setLayoutManager(new LinearLayoutManager(this));
        } else {
            // Si es usuario normal, oculta los botones de administración
            if (btnAddCategory != null) btnAddCategory.setVisibility(View.GONE);
            if (btnBackToAdminMenu != null) btnBackToAdminMenu.setVisibility(View.GONE);

            // Configura el RecyclerView con un GridLayoutManager (2 columnas)
            rvCategories.setLayoutManager(new GridLayoutManager(this, 2));
        }

        // Carga las categorías en la interfaz
        loadCategories();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recarga las categorías por si hubo cambios mientras la actividad no estaba visible
        loadCategories();
    }

    private void loadCategories() {
        // Obtiene todas las categorías de la base de datos
        List<Category> categoriesFromDb = dbHelper.getAllCategories();

        // Asigna el icono correspondiente a cada categoría
        List<Category> categoriesWithIcons = new ArrayList<>();
        for (Category cat : categoriesFromDb) {
            int iconResId = getIconResIdForCategory(cat.getName());
            categoriesWithIcons.add(new Category(cat.getId(), cat.getName(), iconResId));
        }

        // Toast de depuración para mostrar el número de categorías encontradas (opcional)
        // Toast.makeText(this, "Categorías encontradas: " + categoriesWithIcons.size(), Toast.LENGTH_SHORT).show();

        if (isAdmin) {
            // Adaptador para administradores (con botones de editar/eliminar)
            if (adapter == null) {
                adapter = new CategoryAdapter(this, categoriesWithIcons, new CategoryAdapter.OnCategoryActionListener() {
                    @Override
                    public void onEdit(Category category) { showAddEditCategoryDialog(category); }
                    @Override
                    public void onDelete(Category category) { showDeleteConfirmationDialog(category); }
                    @Override
                    public void onClick(Category category) {
                        // Al hacer clic en una categoría, muestra los productos de esa categoría
                        Intent intent = new Intent(CategoriesActivity.this, ProductListActivity.class);
                        intent.putExtra("category_id", category.getId());
                        intent.putExtra("category_name", category.getName());
                        startActivity(intent);
                    }
                });
                rvCategories.setAdapter(adapter);
            } else {
                adapter.updateCategories(categoriesWithIcons);
            }
        } else {
            // Adaptador visual para usuario normal (sin botones de editar/eliminar)
            if (userAdapter == null) {
                userAdapter = new CategoryAdapterUser(this, categoriesWithIcons, category -> {
                    // Al hacer clic en una categoría, muestra los productos de esa categoría
                    Intent intent = new Intent(CategoriesActivity.this, ProductListActivity.class);
                    intent.putExtra("category_id", category.getId());
                    intent.putExtra("category_name", category.getName());
                    startActivity(intent);
                });
                rvCategories.setAdapter(userAdapter);
            } else {
                userAdapter.updateCategories(categoriesWithIcons);
            }
        }
    }

    // Devuelve el ID del recurso drawable del icono correspondiente a la categoría
    private int getIconResIdForCategory(String categoryName) {
        switch (categoryName.toLowerCase()) {
            case "cpu": return R.drawable.ic_cpu;
            case "gpu": return R.drawable.ic_gpu;
            case "ram": return R.drawable.ic_ram;
            case "motherboard": return R.drawable.ic_motherboard;
            case "psu": return R.drawable.ic_psu;
            default: return R.drawable.ic_catalog; // Icono por defecto
        }
    }

    // Muestra un diálogo para agregar o editar una categoría
    private void showAddEditCategoryDialog(Category category) {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Nombre de la categoría");
        if (category != null) input.setText(category.getName());

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(category == null ? "Agregar categoría" : "Editar categoría");
        builder.setView(input);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success;
            if (category == null) {
                long id = dbHelper.insertCategory(name);
                success = id > 0;
            } else {
                success = dbHelper.updateCategory(category.getId(), name);
            }

            if (success) {
                Toast.makeText(this, category == null ? "Categoría agregada" : "Categoría actualizada", Toast.LENGTH_SHORT).show();
                loadCategories();
            } else {
                Toast.makeText(this, "Error al guardar la categoría", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // Muestra un diálogo de confirmación para eliminar una categoría
    private void showDeleteConfirmationDialog(Category category) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar categoría")
                .setMessage("¿Estás seguro de que quieres eliminar la categoría \"" + category.getName() + "\"?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    boolean success = dbHelper.deleteCategory(category.getId());
                    if (success) {
                        Toast.makeText(this, "Categoría eliminada", Toast.LENGTH_SHORT).show();
                        loadCategories();
                    } else {
                        Toast.makeText(this, "Error al eliminar la categoría", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

}
