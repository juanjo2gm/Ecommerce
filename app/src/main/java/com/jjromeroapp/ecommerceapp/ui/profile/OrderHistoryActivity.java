package com.jjromeroapp.ecommerceapp.ui.profile;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.BaseActivity;
import com.jjromeroapp.ecommerceapp.adapter.OrderHistoryAdapter;
import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.data.DatabaseHelper;
import com.jjromeroapp.ecommerceapp.model.Order;

import java.util.List;

// Actividad para mostrar el historial de pedidos del usuario
public class OrderHistoryActivity extends BaseActivity {

    RecyclerView rvOrders;
    DatabaseHelper dbHelper;
    List<Order> orderList;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);
        // Establece el menú inferior y selecciona la opción de perfil como activa
        setupBottomNavigation(R.id.nav_profile);

        // Inicializa el RecyclerView para mostrar la lista de pedidos
        rvOrders = findViewById(R.id.rv_orders);
        dbHelper = new DatabaseHelper(this);

        // Obtiene el ID del usuario desde las preferencias compartidas
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);

        // Obtiene la lista de pedidos del usuario
        orderList = dbHelper.getOrdersByUser(userId);

        // Configura el adaptador y el RecyclerView para mostrar los pedidos
        OrderHistoryAdapter adapter = new OrderHistoryAdapter(this, orderList);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);
    }
}
