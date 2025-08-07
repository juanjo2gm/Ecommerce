package com.jjromeroapp.ecommerceapp.model;

import java.util.List;

// Modelo que representa un pedido realizado en la tienda
public class Order {
    private int id;                 // ID único del pedido
    private double total;           // Importe total del pedido
    private String date;            // Fecha del pedido (puede ser un timestamp o una cadena formateada)
    private String status;          // Estado actual del pedido (ej: "pendiente", "completado", etc.)
    private List<OrderItem> items;  // Lista de ítems (productos) incluidos en el pedido

    // Constructor: inicializa el pedido con ID, total, fecha, estado y lista de ítems
    public Order(int id, double total, String date, String status, List<OrderItem> items) {
        this.id = id;
        this.total = total;
        this.date = date;
        this.status = status;
        this.items = items;
    }

    // Devuelve el ID del pedido
    public int getId() { return id; }

    // Devuelve el importe total del pedido
    public double getTotal() { return total; }

    // Devuelve la fecha del pedido
    public String getDate() { return date; }

    // Devuelve el estado del pedido
    public String getStatus() { return status; }

    // Devuelve la lista de ítems (productos) del pedido
    public List<OrderItem> getItems() { return items; }
}
