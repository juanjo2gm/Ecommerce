package com.jjromeroapp.ecommerceapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.model.Product;

import java.util.List;

// Adaptador para RecyclerView que muestra la lista de productos en el panel de administración
public class ProductAdminAdapter extends RecyclerView.Adapter<ProductAdminAdapter.ProductViewHolder> {

    // Interfaz para notificar acciones sobre un producto (editar o eliminar)
    public interface OnProductActionListener {
        void onEdit(Product product);
        void onDelete(Product product);
    }

    private List<Product> productList; // Lista de productos a mostrar
    private OnProductActionListener listener; // Listener para gestionar eventos

    // Constructor: inicializa el adaptador con la lista de productos y el listener
    public ProductAdminAdapter(List<Product> productList, OnProductActionListener listener) {
        this.productList = productList;
        this.listener = listener;
    }

    // Actualiza la lista de productos y notifica al adaptador que los datos han cambiado
    public void updateProducts(List<Product> newProducts) {
        this.productList = newProducts;
        notifyDataSetChanged();
    }

    // Crea una nueva instancia del ViewHolder inflando el layout del ítem de producto para administración
    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_admin, parent, false);
        return new ProductViewHolder(view);
    }

    // Asocia los datos del producto con los elementos visuales del ítem y configura los listeners de los botones
    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        // Muestra el nombre, precio y stock del producto
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText("€" + String.format("%.2f", product.getPrice()));
        holder.tvStock.setText("Stock: " + product.getStock());

        // Carga la imagen del producto usando Glide, mostrando un icono por defecto si no hay imagen
        Glide.with(holder.itemView.getContext())
                .load(product.getImageUrl())
                .placeholder(R.drawable.ic_launcher_foreground)
                .into(holder.ivImage);

        // Listener para el botón de editar producto
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(product));
        // Listener para el botón de eliminar producto
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(product));
    }

    // Devuelve el número total de productos en la lista
    @Override
    public int getItemCount() {
        return productList.size();
    }

    // ViewHolder que mantiene las referencias a los elementos visuales del ítem de producto para administración
    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvStock;
        ImageView ivImage;
        Button btnEdit, btnDelete;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            // Asocia cada elemento visual del layout con su variable correspondiente
            tvName = itemView.findViewById(R.id.tv_product_name);
            tvPrice = itemView.findViewById(R.id.tv_product_price);
            tvStock = itemView.findViewById(R.id.tv_product_stock);
            ivImage = itemView.findViewById(R.id.iv_product_image);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
