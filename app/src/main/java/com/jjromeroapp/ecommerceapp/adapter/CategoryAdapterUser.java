package com.jjromeroapp.ecommerceapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.model.Category;

import java.util.List;

// Adaptador para RecyclerView que muestra la lista de categorías para usuarios normales
public class CategoryAdapterUser extends RecyclerView.Adapter<CategoryAdapterUser.CategoryViewHolder> {

    private List<Category> categories; // Lista de categorías a mostrar
    private Context context; // Contexto de la aplicación
    private OnCategoryClickListener listener; // Listener para gestionar clics sobre categorías

    // Interfaz para notificar el clic sobre una categoría
    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    // Constructor: inicializa el adaptador con el contexto, la lista de categorías y el listener
    public CategoryAdapterUser(Context context, List<Category> categories, OnCategoryClickListener listener) {
        this.context = context;
        this.categories = categories;
        this.listener = listener;
    }

    // Crea una nueva instancia del ViewHolder inflando el layout del ítem de categoría
    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    // Asocia los datos de la categoría con los elementos visuales del ítem y configura el listener del clic
    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        // Muestra el nombre de la categoría
        holder.tvName.setText(category.getName());
        // Muestra el icono de la categoría
        holder.ivIcon.setImageResource(category.getIconResId());

        // Configura el listener para el clic sobre la categoría
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCategoryClick(category);
        });
    }

    // Devuelve el número total de categorías en la lista
    @Override
    public int getItemCount() {
        return categories != null ? categories.size() : 0;
    }

    // Actualiza la lista de categorías y notifica al adaptador que los datos han cambiado
    public void updateCategories(List<Category> newCategories) {
        this.categories = newCategories;
        notifyDataSetChanged();
    }

    // ViewHolder que mantiene las referencias a los elementos visuales del ítem de categoría
    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        ImageView ivIcon;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            // Asocia cada elemento visual del layout con su variable correspondiente
            tvName = itemView.findViewById(R.id.tv_category_name);
            ivIcon = itemView.findViewById(R.id.iv_category_icon);
        }
    }
}
