package com.jjromeroapp.ecommerceapp.ui.cart;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.jjromeroapp.ecommerceapp.BaseActivity;
import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.ui.catalog.CategoriesActivity;

// Actividad para mostrar la confirmación del pedido tras finalizar el checkout
public class OrderConfirmationActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirmation);

        // Configura el menú inferior seleccionando la opción de catálogo
        setupBottomNavigation(R.id.nav_catalog);

        // Obtiene los datos del pedido desde el Intent
        Intent intent = getIntent();
        long orderId = intent.getLongExtra("order_id", -1);
        double total = intent.getDoubleExtra("order_total", 0.0);

        // Inicializa los componentes de la interfaz
        TextView tvThanks = findViewById(R.id.tv_thanks);
        TextView tvOrderId = findViewById(R.id.tv_order_id);
        TextView tvOrderTotal = findViewById(R.id.tv_order_total);
        TextView tvOrderMessage = findViewById(R.id.tv_order_message);

        // Muestra el agradecimiento y los detalles del pedido
        tvThanks.setText("¡Gracias por confiar en nosotros!");
        tvOrderId.setText("Pedido N°: " + orderId);
        tvOrderTotal.setText("Total: €" + String.format("%.2f", total));
        if (tvOrderMessage != null) {
            tvOrderMessage.setText("Tu pedido ha sido recibido y está siendo procesado.\nTe avisaremos cuando salga de nuestro almacén.");
        }


        // Configura el botón para volver al inicio o seguir comprando
        Button btnBackToHome = findViewById(R.id.btn_back_to_home);
        if (btnBackToHome != null) {
            btnBackToHome.setOnClickListener(v -> {
                Intent intentHome = new Intent(this, CategoriesActivity.class); // Cambia por tu pantalla principal si lo prefieres
                intentHome.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intentHome);
                finish();
            });
        }
    }
}
