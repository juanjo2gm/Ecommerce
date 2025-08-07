package com.jjromeroapp.ecommerceapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.ui.catalog.ProductDetailActivity;
import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.model.Category;
import com.jjromeroapp.ecommerceapp.model.Product;

import java.util.ArrayList;
import java.util.List;

// Adaptador para RecyclerView que muestra la lista de productos del catálogo
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context; // Contexto de la aplicación
    private List<Product> originalList; // Lista completa de productos
    private List<Product> filteredList; // Lista de productos filtrados según búsqueda
    private List<Category> categoryList; // Lista de categorías (para asignar iconos)
    private OnAddToCartListener cartListener; // Listener para añadir productos al carrito

    // Constructor: inicializa el adaptador con el contexto, la lista de productos y la lista de categorías
    public ProductAdapter(Context context, List<Product> productList, List<Category> categoryList) {
        this.context = context;
        this.originalList = new ArrayList<>(productList);
        this.filteredList = new ArrayList<>(productList);
        this.categoryList = categoryList;
        // Si el contexto implementa el listener, lo asigna
        if (context instanceof OnAddToCartListener) {
            this.cartListener = (OnAddToCartListener) context;
        }
    }

    // Interfaz para notificar cuando se añade un producto al carrito
    public interface OnAddToCartListener {
        void onAddToCart(Product product);
    }

    // Crea una nueva instancia del ViewHolder inflando el layout del ítem de producto
    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    // Asocia los datos del producto con los elementos visuales del ítem y configura los listeners
    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = filteredList.get(position);

        // Muestra el nombre, precio y stock del producto
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText("€" + String.format("%.2f", product.getPrice()));
        holder.tvStock.setText("Stock: " + product.getStock());

        // Busca el nombre de la categoría del producto
        String categoryName = "";
        for (Category cat : categoryList) {
            if (cat.getId() == product.getCategoryId()) {
                categoryName = cat.getName().toLowerCase();
                break;
            }
        }

        // Asigna el icono correspondiente según la categoría del producto
        switch (categoryName) {
            case "cpu":
                holder.ivImage.setImageResource(R.drawable.ic_cpu);
                break;
            case "gpu":
                holder.ivImage.setImageResource(R.drawable.ic_gpu);
                break;
            case "ram":
                holder.ivImage.setImageResource(R.drawable.ic_ram);
                break;
            case "placa base":
            case "motherboard":
                holder.ivImage.setImageResource(R.drawable.ic_motherboard);
                break;
            case "fuente alimentacion":
            case "fuente de alimentación":
            case "psu":
                holder.ivImage.setImageResource(R.drawable.ic_psu);
                break;
            default:
                holder.ivImage.setImageResource(R.drawable.ic_launcher_foreground);
                break;
        }

        // Si no hay stock, deshabilita el botón de añadir al carrito
        if (product.getStock() == 0) {
            holder.btnAddToCart.setEnabled(false);
            holder.btnAddToCart.setText("Agotado");
            holder.btnAddToCart.setBackgroundColor(Color.LTGRAY);
        } else {
            holder.btnAddToCart.setEnabled(true);
            holder.btnAddToCart.setText("Añadir");
            holder.btnAddToCart.setBackgroundColor(Color.parseColor("#FF9800"));
        }

        // Listener para añadir el producto al carrito
        holder.btnAddToCart.setOnClickListener(v -> {
            if (cartListener != null && product.getStock() > 0) {
                cartListener.onAddToCart(product);
            }
        });

        // Listener para abrir la pantalla de detalles del producto al hacer clic en el ítem
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductDetailActivity.class);
            intent.putExtra("product", product);
            context.startActivity(intent);
        });
    }

    // Devuelve el número total de productos filtrados en la lista
    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    // Método para filtrar productos según el texto de búsqueda
    public void filter(String text) {
        filteredList.clear();
        if (text == null || text.trim().isEmpty()) {
            // Si no hay texto de búsqueda, muestra todos los productos
            filteredList.addAll(originalList);
        } else {
            // Filtra los productos por nombre o marca
            String query = text.toLowerCase();
            for (Product p : originalList) {
                if (p.getName().toLowerCase().contains(query) ||
                        p.getBrand().toLowerCase().contains(query)) {
                    filteredList.add(p);
                }
            }
        }
        notifyDataSetChanged(); // Notifica al adaptador que los datos han cambiado
    }

    // Actualiza la lista de productos y aplica el filtro por defecto (muestra todo)
    public void updateProducts(List<Product> newProductList) {
        originalList.clear();
        originalList.addAll(newProductList);
        filter(""); // Muestra todos los productos por defecto
    }

    // ViewHolder que mantiene las referencias a los elementos visuales del ítem de producto
    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvStock;
        ImageView ivImage;
        Button btnAddToCart;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            // Asocia cada elemento visual del layout con su variable correspondiente
            tvName = itemView.findViewById(R.id.tv_product_name);
            tvPrice = itemView.findViewById(R.id.tv_product_price);
            tvStock = itemView.findViewById(R.id.tv_product_stock);
            ivImage = itemView.findViewById(R.id.iv_product_image);
            btnAddToCart = itemView.findViewById(R.id.btn_add_to_cart);
        }
    }
}
