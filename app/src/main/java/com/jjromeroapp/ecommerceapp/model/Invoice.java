package com.jjromeroapp.ecommerceapp.model;

// Modelo que representa una factura de la tienda
public class Invoice {
    private int id;         // ID único de la factura
    private String date;    // Fecha de la factura (puede ser un timestamp o una cadena formateada)
    private double amount;  // Importe total de la factura

    // Constructor: inicializa la factura con ID, fecha e importe
    public Invoice(int id, String date, double amount) {
        this.id = id;
        this.date = date;
        this.amount = amount;
    }

    // Devuelve el ID de la factura
    public int getId() { return id; }

    // Devuelve la fecha de la factura
    public String getDate() { return date; }

    // Devuelve el importe total de la factura
    public double getAmount() { return amount; }
}
