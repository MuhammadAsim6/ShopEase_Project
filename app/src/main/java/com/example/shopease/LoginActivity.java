package com.example.shopease;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    TextView btn, textViewSignUp;
    EditText InputPassword, InputEmail;
    Button btnLogin, btnGoogle, btnFacebook;

    // Admin credentials (for simplicity, hardcoded here)
    private static final String ADMIN_EMAIL = "admin@shopease.com"; // Changed to email
    private static final String ADMIN_PASSWORD = "adminpassword";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        btn = findViewById(R.id.textViewSignUp);
        InputPassword = findViewById(R.id.inputPassword);
        InputEmail = findViewById(R.id.inputEmail);
        btnLogin = findViewById(R.id.btnlogin);
        textViewSignUp = findViewById(R.id.textViewSignUp);

        btnLogin.setOnClickListener(view -> {
            if (checkCredentials()) {
                String email = InputEmail.getText().toString();
                String password = InputPassword.getText().toString();

                // Check if it's the admin
                if (email.equals(ADMIN_EMAIL) && password.equals(ADMIN_PASSWORD)) {
                    navigateToHome(0, true); // Admin has userId 0 and isAdmin true
                } else {
                    loginUser(email, password);
                }
            }
        });
        textViewSignUp.setOnClickListener(view -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private boolean checkCredentials() {
        String email = InputEmail.getText().toString();
        String password = InputPassword.getText().toString();

        if (email.isEmpty() || !email.contains("@")) {
            showError(InputEmail, "Email is not valid");
            return false;
        } else if (password.isEmpty() || password.length() < 7) {
            showError(InputPassword, "Password must be 7 characters");
            return false;
        }
        return true;
    }

    private void showError(EditText input, String s) {
        input.setError(s);
        input.requestFocus();
    }

    private void loginUser(String email, String password) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            Connection connection = null;
            PreparedStatement stmt = null;
            ResultSet resultSet = null;
            try {
                connection = SQLServerHelper.connectToSQLServer();

                if (connection != null) {
                    String query = "SELECT user_id, password_hash FROM Users WHERE email = ?";
                    stmt = connection.prepareStatement(query);
                    stmt.setString(1, email);

                    resultSet = stmt.executeQuery();

                    if (resultSet.next()) {
                        int userId = resultSet.getInt("user_id");
                        String storedPasswordHash = resultSet.getString("password_hash");
                        String passwordHash = SQLServerHelper.hashPassword(password);

                        if (passwordHash.equals(storedPasswordHash)) {
                            // Login successful
                            // Pass userId to HomeActivity
                            runOnUiThread(() -> {
                                Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                                navigateToHome(userId, false); // Regular user, isAdmin false
                            });
                        } else {
                            runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Invalid email or password.", Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Invalid email or password.", Toast.LENGTH_SHORT).show());
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error during login", e);
                runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Error during login: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } finally {
                try {
                    if (resultSet != null) resultSet.close();
                    if (stmt != null) stmt.close();
                    if (connection != null) connection.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing resources", e);
                }
            }
        });
    }

    private void navigateToHome(int userId, boolean isAdmin) {
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.putExtra("USER_ID", userId);
        intent.putExtra("IS_ADMIN", isAdmin);
        startActivity(intent);
        finish();
    }
}