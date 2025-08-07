package com.jjromeroapp.ecommerceapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.AppCompatImageButton;

import com.jjromeroapp.ecommerceapp.model.Product;
import com.jjromeroapp.ecommerceapp.R;

import java.util.List;

// Adaptador para RecyclerView que gestiona la lista de productos del carrito
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    // Interfaz para notificar acciones del usuario (eliminar producto o cambiar cantidad)
    public interface OnCartActionListener {
        void onRemoveClick(Product product);
        void onQuantityChange(Product product, int nuevaCantidad);
    }

    private Context context; // Contexto de la aplicación
    private List<Product> cartProducts; // Lista de productos en el carrito
    private OnCartActionListener listener; // Listener para gestionar eventos

    // Constructor: inicializa el adaptador con el contexto, la lista de productos y el listener
    public CartAdapter(Context context, List<Product> cartProducts, OnCartActionListener listener) {
        this.context = context;
        this.cartProducts = cartProducts;
        this.listener = listener;
    }

    // Crea una nueva instancia del ViewHolder inflando el layout del ítem del carrito
    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart_product, parent, false);
        return new CartViewHolder(view);
    }

    // Asocia los datos del producto con los elementos visuales del ítem y configura los listeners de los botones
    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Product product = cartProducts.get(position);
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText(String.format("€%.2f", product.getPrice()));
        holder.tvQuantity.setText(String.valueOf(product.getQuantity()));

        // Botón restar cantidad
        holder.btnDecrease.setOnClickListener(v -> {
            int nuevaCantidad = product.getQuantity() - 1;
            if (nuevaCantidad >= 1) {
                product.setQuantity(nuevaCantidad);
                holder.tvQuantity.setText(String.valueOf(nuevaCantidad));
                if (listener != null) listener.onQuantityChange(product, nuevaCantidad);
            }
        });

        // Botón sumar cantidad
        holder.btnIncrease.setOnClickListener(v -> {
            int nuevaCantidad = product.getQuantity() + 1;
            if (nuevaCantidad <= product.getStock()) { // No superar stock disponible
                product.setQuantity(nuevaCantidad);
                holder.tvQuantity.setText(String.valueOf(nuevaCantidad));
                if (listener != null) listener.onQuantityChange(product, nuevaCantidad);
            }
        });

        // Botón quitar del carrito
        holder.btnRemove.setOnClickListener(v -> {
            if (listener != null) listener.onRemoveClick(product);
        });
    }

    // Devuelve el número total de productos en el carrito
    @Override
    public int getItemCount() {
        return cartProducts.size();
    }

    // Actualiza la lista de productos y notifica al adaptador que los datos han cambiado
    public void updateData(List<Product> newCartProducts) {
        this.cartProducts = newCartProducts;
        notifyDataSetChanged();
    }

    // ViewHolder que mantiene las referencias a los elementos visuales del ítem del carrito
    static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvQuantity;
        AppCompatImageButton btnRemove, btnIncrease, btnDecrease;
        ImageView ivProduct;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            // Asocia cada elemento visual del layout con su variable correspondiente
            tvName = itemView.findViewById(R.id.tv_cart_product_name);
            tvPrice = itemView.findViewById(R.id.tv_cart_product_price);
            tvQuantity = itemView.findViewById(R.id.tv_cart_product_quantity);
            btnRemove = itemView.findViewById(R.id.btn_remove_from_cart);
            btnIncrease = itemView.findViewById(R.id.btn_increase);
            btnDecrease = itemView.findViewById(R.id.btn_decrease);
            ivProduct = itemView.findViewById(R.id.iv_cart_product_image);
        }
    }
}
