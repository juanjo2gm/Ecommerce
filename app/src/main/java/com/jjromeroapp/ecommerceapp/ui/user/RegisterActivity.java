package com.jjromeroapp.ecommerceapp.ui.user;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.jjromeroapp.ecommerceapp.R;
import com.jjromeroapp.ecommerceapp.data.DatabaseHelper;
import com.jjromeroapp.ecommerceapp.util.PasswordUtils;

// Actividad para el registro de nuevos usuarios
public class RegisterActivity extends AppCompatActivity {

    EditText etName, etEmail, etPassword, etConfirmPassword;
    Button btnRegister, btnToLogin;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Inicializa los componentes de la interfaz
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        btnToLogin = findViewById(R.id.btn_to_login);

        dbHelper = new DatabaseHelper(this);

        // Configura el botón de registro
        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            String confirmPassword = etConfirmPassword.getText().toString();

            // Validaciones

            // Valida el nombre
            if (name.isEmpty() || name.length() < 6) {
                etName.setError("El nombre debe tener al menos 6 caracteres");
                return;
            }
            // Valida el correo electrónico
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("El email no es válido");
                return;
            }
            // Valida si el correo ya está registrado
            if (dbHelper.emailExists(email)) {
                etEmail.setError("El email ya está registrado");
                return;
            }
            // Valida la contraseña
            if (!isValidPassword(password)) {
                etPassword.setError("La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número");
                return;
            }
            // Valida que las contraseñas coincidan
            if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Las contraseñas no coinciden");
                return;
            }

            // Hashea la contraseña para mayor seguridad
            String hash = PasswordUtils.hashPassword(password);
            // Inserta el nuevo usuario
            long id = dbHelper.insertUser(name, email, hash, "customer");
            if (id > 0) {
                Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show();
                finish(); // Cierra la actividad y vuelve a LoginActivity
            } else {
                Toast.makeText(this, "Error al registrar", Toast.LENGTH_SHORT).show();
            }
        });

        // Configura el botón para volver a la actividad de login
        btnToLogin.setOnClickListener(v -> finish());
    }

    // Método para validar que la contraseña cumpla los requisitos de seguridad
    private boolean isValidPassword(String password) {
        return password.length() >= 8 &&
                password.matches(".*[a-z].*") &&
                password.matches(".*[A-Z].*") &&
                password.matches(".*[0-9].*");
    }

    // Guarda el estado de los campos en caso de rotación de pantalla
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("email", etEmail.getText().toString());
        outState.putString("name", etName.getText().toString());
    }

    // Restaura el estado de los campos tras rotación de pantalla
    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        etEmail.setText(savedInstanceState.getString("email"));
        etName.setText(savedInstanceState.getString("name"));
    }
}
