package com.jjromeroapp.ecommerceapp.model;

import java.io.Serializable;

// Modelo que representa un producto de la tienda, implementa Serializable para poder pasarlo entre actividades
public class Product implements Serializable {
    private int id;             // ID único del producto
    private String name;        // Nombre del producto
    private String description; // Descripción del producto
    private double price;       // Precio del producto
    private String imageUrl;    // URL de la imagen del producto
    private int stock;          // Stock disponible del producto
    private int categoryId;     // ID de la categoría a la que pertenece el producto
    private String brand;       // Marca del producto
    private int quantity;       // Cantidad del producto en el carrito (campo adicional para el carrito)

    // Constructor completo: inicializa el producto con todos los campos, incluyendo la cantidad
    public Product(int id, String name, String description, double price, String imageUrl, int stock, int categoryId, String brand, int quantity) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
        this.stock = stock;
        this.categoryId = categoryId;
        this.brand = brand;
        this.quantity = quantity;
    }

    // Constructor alternativo: inicializa el producto sin la cantidad (por compatibilidad)
    public Product(int id, String name, String description, double price, String imageUrl, int stock, int categoryId, String brand) {
        this(id, name, description, price, imageUrl, stock, categoryId, brand, 0);
    }

    // Getters y setters

    // Devuelve el ID del producto
    public int getId() {
        return id;
    }

    // Devuelve el nombre del producto
    public String getName() {
        return name;
    }

    // Devuelve la descripción del producto
    public String getDescription() {
        return description;
    }

    // Devuelve el precio del producto
    public double getPrice() {
        return price;
    }

    // Devuelve la URL de la imagen del producto
    public String getImageUrl() {
        return imageUrl;
    }

    // Devuelve el stock disponible del producto
    public int getStock() {
        return stock;
    }

    // Devuelve el ID de la categoría del producto
    public int getCategoryId() {
        return categoryId;
    }

    // Devuelve la marca del producto
    public String getBrand() {
        return brand;
    }

    // Devuelve la cantidad del producto en el carrito
    public int getQuantity() {
        return quantity;
    }

    // Establece la cantidad del producto en el carrito
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }


    // Método toString: devuelve el nombre del producto
    @Override
    public String toString() {
        return name;
    }
}
