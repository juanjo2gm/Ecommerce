package com.jjromeroapp.ecommerceapp.ui.user;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.jjromeroapp.ecommerceapp.util.PasswordUtils;
import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.data.DatabaseHelper;
import com.jjromeroapp.ecommerceapp.ui.admin.AdminMenuActivity;
import com.jjromeroapp.ecommerceapp.ui.catalog.CategoriesActivity;

// Actividad para el inicio de sesión de usuarios
public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnToRegister;
    private DatabaseHelper dbHelper;

    // Variables para control de intentos fallidos y bloqueo
    private int failedAttempts = 0;
    private long lockoutEndTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializa los componentes de la interfaz
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        btnToRegister = findViewById(R.id.btn_to_register);

        dbHelper = new DatabaseHelper(this);

        // Recupera el tiempo de bloqueo desde las preferencias compartidas
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        lockoutEndTime = prefs.getLong("lockout_end_time", 0);

        // Configura el botón de inicio de sesión
        btnLogin.setOnClickListener(v -> {
            // Verifica si el usuario está bloqueado por exceso de intentos
            if (System.currentTimeMillis() < lockoutEndTime) {
                Toast.makeText(LoginActivity.this, "Demasiados intentos. Inténtalo en 5 minutos.", Toast.LENGTH_SHORT).show();
                return;
            }

            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();

            // Validaciones de correo electrónico y contraseña
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Por favor ingresa un correo electrónico válido");
                return;
            }
            if (password.isEmpty()) {
                etPassword.setError("Por favor ingresa la contraseña");
                return;
            }

            // Genera el hash de la contraseña y valida el login
            String hash = PasswordUtils.hashPassword(password);
            int userId = dbHelper.validateLogin(email, hash);

            if (userId > 0) {
                // Login exitoso: reinicia el contador de intentos fallidos
                failedAttempts = 0;

                // Obtiene el tipo de usuario
                String userType = dbHelper.getUserTypeById(userId);

                // Guarda la sesión del usuario y limpia el bloqueo
                prefs.edit()
                        .putInt("user_id", userId)
                        .putString("user_type", userType)
                        .putLong("lockout_end_time", 0)
                        .apply();

                Toast.makeText(this, "Bienvenido", Toast.LENGTH_SHORT).show();

                // Redirige según el tipo de usuario
                if ("admin".equals(userType)) {
                    startActivity(new Intent(this, AdminMenuActivity.class));
                } else {
                    startActivity(new Intent(this, CategoriesActivity.class));
                }
                finish();

            } else {
                // Login fallido: incrementa el contador de intentos fallidos
                failedAttempts++;
                if (failedAttempts >= 5) {
                    // Bloquea la cuenta por 5 minutos tras 5 intentos fallidos
                    lockoutEndTime = System.currentTimeMillis() + (5 * 60 * 1000); // 5 minutos
                    prefs.edit().putLong("lockout_end_time", lockoutEndTime).apply();
                    Toast.makeText(LoginActivity.this, "Cuenta bloqueada temporalmente. Inténtalo en 5 minutos.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Configura el botón para ir a la actividad de registro
        btnToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }
}
