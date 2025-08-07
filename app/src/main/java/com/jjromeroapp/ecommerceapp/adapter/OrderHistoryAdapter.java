package com.jjromeroapp.ecommerceapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.model.Order;
import com.jjromeroapp.ecommerceapp.model.OrderItem;
import com.jjromeroapp.ecommerceapp.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Adaptador para RecyclerView que muestra el historial de pedidos del usuario
public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder> {

    private Context context; // Contexto de la aplicación
    private List<Order> orderList; // Lista de pedidos a mostrar

    // Constructor: inicializa el adaptador con el contexto y la lista de pedidos
    public OrderHistoryAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    // Crea una nueva instancia del ViewHolder inflando el layout del ítem de pedido
    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    // Asocia los datos del pedido con los elementos visuales del ítem y formatea la fecha si es necesario
    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);

        // Muestra el número correlativo y el ID del pedido
        holder.tvOrderId.setText("Pedido #" + (position + 1) + " (Pedido Tienda: #" + order.getId() + ")");

        // Muestra el total del pedido
        holder.tvOrderTotal.setText("Total: €" + String.format(Locale.getDefault(), "%.2f", order.getTotal()));

        // Formatea la fecha si es un timestamp, si no, muestra el valor original
        String dateString = order.getDate();
        String formattedDate = dateString;
        try {
            long timestamp = Long.parseLong(dateString);
            Date date = new Date(timestamp);
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            formattedDate = sdf.format(date);
        } catch (Exception e) {
            // Si no es un timestamp, se mantiene el valor original
        }
        holder.tvOrderDate.setText("Fecha: " + formattedDate);

        // Muestra el estado del pedido
        holder.tvOrderStatus.setText("Estado: " + order.getStatus());

        // Construye una cadena con los detalles de los productos del pedido
        StringBuilder detalles = new StringBuilder();
        for (OrderItem item : order.getItems()) {
            detalles.append(item.getProductName())
                    .append(" x").append(item.getQuantity())
                    .append(" (€").append(String.format(Locale.getDefault(), "%.2f", item.getUnitPrice())).append(")\n");
        }
        holder.tvOrderItems.setText(detalles.toString().trim());
    }

    // Devuelve el número total de pedidos en la lista
    @Override
    public int getItemCount() {
        return orderList.size();
    }

    // ViewHolder que mantiene las referencias a los elementos visuales del ítem de pedido
    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderTotal, tvOrderDate, tvOrderStatus, tvOrderItems;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            // Asocia cada elemento visual del layout con su variable correspondiente
            tvOrderId = itemView.findViewById(R.id.tv_order_id);
            tvOrderTotal = itemView.findViewById(R.id.tv_order_total);
            tvOrderDate = itemView.findViewById(R.id.tv_order_date);
            tvOrderStatus = itemView.findViewById(R.id.tv_order_status);
            tvOrderItems = itemView.findViewById(R.id.tv_order_items);
        }
    }
}
