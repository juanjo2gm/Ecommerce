package com.jjromeroapp.ecommerceapp.util;

import java.security.MessageDigest;

// Clase de utilidad para el hashing de contraseñas
public class PasswordUtils {

    /**
     * Genera un hash SHA-256 a partir de una contraseña dada.
     * @param password La contraseña a hashear.
     * @return El hash SHA-256 de la contraseña como una cadena hexadecimal, o null si ocurre un error.
     */
    public static String hashPassword(String password) {
        try {
            // Obtiene una instancia del algoritmo de hash SHA-256
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            // Calcula el hash de la contraseña convertida a bytes
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            // Convierte cada byte del hash a su representación hexadecimal de dos dígitos
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            // Devuelve el hash como una cadena hexadecimal
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null; // Devuelve null en caso de error
        }
    }
}
