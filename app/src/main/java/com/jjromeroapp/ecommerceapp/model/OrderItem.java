package com.jjromeroapp.ecommerceapp.model;

// Modelo que representa un ítem (producto) dentro de un pedido
public class OrderItem {
    private String productName; // Nombre del producto incluido en el pedido
    private int quantity;      // Cantidad del producto en el pedido
    private double unitPrice;  // Precio unitario del producto en el pedido

    // Constructor: inicializa el ítem con el nombre del producto, cantidad y precio unitario
    public OrderItem(String productName, int quantity, double unitPrice) {
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    // Devuelve el nombre del producto
    public String getProductName() { return productName; }

    // Devuelve la cantidad del producto en el pedido
    public int getQuantity() { return quantity; }

    // Devuelve el precio unitario del producto en el pedido
    public double getUnitPrice() { return unitPrice; }
}
