package com.jjromeroapp.ecommerceapp.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.BaseActivity;
import com.jjromeroapp.ecommerceapp.model.Product;
import com.jjromeroapp.ecommerceapp.adapter.ProductAdminAdapter;
import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.data.DatabaseHelper;
import com.jjromeroapp.ecommerceapp.model.Category;

import java.util.List;

// Actividad para gestionar productos (CRUD) desde el panel de administración
public class ManageProductsActivity extends BaseActivity {

    private RecyclerView rvProducts;
    private ProductAdminAdapter adapter;
    private DatabaseHelper dbHelper;
    private Button btnAddProduct, btnBackToAdminMenu;
    private List<Product> products;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_products);

        // Inicializa la base de datos y los componentes de la interfaz
        dbHelper = new DatabaseHelper(this);
        rvProducts = findViewById(R.id.rv_products);
        btnAddProduct = findViewById(R.id.btn_add_product);
        btnBackToAdminMenu = findViewById(R.id.btn_back_to_admin_menu);

        // Configura el botón para volver al menú de administración
        btnBackToAdminMenu.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdminMenuActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        // Configura el RecyclerView con un LinearLayoutManager
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        loadProducts();

        // Configura el botón para agregar un nuevo producto
        btnAddProduct.setOnClickListener(v -> showAddEditProductDialog(null));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recarga la lista de productos cada vez que la actividad se vuelve visible
        loadProducts();
    }

    // Carga la lista de productos desde la base de datos y actualiza el adaptador
    private void loadProducts() {
        products = dbHelper.getAllProducts(); // Debes tener este método implementado
        if (adapter == null) {
            adapter = new ProductAdminAdapter(products, new ProductAdminAdapter.OnProductActionListener() {
                @Override
                public void onEdit(Product product) {
                    // Muestra el diálogo de edición al hacer clic en "Editar"
                    showAddEditProductDialog(product);
                }

                @Override
                public void onDelete(Product product) {
                    // Muestra el diálogo de confirmación al hacer clic en "Eliminar"
                    showDeleteConfirmationDialog(product);
                }
            });
            rvProducts.setAdapter(adapter);
        } else {
            adapter.updateProducts(products);
        }
    }

    // Muestra un diálogo para agregar o editar un producto
    private void showAddEditProductDialog(Product product) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_edit_product, null);
        EditText etName = dialogView.findViewById(R.id.et_product_name);
        EditText etDescription = dialogView.findViewById(R.id.et_product_description);
        EditText etPrice = dialogView.findViewById(R.id.et_product_price);
        EditText etImageUrl = dialogView.findViewById(R.id.et_product_image_url);
        EditText etStock = dialogView.findViewById(R.id.et_product_stock);
        EditText etBrand = dialogView.findViewById(R.id.et_product_brand);
        Spinner spCategory = dialogView.findViewById(R.id.sp_product_category);

        // Carga las categorías en el spinner
        List<Category> categories = dbHelper.getAllCategories();
        ArrayAdapter<Category> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        // Si se está editando un producto, rellena los campos con sus datos
        if (product != null) {
            etName.setText(product.getName());
            etDescription.setText(product.getDescription());
            etPrice.setText(String.valueOf(product.getPrice()));
            etImageUrl.setText(product.getImageUrl());
            etStock.setText(String.valueOf(product.getStock()));
            etBrand.setText(product.getBrand());
            // Selecciona la categoría del producto en el spinner
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).getId() == product.getCategoryId()) {
                    spCategory.setSelection(i);
                    break;
                }
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(product == null ? "Agregar producto" : "Editar producto");
        builder.setView(dialogView);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            // Obtiene los valores de los campos
            String name = etName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String imageUrl = etImageUrl.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();
            String brand = etBrand.getText().toString().trim();
            Category selectedCategory = (Category) spCategory.getSelectedItem();

            // Valida que todos los campos estén completos
            if (name.isEmpty() || description.isEmpty() || priceStr.isEmpty() || imageUrl.isEmpty() || stockStr.isEmpty() || brand.isEmpty() || selectedCategory == null) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Convierte los valores a los tipos adecuados
            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);

            boolean success;
            // Inserta o actualiza el producto según corresponda
            if (product == null) {
                long id = dbHelper.insertProduct(name, description, price, imageUrl, stock, selectedCategory.getId(), brand);
                success = id > 0;
            } else {
                success = dbHelper.updateProduct(product.getId(), name, description, price, imageUrl, stock, selectedCategory.getId(), brand);
            }

            // Muestra un mensaje según el resultado de la operación
            if (success) {
                Toast.makeText(this, product == null ? "Producto agregado" : "Producto actualizado", Toast.LENGTH_SHORT).show();
                loadProducts();
            } else {
                Toast.makeText(this, "Error al guardar el producto", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // Muestra un diálogo de confirmación para eliminar un producto
    private void showDeleteConfirmationDialog(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar producto")
                .setMessage("¿Estás seguro de que quieres eliminar el producto \"" + product.getName() + "\"?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    // Elimina el producto de la base de datos
                    boolean success = dbHelper.deleteProduct(product.getId());
                    if (success) {
                        Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show();
                        loadProducts();
                    } else {
                        Toast.makeText(this, "Error al eliminar el producto", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
