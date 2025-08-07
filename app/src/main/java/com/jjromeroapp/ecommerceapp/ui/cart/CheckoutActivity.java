package com.jjromeroapp.ecommerceapp.ui.cart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.BaseActivity;
import com.jjromeroapp.ecommerceapp.adapter.CheckoutAdapter;
import com.jjromeroapp.ecommerceapp.data.DatabaseHelper;
import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.model.CartItem;

import java.util.List;
import java.util.Locale;

// Actividad para finalizar la compra (checkout)
public class CheckoutActivity extends BaseActivity {

    private RecyclerView rvCheckoutProducts;
    private TextView tvCheckoutTotal;
    private Button btnConfirmCheckout;

    private CheckoutAdapter checkoutAdapter;
    private List<CartItem> cartItems;
    private DatabaseHelper dbHelper;
    private int userId;
    private int cartId;
    private double totalPrice = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        // Configura el menú inferior seleccionando la opción de carrito
        setupBottomNavigation(R.id.nav_cart);

        // Inicializa los componentes de la interfaz
        rvCheckoutProducts = findViewById(R.id.rv_checkout_products);
        tvCheckoutTotal = findViewById(R.id.tv_checkout_total);
        btnConfirmCheckout = findViewById(R.id.btn_confirm_checkout);

        dbHelper = new DatabaseHelper(this);

        // Recupera el ID del usuario desde las preferencias compartidas
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);

        // Si el usuario no está identificado, muestra un mensaje y finaliza la actividad
        if (userId == -1) {
            Toast.makeText(this, "Usuario no identificado. Por favor inicia sesión.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Obtiene el ID del carrito del usuario
        cartId = dbHelper.getOrCreateCartId(userId);

        // Obtiene los productos del carrito
        cartItems = dbHelper.getCartItems(cartId);

        if (cartItems == null || cartItems.isEmpty()) {
            Toast.makeText(this, "El carrito está vacío.", Toast.LENGTH_SHORT).show();
        }

        // Configura el adaptador del RecyclerView con los productos del carrito
        checkoutAdapter = new CheckoutAdapter(this, cartItems);
        rvCheckoutProducts.setLayoutManager(new LinearLayoutManager(this));
        rvCheckoutProducts.setAdapter(checkoutAdapter);

        // Calcula y muestra el total del carrito
        totalPrice = calcularTotal(cartItems);
        tvCheckoutTotal.setText("Total: €" + String.format(Locale.getDefault(), "%.2f", totalPrice));

        // Configura el botón para confirmar el pedido
        btnConfirmCheckout.setOnClickListener(v -> {
            if (cartItems == null || cartItems.isEmpty()) {
                Toast.makeText(this, "El carrito está vacío.", Toast.LENGTH_SHORT).show();
                return;
            }

            // ⚠️ Temporal: se debe reemplazar por la dirección real del usuario
            int addressId = 1;
            String status = "Pendiente";

            try {
                // Inserta el pedido en la base de datos
                long orderId = dbHelper.insertOrder(userId, totalPrice, status, addressId, cartItems);

                if (orderId != -1) {
                    // Vacía el carrito tras la compra
                    dbHelper.clearCart(cartId);

                    // Inicia la actividad de confirmación de pedido
                    Intent intent = new Intent(this, OrderConfirmationActivity.class);
                    intent.putExtra("order_id", orderId);
                    intent.putExtra("order_total", totalPrice);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Error al crear el pedido", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Excepción al crear el pedido: " + e.getMessage(), Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        });
    }

    // Calcula el total del carrito sumando el precio de cada producto por su cantidad
    private double calcularTotal(List<CartItem> items) {
        double total = 0.0;
        if (items == null) return total;
        for (CartItem item : items) {
            total += item.getQuantity() * item.getProduct().getPrice();
        }
        return total;
    }
}
