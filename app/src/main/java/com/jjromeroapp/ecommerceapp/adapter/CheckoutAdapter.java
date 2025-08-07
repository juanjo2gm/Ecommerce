package com.jjromeroapp.ecommerceapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.model.CartItem;

import java.util.List;

// Adaptador para RecyclerView que muestra los productos del carrito durante el proceso de checkout
public class CheckoutAdapter extends RecyclerView.Adapter<CheckoutAdapter.ViewHolder> {

    private Context context; // Contexto de la aplicación
    private List<CartItem> items; // Lista de ítems del carrito a mostrar

    // Constructor: inicializa el adaptador con el contexto y la lista de ítems del carrito
    public CheckoutAdapter(Context context, List<CartItem> items) {
        this.context = context;
        this.items = items;
    }

    // Crea una nueva instancia del ViewHolder inflando el layout del ítem del checkout
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_checkout_product, parent, false);
        return new ViewHolder(view);
    }

    // Asocia los datos del ítem del carrito con los elementos visuales del ítem
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = items.get(position);
        // Muestra el nombre del producto
        holder.tvName.setText(item.getProduct().getName());
        // Muestra la cantidad seleccionada del producto
        holder.tvQuantity.setText("Cantidad: " + item.getQuantity());
        // Muestra el precio unitario del producto
        holder.tvPrice.setText("Precio: €" + String.format("%.2f", item.getProduct().getPrice()));
    }

    // Devuelve el número total de ítems del carrito en la lista
    @Override
    public int getItemCount() {
        return items.size();
    }

    // ViewHolder que mantiene las referencias a los elementos visuales del ítem del checkout
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvQuantity, tvPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Asocia cada elemento visual del layout con su variable correspondiente
            tvName = itemView.findViewById(R.id.tv_checkout_product_name);
            tvQuantity = itemView.findViewById(R.id.tv_checkout_product_quantity);
            tvPrice = itemView.findViewById(R.id.tv_checkout_product_price);
        }
    }
}
