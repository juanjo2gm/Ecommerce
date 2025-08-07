package com.jjromeroapp.ecommerceapp.ui.catalog;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.BaseActivity;
import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.adapter.ProductAdapter;
import com.jjromeroapp.ecommerceapp.data.DatabaseHelper;
import com.jjromeroapp.ecommerceapp.model.Category;
import com.jjromeroapp.ecommerceapp.model.Product;

import java.util.List;

// Actividad para mostrar la lista de productos de una categoría específica
public class ProductListActivity extends BaseActivity implements ProductAdapter.OnAddToCartListener {

    private RecyclerView rvProductos;
    private DatabaseHelper dbHelper;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);
        // Establece el menú inferior y selecciona la opción de catálogo como activa
        setupBottomNavigation(R.id.nav_catalog);

        rvProductos = findViewById(R.id.rv_productos);
        rvProductos.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DatabaseHelper(this);

        // Obtiene la información de la categoría desde el Intent
        int categoryId = getIntent().getIntExtra("category_id", -1);
        String categoria = getIntent().getStringExtra("category_name");
        if (categoryId == -1 || categoria == null) {
            Toast.makeText(this, "Categoría no recibida", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 1. Obtiene la lista de productos de la categoría seleccionada
        List<Product> productos = dbHelper.getProductsByCategoryId(categoryId);

        // 2. Obtiene la lista de todas las categorías (para asignar iconos)
        List<Category> categoryList = dbHelper.getAllCategories();

        // 3. Configura el adaptador con la lista de productos y categorías
        adapter = new ProductAdapter(this, productos, categoryList);
        rvProductos.setAdapter(adapter);

        // Establece el nombre de la categoría en el TextView del layout
        TextView tvCategoryTitle = findViewById(R.id.tv_category_title);
        if (tvCategoryTitle != null) {
            tvCategoryTitle.setText("Productos de " + categoria);
        }

        // Cambia el título de la barra de la app
        setTitle("Productos de " + categoria);

        // --- Filtro de búsqueda ---
        EditText etBusqueda = findViewById(R.id.et_busqueda);
        etBusqueda.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Filtra la lista de productos según el texto introducido
                adapter.filter(s.toString());
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    // Implementación del listener para añadir un producto al carrito
    @Override
    public void onAddToCart(Product product) {
        Toast.makeText(this, product.getName() + " añadido al carrito", Toast.LENGTH_SHORT).show();

        // Obtiene el ID del usuario y del carrito
        int userId = getSharedPreferences("user_session", MODE_PRIVATE).getInt("user_id", -1);
        int cartId = dbHelper.getOrCreateCartId(userId);
        // Añade el producto al carrito
        boolean success = dbHelper.addProductToCart(cartId, product.getId(), 1);

        if (success) {
            Toast.makeText(this, "Producto añadido al carrito", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "No se pudo añadir (stock insuficiente)", Toast.LENGTH_SHORT).show();
        }
    }


}
