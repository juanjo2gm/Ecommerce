package com.jjromeroapp.ecommerceapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.jjromeroapp.ecommerceapp.model.Invoice;
import com.jjromeroapp.ecommerceapp.model.Order;
import com.jjromeroapp.ecommerceapp.model.OrderItem;
import com.jjromeroapp.ecommerceapp.model.Product;
import com.jjromeroapp.ecommerceapp.model.CartItem;
import com.jjromeroapp.ecommerceapp.model.Category;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "ecommerce.db";
    private static final int DB_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("PRAGMA foreign_keys=ON;");

        db.execSQL("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "email TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL," +
                "registration_date TEXT NOT NULL," +
                "user_type TEXT NOT NULL);");

        db.execSQL("CREATE TABLE IF NOT EXISTS addresses (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "street TEXT NOT NULL," +
                "city TEXT NOT NULL," +
                "postal_code TEXT NOT NULL," +
                "province TEXT NOT NULL," +
                "country TEXT NOT NULL," +
                "is_default INTEGER DEFAULT 0," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE);");

        db.execSQL("CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT UNIQUE NOT NULL);");

        db.execSQL("CREATE TABLE IF NOT EXISTS products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "description TEXT," +
                "price REAL NOT NULL," +
                "image_url TEXT," +
                "stock INTEGER NOT NULL," +
                "category_id INTEGER NOT NULL," +
                "brand TEXT," +
                "FOREIGN KEY (category_id) REFERENCES categories(id));");

        db.execSQL("CREATE TABLE IF NOT EXISTS carts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "created_at TEXT NOT NULL," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE);");

        db.execSQL("CREATE TABLE IF NOT EXISTS cart_items (" +
                "cart_id INTEGER NOT NULL," +
                "product_id INTEGER NOT NULL," +
                "quantity INTEGER NOT NULL," +
                "PRIMARY KEY (cart_id, product_id)," +
                "FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE," +
                "FOREIGN KEY (product_id) REFERENCES products(id));");

        db.execSQL("CREATE TABLE IF NOT EXISTS orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "total REAL NOT NULL," +
                "date TEXT NOT NULL," +
                "status TEXT NOT NULL," +
                "address_id INTEGER NOT NULL," +
                "FOREIGN KEY (user_id) REFERENCES users(id)," +
                "FOREIGN KEY (address_id) REFERENCES addresses(id));");

        db.execSQL("CREATE TABLE IF NOT EXISTS order_items (" +
                "order_id INTEGER NOT NULL," +
                "product_id INTEGER NOT NULL," +
                "quantity INTEGER NOT NULL," +
                "unit_price REAL NOT NULL," +
                "PRIMARY KEY (order_id, product_id)," +
                "FOREIGN KEY (order_id) REFERENCES orders(id)," +
                "FOREIGN KEY (product_id) REFERENCES products(id));");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS order_items;");
        db.execSQL("DROP TABLE IF EXISTS orders;");
        db.execSQL("DROP TABLE IF EXISTS cart_items;");
        db.execSQL("DROP TABLE IF EXISTS carts;");
        db.execSQL("DROP TABLE IF EXISTS products;");
        db.execSQL("DROP TABLE IF EXISTS categories;");
        db.execSQL("DROP TABLE IF EXISTS addresses;");
        db.execSQL("DROP TABLE IF EXISTS users;");
        onCreate(db);
    }

    // Obtener productos por nombre de categoría
    public List<Product> getProductsByCategoryName(String categoryName) {
        List<Product> productos = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Consulta SQL para obtener los productos de una categoría específica
        String query = "SELECT p.id, p.name, p.description, p.price, p.image_url, p.stock, p.category_id, p.brand " +
                "FROM products p " +
                "JOIN categories c ON p.category_id = c.id " +
                "WHERE c.name = ?";

        Cursor cursor = db.rawQuery(query, new String[]{categoryName});

        // Recorre el cursor y crea objetos Product con los datos obtenidos
        if (cursor.moveToFirst()) {
            do {
                Product p = new Product(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getString(4),
                        cursor.getInt(5),
                        cursor.getInt(6),
                        cursor.getString(7)
                );
                productos.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return productos;
    }

    // Obtener el stock disponible de un producto por su ID
    public int getStockForProduct(int productId) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Consulta SQL para obtener el stock de un producto específico
        Cursor cursor = db.rawQuery("SELECT stock FROM products WHERE id = ?", new String[]{String.valueOf(productId)});
        int stock = 0;
        if (cursor.moveToFirst()) stock = cursor.getInt(0);
        cursor.close();
        return stock;
    }

    // Limpiar el carrito eliminando todos los ítems de un carrito específico
    public void clearCart(int cartId) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Elimina todos los registros de cart_items asociados al carrito indicado
        db.delete("cart_items", "cart_id = ?", new String[]{String.valueOf(cartId)});
    }

    // Obtener el email de un usuario por su ID
    public String getEmailByUserId(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Consulta SQL para obtener el email del usuario
        Cursor cursor = db.rawQuery("SELECT email FROM users WHERE id = ?", new String[]{String.valueOf(userId)});
        String email = "";
        if (cursor.moveToFirst()) email = cursor.getString(0);
        cursor.close();
        return email;
    }

    // Obtener el tipo de usuario (rol) por su ID
    public String getUserTypeById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Consulta SQL para obtener el tipo de usuario
        Cursor cursor = db.rawQuery("SELECT user_type FROM users WHERE id = ?", new String[]{String.valueOf(userId)});
        String type = "customer";
        if (cursor.moveToFirst()) type = cursor.getString(0);
        cursor.close();
        return type;
    }

    // Obtener o crear el ID del carrito de un usuario
    public int getOrCreateCartId(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Consulta SQL para obtener el ID del carrito del usuario
        Cursor cursor = db.rawQuery("SELECT id FROM carts WHERE user_id = ?", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(0);
            cursor.close();
            return id; // Devuelve el ID del carrito existente
        } else {
            cursor.close();
            // Si no existe, crea un nuevo carrito para el usuario
            ContentValues values = new ContentValues();
            values.put("user_id", userId);
            values.put("created_at", String.valueOf(System.currentTimeMillis()));
            return (int) db.insert("carts", null, values);
        }
    }

    // Validar el login del usuario
    public int validateLogin(String email, String hash) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Consulta SQL para validar el login con email y hash de la contraseña
        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE email = ? AND password = ?",
                new String[]{email, hash}
        );
        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0); // Devuelve el ID del usuario si las credenciales son correctas
        }
        cursor.close();
        return userId;
    }

    // =========================
    // MÉTODOS PARA EL CARRITO
    // =========================

    // Obtener productos del carrito (incluye cantidad)
    public List<Product> getCartProducts(int cartId) {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT p.id, p.name, p.description, p.price, p.image_url, p.stock, p.category_id, p.brand, ci.quantity " +
                "FROM cart_items ci " +
                "JOIN products p ON ci.product_id = p.id " +
                "WHERE ci.cart_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(cartId)});
        if (cursor.moveToFirst()) {
            do {
                Product p = new Product(
                        cursor.getInt(0), // id
                        cursor.getString(1), // name
                        cursor.getString(2), // description
                        cursor.getDouble(3), // price
                        cursor.getString(4), // image_url
                        cursor.getInt(5), // stock
                        cursor.getInt(6), // category_id
                        cursor.getString(7), // brand
                        cursor.getInt(8) // quantity
                );
                products.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return products;
    }

    // Actualizar cantidad de un producto en el carrito
    public void updateCartItemQuantity(int cartId, int productId, int cantidad) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (cantidad <= 0) {
            db.delete("cart_items", "cart_id=? AND product_id=?", new String[]{String.valueOf(cartId), String.valueOf(productId)});
        } else {
            ContentValues values = new ContentValues();
            values.put("quantity", cantidad);
            int rows = db.update("cart_items", values, "cart_id=? AND product_id=?", new String[]{String.valueOf(cartId), String.valueOf(productId)});
            if (rows == 0) {
                values.put("cart_id", cartId);
                values.put("product_id", productId);
                db.insert("cart_items", null, values);
            }
        }
    }

    // Obtener items del carrito como CartItem
    public List<CartItem> getCartItems(int cartId) {
        List<CartItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT p.id, p.name, p.description, p.price, p.image_url, p.stock, p.category_id, p.brand, ci.quantity " +
                "FROM cart_items ci " +
                "JOIN products p ON ci.product_id = p.id " +
                "WHERE ci.cart_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(cartId)});
        if (cursor.moveToFirst()) {
            do {
                Product product = new Product(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getString(4),
                        cursor.getInt(5),
                        cursor.getInt(6),
                        cursor.getString(7),
                        cursor.getInt(8)
                );
                CartItem item = new CartItem(product, cursor.getInt(8));
                items.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }

// =========================
// MÉTODOS PARA PEDIDOS
// =========================

    // Insertar un pedido y sus ítems asociados (transacción segura)
    public long insertOrder(int userId, double total, String status, int addressId, List<CartItem> items) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        long orderId = -1;
        try {
            // Inserta el pedido principal
            ContentValues orderValues = new ContentValues();
            orderValues.put("user_id", userId);
            orderValues.put("total", total);
            orderValues.put("date", System.currentTimeMillis());
            orderValues.put("status", status);
            orderValues.put("address_id", addressId);

            orderId = db.insert("orders", null, orderValues);

            // Inserta cada ítem del pedido y actualiza el stock de los productos
            for (CartItem item : items) {
                ContentValues itemValues = new ContentValues();
                itemValues.put("order_id", orderId);
                itemValues.put("product_id", item.getProduct().getId());
                itemValues.put("quantity", item.getQuantity());
                itemValues.put("unit_price", item.getProduct().getPrice());
                db.insert("order_items", null, itemValues);

                // Actualiza el stock del producto restando la cantidad comprada
                int newStock = item.getProduct().getStock() - item.getQuantity();
                ContentValues stockValues = new ContentValues();
                stockValues.put("stock", newStock);
                db.update("products", stockValues, "id = ?", new String[]{String.valueOf(item.getProduct().getId())});
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return orderId;
    }

    // Obtener el historial de pedidos de un usuario
    public List<Order> getOrdersByUser(int userId) {
        List<Order> orders = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Consulta SQL para obtener los pedidos del usuario, ordenados por fecha (más antiguo primero)
        String query = "SELECT id, total, date, status FROM orders WHERE user_id = ? ORDER BY date ASC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                int orderId = cursor.getInt(0);
                double total = cursor.getDouble(1);
                String date = cursor.getString(2);
                String status = cursor.getString(3);
                // Obtiene los ítems del pedido
                List<OrderItem> items = getOrderItems(orderId);

                Order order = new Order(orderId, total, date, status, items);
                orders.add(order);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return orders;
    }

    // Obtener el historial de facturas de un usuario
    public List<Invoice> getInvoicesByUser(int userId) {
        List<Invoice> invoices = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Consulta SQL para obtener las facturas del usuario, ordenadas por fecha
        String query = "SELECT id, amount, date FROM invoices WHERE user_id = ? ORDER BY date ASC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                int invoiceId = cursor.getInt(0);
                double amount = cursor.getDouble(1);
                String date = cursor.getString(2);

                // Crea el objeto Invoice según tu modelo
                Invoice invoice = new Invoice(invoiceId, date, amount);
                invoices.add(invoice);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return invoices;
    }

    // Obtener los ítems de un pedido (incluyendo el nombre del producto)
    public List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Consulta SQL para obtener los ítems del pedido con el nombre del producto
        String query = "SELECT p.name, oi.quantity, oi.unit_price " +
                "FROM order_items oi " +
                "JOIN products p ON oi.product_id = p.id " +
                "WHERE oi.order_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(orderId)});
        if (cursor.moveToFirst()) {
            do {
                String productName = cursor.getString(0);
                int quantity = cursor.getInt(1);
                double unitPrice = cursor.getDouble(2);
                OrderItem item = new OrderItem(productName, quantity, unitPrice);
                items.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }

    // Añadir un producto al carrito, verificando el stock disponible
    public boolean addProductToCart(int cartId, int productId, int cantidad) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Verifica el stock disponible del producto
        int stock = getStockForProduct(productId);
        if (cantidad > stock) {
            return false; // No hay suficiente stock
        }

        // Consulta si el producto ya está en el carrito
        Cursor cursor = db.rawQuery(
                "SELECT quantity FROM cart_items WHERE cart_id = ? AND product_id = ?",
                new String[]{String.valueOf(cartId), String.valueOf(productId)}
        );

        int nuevaCantidad = cantidad;
        if (cursor.moveToFirst()) {
            // Si ya existe, suma la cantidad nueva a la existente
            nuevaCantidad += cursor.getInt(0);
            if (nuevaCantidad > stock) {
                cursor.close();
                return false; // No hay suficiente stock para la suma total
            }
            // Actualiza la cantidad en el carrito
            ContentValues values = new ContentValues();
            values.put("quantity", nuevaCantidad);
            db.update("cart_items", values, "cart_id=? AND product_id=?", new String[]{String.valueOf(cartId), String.valueOf(productId)});
        } else {
            // Si no existe, inserta el producto en el carrito
            ContentValues values = new ContentValues();
            values.put("cart_id", cartId);
            values.put("product_id", productId);
            values.put("quantity", cantidad);
            db.insert("cart_items", null, values);
        }
        cursor.close();
        return true;
    }

    // Verifica si un email ya existe en la base de datos
    public boolean emailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE email = ?", new String[]{email});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    // Insertar un nuevo usuario en la base de datos
    public long insertUser(String name, String email, String passwordHash, String userType) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", passwordHash);
        values.put("registration_date", String.valueOf(System.currentTimeMillis()));
        values.put("user_type", userType);
        return db.insert("users", null, values);
    }

    // Insertar un nuevo producto en la base de datos
    public boolean addProduct(String name, String description, double price, String imageUrl, int stock, int categoryId, String brand) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description);
        values.put("price", price);
        values.put("image_url", imageUrl);
        values.put("stock", stock);
        values.put("category_id", categoryId);
        values.put("brand", brand);
        long result = db.insert("products", null, values);
        db.close();
        return result != -1;
    }


// Insertar una nueva categoría y devolver su ID (o -1 si ya existe)
    public long insertCategory(String name) {
        // Verifica si la categoría ya existe para evitar duplicados
        if (categoryExists(name)) {
            return -1; // Ya existe una categoría con ese nombre
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        long id = db.insert("categories", null, values);
        db.close();
        return id;
    }

    // Verificar si ya existe una categoría con ese nombre
    public boolean categoryExists(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM categories WHERE name = ?", new String[]{name});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }

    // Obtener todas las categorías ordenadas por nombre
    public List<Category> getAllCategories() {
        List<Category> categories = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Consulta SQL para obtener todas las categorías ordenadas por nombre
        Cursor cursor = db.rawQuery("SELECT * FROM categories ORDER BY name", null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                // Crea el objeto Category y lo añade a la lista
                categories.add(new Category(id, name));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return categories;
    }

    // Actualizar una categoría existente por ID
    public boolean updateCategory(int id, String name) {
        // Opcional: puedes evitar duplicados aquí también
        if (categoryExists(name)) {
            return false; // Ya existe una categoría con ese nombre
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        // Actualiza la categoría con el nuevo nombre
        int rowsAffected = db.update("categories", values, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rowsAffected > 0;
    }

    // Eliminar una categoría por ID
    public boolean deleteCategory(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Elimina la categoría con el ID especificado
        int rowsAffected = db.delete("categories", "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rowsAffected > 0;
    }

    // Obtener todos los productos de una categoría específica por ID
    public List<Product> getProductsByCategoryId(int categoryId) {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Consulta SQL para obtener los productos de la categoría indicada
        Cursor cursor = db.rawQuery("SELECT * FROM products WHERE category_id = ?", new String[]{String.valueOf(categoryId)});
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
                String imageUrl = cursor.getString(cursor.getColumnIndexOrThrow("image_url"));
                int stock = cursor.getInt(cursor.getColumnIndexOrThrow("stock"));
                int catId = cursor.getInt(cursor.getColumnIndexOrThrow("category_id"));
                String brand = cursor.getString(cursor.getColumnIndexOrThrow("brand"));
                // Crea el objeto Product y lo añade a la lista
                products.add(new Product(id, name, description, price, imageUrl, stock, catId, brand));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return products;
    }

// CRUD PRODUCTOS

    // Insertar un nuevo producto en la base de datos
    public long insertProduct(String name, String description, double price, String imageUrl, int stock, int categoryId, String brand) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description);
        values.put("price", price);
        values.put("image_url", imageUrl);
        values.put("stock", stock);
        values.put("category_id", categoryId);
        values.put("brand", brand);
        long result = db.insert("products", null, values);
        db.close();
        return result;
    }

    // Actualizar un producto existente por ID
    public boolean updateProduct(int id, String name, String description, double price, String imageUrl, int stock, int categoryId, String brand) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description);
        values.put("price", price);
        values.put("image_url", imageUrl);
        values.put("stock", stock);
        values.put("category_id", categoryId);
        values.put("brand", brand);
        // Actualiza el producto con el ID especificado
        int rows = db.update("products", values, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // Eliminar un producto por ID
    public boolean deleteProduct(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Elimina el producto con el ID especificado
        int rows = db.delete("products", "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // Obtener todos los productos de la base de datos
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Consulta SQL para obtener todos los productos
        Cursor cursor = db.rawQuery("SELECT id, name, description, price, image_url, stock, category_id, brand FROM products", null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                String description = cursor.getString(2);
                double price = cursor.getDouble(3);
                String imageUrl = cursor.getString(4);
                int stock = cursor.getInt(5);
                int categoryId = cursor.getInt(6);
                String brand = cursor.getString(7);
                // Crea el objeto Product y lo añade a la lista
                Product product = new Product(id, name, description, price, imageUrl, stock, categoryId, brand);
                products.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return products;
    }

}