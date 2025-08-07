package com.jjromeroapp.ecommerceapp.ui.cart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.BaseActivity;
import com.jjromeroapp.ecommerceapp.adapter.CartAdapter;
import com.jjromeroapp.ecommerceapp.data.DatabaseHelper;
import com.jjromeroapp.ecommerceapp.model.Product;
import com.jjromeroapp.ecommerceapp.R;

import java.util.List;

// Actividad que muestra el carrito de compras del usuario
public class CartActivity extends BaseActivity {

    private RecyclerView rvCart;
    private CartAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<Product> cartProducts;
    private int userId, cartId;
    private TextView tvCartTotal;
    private Button btnCheckout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // Si tienes menú inferior, selecciona la opción de carrito
        setupBottomNavigation(R.id.nav_cart);

        // Inicializa los componentes de la interfaz
        rvCart = findViewById(R.id.rv_cart);
        tvCartTotal = findViewById(R.id.tv_cart_total);
        btnCheckout = findViewById(R.id.btn_checkout);

        dbHelper = new DatabaseHelper(this);

        // Recupera el ID del usuario y del carrito desde las preferencias compartidas
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);
        cartId = dbHelper.getOrCreateCartId(userId);

        // Carga los productos del carrito
        cartProducts = dbHelper.getCartProducts(cartId);

        // Configura el adaptador del carrito con listeners para eliminar, sumar o restar productos
        adapter = new CartAdapter(this, cartProducts, new CartAdapter.OnCartActionListener() {
            @Override
            public void onRemoveClick(Product product) {
                // Elimina el producto del carrito (cantidad = 0)
                dbHelper.updateCartItemQuantity(cartId, product.getId(), 0);
                int pos = cartProducts.indexOf(product);
                if (pos != -1) {
                    cartProducts.remove(pos);
                    adapter.notifyItemRemoved(pos);
                }
                updateCartTotal();
            }

            @Override
            public void onQuantityChange(Product product, int nuevaCantidad) {
                // Verifica el stock disponible antes de actualizar la cantidad
                int stockActual = dbHelper.getStockForProduct(product.getId());
                if (nuevaCantidad > stockActual) {
                    Toast.makeText(CartActivity.this, "Stock insuficiente", Toast.LENGTH_SHORT).show();
                } else {
                    // Actualiza la cantidad del producto en el carrito
                    dbHelper.updateCartItemQuantity(cartId, product.getId(), nuevaCantidad);
                    int pos = cartProducts.indexOf(product);
                    if (pos != -1) {
                        cartProducts.get(pos).setQuantity(nuevaCantidad);
                        adapter.notifyItemChanged(pos);
                    }
                    updateCartTotal();
                }
            }
        });

        // Configura el RecyclerView con un LinearLayoutManager y el adaptador
        rvCart.setLayoutManager(new LinearLayoutManager(this));
        rvCart.setAdapter(adapter);

        // Actualiza el total del carrito
        updateCartTotal();

        // Configura el botón de checkout (ir a pagar)
        btnCheckout.setOnClickListener(v -> {
            if (cartProducts == null || cartProducts.isEmpty()) {
                Toast.makeText(CartActivity.this, "El carrito está vacío.", Toast.LENGTH_SHORT).show();
                return;
            }
            // Inicia la actividad de checkout
            Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
            startActivity(intent);
        });
    }

    // Calcula y muestra el total del carrito
    private void updateCartTotal() {
        double total = 0.0;
        for (Product p : cartProducts) {
            total += p.getPrice() * p.getQuantity();
        }
        tvCartTotal.setText("Total: €" + String.format("%.2f", total));
    }
}
