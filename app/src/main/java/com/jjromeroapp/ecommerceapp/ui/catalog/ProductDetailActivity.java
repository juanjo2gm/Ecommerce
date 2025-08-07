package com.jjromeroapp.ecommerceapp.ui.catalog;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.jjromeroapp.ecommerceapp.BaseActivity;
import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.data.DatabaseHelper;
import com.jjromeroapp.ecommerceapp.model.Category;
import com.jjromeroapp.ecommerceapp.model.Product;
import com.jjromeroapp.ecommerceapp.ui.cart.CartActivity;

import java.util.List;

// Actividad para mostrar los detalles de un producto específico
public class ProductDetailActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);
        // Establece el menú inferior y selecciona la opción de catálogo como activa
        setupBottomNavigation(R.id.nav_catalog);

        // Obtiene el producto enviado desde la actividad anterior
        Product product = (Product) getIntent().getSerializableExtra("product");

        if (product != null) {
            // Inicializa los componentes de la interfaz
            TextView tvName = findViewById(R.id.tv_nombre);
            TextView tvDescripcion = findViewById(R.id.tv_descripcion);
            TextView tvPrecio = findViewById(R.id.tv_precio);
            TextView tvStock = findViewById(R.id.tv_stock);
            TextView tvMarca = findViewById(R.id.tv_marca);
            ImageView ivImage = findViewById(R.id.iv_image);

            // Muestra los detalles del producto
            tvName.setText(product.getName());
            tvDescripcion.setText(product.getDescription());
            tvPrecio.setText("€" + String.format("%.2f", product.getPrice()));
            tvStock.setText("Stock: " + product.getStock());
            tvMarca.setText("Marca: " + product.getBrand());

            // Obtiene la lista de categorías y el nombre de la categoría del producto
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            List<Category> categoryList = dbHelper.getAllCategories();

            String categoryName = "";
            for (Category cat : categoryList) {
                if (cat.getId() == product.getCategoryId()) {
                    categoryName = cat.getName();
                    break;
                }
            }

            // Muestra el icono de la categoría del producto
            int iconResId = getIconResIdForCategory(categoryName);
            ivImage.setImageResource(iconResId);

            // Configura el botón para añadir el producto al carrito
            Button btnAddToCart = findViewById(R.id.btn_add_to_cart);
            btnAddToCart.setOnClickListener(v -> {
                SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
                int userId = prefs.getInt("user_id", -1);
                if (userId != -1) {
                    // Obtiene o crea el carrito del usuario y añade el producto
                    int cartId = dbHelper.getOrCreateCartId(userId);
                    boolean success = dbHelper.addProductToCart(cartId, product.getId(), 1);
                    if (success) {
                        Toast.makeText(this, "Producto añadido al carrito", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "No se pudo añadir (stock insuficiente)", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "No se pudo añadir al carrito", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Configura el botón para ir al carrito
        Button btnIrAlCarrito = findViewById(R.id.btn_ir_al_carrito);
        btnIrAlCarrito.setOnClickListener(v -> {
            Intent intent = new Intent(this, CartActivity.class);
            startActivity(intent);
        });
    }

    // Método para obtener el ID del recurso drawable del icono según la categoría
    private int getIconResIdForCategory(String categoryName) {
        if (categoryName == null) return R.drawable.ic_catalog; // Icono por defecto
        switch (categoryName.trim().toLowerCase()) {
            case "cpu": return R.drawable.ic_cpu;
            case "gpu": return R.drawable.ic_gpu;
            case "ram": return R.drawable.ic_ram;
            case "placa base":
            case "motherboard": return R.drawable.ic_motherboard;
            case "fuente alimentacion":
            case "fuente de alimentación":
            case "psu": return R.drawable.ic_psu;
            default: return R.drawable.ic_catalog;
        }
    }
}
