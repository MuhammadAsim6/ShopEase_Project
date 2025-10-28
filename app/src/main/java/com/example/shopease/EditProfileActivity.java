package com.example.shopease;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.squareup.picasso.Picasso;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EditProfileActivity extends AppCompatActivity {

    private static final String TAG = "EditProfileActivity";
    private ImageView editProfileImageView;
    private Button saveProfileButton, cancelButton;
    private Uri selectedImageUri;
    private int userId;

    // Database credentials
    private static final String DB_URL = "jdbc:jtds:sqlserver://sql1server1.database.windows.net:1433;databasename=shopease;encrypt=true;ssl=request";
    private static final String DB_USER = "sqladmin@sql1server1";
    private static final String DB_PASSWORD = "Shopease15";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Get userId from Intent
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User ID not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        editProfileImageView = findViewById(R.id.editProfileImageView);
        saveProfileButton = findViewById(R.id.saveProfileButton);
        cancelButton = findViewById(R.id.cancelButton);

        // Load the current profile picture
        loadCurrentProfilePicture();

        editProfileImageView.setOnClickListener(v -> {
            Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImageLauncher.launch(galleryIntent);
        });

        saveProfileButton.setOnClickListener(v -> {
            if (selectedImageUri != null) {
                uploadProfilePicture(selectedImageUri);
            } else {
                Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show();
            }
        });

        cancelButton.setOnClickListener(v -> finish());
    }

    private void loadCurrentProfilePicture() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            Connection conn = null;
            PreparedStatement stmt = null;
            ResultSet rs = null;
            try {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                // Changed query to match new schema
                String query = "SELECT profile_picture FROM UserProfiles WHERE user_id = ?";
                stmt = conn.prepareStatement(query);
                stmt.setInt(1, userId);
                rs = stmt.executeQuery();

                if (rs.next()) {
                    String profilePictureUrl = rs.getString("profile_picture");
                    runOnUiThread(() -> {
                        if (profilePictureUrl != null && !profilePictureUrl.isEmpty()) {
                            Picasso.get().load(profilePictureUrl).into(editProfileImageView);
                        } else {
                            editProfileImageView.setImageResource(R.drawable.pro_bg);
                        }
                    });
                }
            } catch (SQLException e) {
                Log.e(TAG, "Error loading current profile picture", e);
                runOnUiThread(() -> Toast.makeText(this, "Error loading profile picture: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } finally {
                closeResources(conn, stmt, rs);
            }
        });
    }

    private void uploadProfilePicture(Uri imageUri) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            Connection conn = null;
            PreparedStatement stmt = null;
            try {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                // Changed query to match new schema
                String query = "UPDATE UserProfiles SET profile_picture = ? WHERE user_id = ?";
                Log.d(TAG, "SQL Query: " + query);
                stmt = conn.prepareStatement(query);
                stmt.setString(1, imageUri.toString());
                stmt.setInt(2, userId);

                int rowsAffected = stmt.executeUpdate();
                runOnUiThread(() -> {
                    if (rowsAffected > 0) {
                        Toast.makeText(this, "Profile picture updated successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to update profile picture in the database", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (SQLException e) {
                Log.e(TAG, "Error updating profile picture", e);
                runOnUiThread(() -> Toast.makeText(this, "Error updating profile picture: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } finally {
                closeResources(conn, stmt, null);
            }
        });
    }

    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null && data.getData() != null) {
                        selectedImageUri = data.getData();
                        editProfileImageView.setImageURI(selectedImageUri);
                    }
                }
            }
    );

    private void closeResources(Connection conn, PreparedStatement stmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                Log.e(TAG, "Error closing ResultSet", e);
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                Log.e(TAG, "Error closing PreparedStatement", e);
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                Log.e(TAG, "Error closing Connection", e);
            }
        }
    }
}