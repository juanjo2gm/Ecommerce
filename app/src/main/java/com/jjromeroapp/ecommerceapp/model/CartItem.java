package com.jjromeroapp.ecommerceapp.model;

// Modelo que representa un ítem del carrito de la compra
public class CartItem {
    private Product product; // Producto asociado al ítem
    private int quantity;    // Cantidad del producto en el carrito

    // Constructor: inicializa el ítem con un producto y su cantidad
    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    // Devuelve el producto del ítem
    public Product getProduct() {
        return product;
    }

    // Devuelve la cantidad del producto en el carrito
    public int getQuantity() {
        return quantity;
    }

    // Establece la cantidad del producto en el carrito
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
