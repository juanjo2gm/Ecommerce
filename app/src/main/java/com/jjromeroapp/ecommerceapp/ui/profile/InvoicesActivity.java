package com.jjromeroapp.ecommerceapp.ui.profile;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.BaseActivity;
import com.jjromeroapp.ecommerceapp.model.Order;
import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.adapter.InvoiceAdapter;
import com.jjromeroapp.ecommerceapp.data.DatabaseHelper;
import com.jjromeroapp.ecommerceapp.model.Invoice;

import java.util.List;
import java.util.ArrayList;

// Actividad para mostrar el historial de facturas (pedidos) del usuario
public class InvoicesActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoices);
        // Establece el menú inferior y selecciona la opción de perfil como activa
        setupBottomNavigation(R.id.nav_profile);

        RecyclerView rvInvoices = findViewById(R.id.rv_invoices);

        // Obtiene el ID del usuario desde las preferencias compartidas
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        // Utiliza el DatabaseHelper para obtener los pedidos del usuario
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<Order> orderList = dbHelper.getOrdersByUser(userId);

        // Convierte los pedidos en facturas (Invoice) para el adaptador
        List<Invoice> invoiceList = new ArrayList<>();
        for (Order order : orderList) {
            invoiceList.add(new Invoice(order.getId(), order.getDate(), order.getTotal()));
        }

        // Configura el adaptador y el RecyclerView para mostrar las facturas
        InvoiceAdapter adapter = new InvoiceAdapter(invoiceList);
        rvInvoices.setLayoutManager(new LinearLayoutManager(this));
        rvInvoices.setAdapter(adapter);
    }
}
