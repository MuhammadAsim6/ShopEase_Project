package com.example.shopease;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegisterActivity extends AppCompatActivity {
    TextView btn;
    Button btnRegister;
    private EditText inputUsername, InputPassword, InputEmail, InputConfirmPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        btn = findViewById(R.id.AlreadyhaveanAccount);
        inputUsername = findViewById(R.id.inputUsername);
        InputEmail = findViewById(R.id.inputEmail);
        InputPassword = findViewById(R.id.inputPassword);
        InputConfirmPassword = findViewById(R.id.inputConformPassword);

        btnRegister = findViewById(R.id.btnRegister);
        btnRegister.setOnClickListener(view -> {
            if (checkCredentails()) {
                String username = inputUsername.getText().toString();
                String email = InputEmail.getText().toString();
                String password = InputPassword.getText().toString();

                SQLServerHelper.registerUser(username, email, password);

                int userId = SQLServerHelper.getUserId(username);
                if (userId != -1) {
                    UserPreferences.setCurrentUserId(this, userId);
                    Toast.makeText(this, "User registered successfully!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "User registration failed.", Toast.LENGTH_SHORT).show();
                }
            }
        });
        btn.setOnClickListener(view -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private boolean checkCredentails() {
        String username = inputUsername.getText().toString();
        String email = InputEmail.getText().toString();
        String password = InputPassword.getText().toString();
        String confirmPassword = InputConfirmPassword.getText().toString();

        if (username.isEmpty() || username.length() < 7) {
            showError(inputUsername, "Your username is not valid");
        } else if (email.isEmpty() || !email.contains("@")) {
            showError(InputEmail, "Email is not valid");
        } else if (password.isEmpty() || password.length() < 7) {
            showError(InputPassword, "Password must be 7 character");
        } else if (confirmPassword.isEmpty() || !confirmPassword.equals(password)) {
            showError(InputPassword, " Password does not match");
        } else {
            return true;
        }
        return false;
    }

    private void showError(EditText input, String s) {
        input.setError(s);
        input.requestFocus();
    }
}