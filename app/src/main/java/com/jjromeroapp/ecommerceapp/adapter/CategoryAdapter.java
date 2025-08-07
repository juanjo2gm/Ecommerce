package com.jjromeroapp.ecommerceapp.adapter;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.model.Category;

import java.util.List;

// Adaptador para RecyclerView que gestiona la lista de categorías y permite acciones según el tipo de usuario (admin o cliente)
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private List<Category> categories; // Lista de categorías a mostrar
    private Context context; // Contexto de la aplicación
    private boolean isAdmin; // Indica si el usuario actual es administrador
    private OnCategoryActionListener listener; // Listener para gestionar eventos sobre categorías

    // Interfaz para notificar acciones sobre una categoría (editar, eliminar o hacer clic)
    public interface OnCategoryActionListener {
        void onEdit(Category category);
        void onDelete(Category category);
        void onClick(Category category);
    }

    // Constructor: inicializa el adaptador con el contexto, la lista de categorías y el listener
    public CategoryAdapter(Context context, List<Category> categories, OnCategoryActionListener listener) {
        this.categories = categories;
        this.context = context;
        this.listener = listener;
        // Obtiene el tipo de usuario de las preferencias compartidas
        SharedPreferences prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE);
        String userType = prefs.getString("user_type", "cliente");
        // Determina si el usuario es administrador
        isAdmin = "admin".equals(userType);
    }

    // Crea una nueva instancia del ViewHolder inflando el layout del ítem de categoría
    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category_admin, parent, false);
        return new CategoryViewHolder(view);
    }

    // Asocia los datos de la categoría con los elementos visuales del ítem y configura los listeners de los botones según el tipo de usuario
    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        // Muestra el nombre de la categoría
        holder.tvCategoryName.setText(category.getName());

        // Muestra los botones de editar y eliminar solo si el usuario es administrador
        holder.btnEdit.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        holder.btnDelete.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

        // Configura los listeners para las acciones sobre la categoría
        holder.itemView.setOnClickListener(v -> listener.onClick(category));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(category));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(category));
    }

    // Devuelve el número total de categorías en la lista
    @Override
    public int getItemCount() {
        return categories.size();
    }

    // Actualiza la lista de categorías y notifica al adaptador que los datos han cambiado
    public void updateCategories(List<Category> newCategories) {
        this.categories = newCategories;
        notifyDataSetChanged();
    }

    // ViewHolder que mantiene las referencias a los elementos visuales del ítem de categoría
    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        Button btnEdit, btnDelete;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            // Asocia cada elemento visual del layout con su variable correspondiente
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);
            btnEdit = itemView.findViewById(R.id.btn_edit_category);
            btnDelete = itemView.findViewById(R.id.btn_delete_category);
        }
    }
}
