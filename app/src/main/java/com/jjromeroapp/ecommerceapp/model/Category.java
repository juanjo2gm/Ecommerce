package com.jjromeroapp.ecommerceapp.model;

// Modelo que representa una categoría de productos en la tienda
public class Category {
    private int id;         // ID único de la categoría
    private String name;    // Nombre de la categoría
    private int iconResId;  // ID del recurso drawable del icono asociado

    // Constructor: inicializa la categoría con ID, nombre e icono
    public Category(int id, String name, int iconResId) {
        this.id = id;
        this.name = name;
        this.iconResId = iconResId;
    }

    // Constructor alternativo: inicializa la categoría con ID y nombre, usando un icono por defecto
    public Category(int id, String name) {
        this.id = id;
        this.name = name;
        this.iconResId = 0; // O un valor por defecto, por ejemplo R.drawable.ic_default
    }

    // Devuelve el ID de la categoría
    public int getId() { return id; }

    // Devuelve el nombre de la categoría
    public String getName() { return name; }

    // Devuelve el ID del recurso drawable del icono asociado a la categoría
    public int getIconResId() { return iconResId; }

    // Método toString: devuelve el nombre de la categoría
    @Override
    public String toString() {
        return name;
    }
}
