package com.example.shopease;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.squareup.picasso.Picasso;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";
    private TextView profileName, profileEmail;
    private ImageView profileImageView;
    private TextView logoutButton;
    private RecyclerView orderHistoryRecyclerView;
    private OrderHistoryAdapter orderHistoryAdapter;
    private BottomNavigationView bottomNavigationView;
    private int userId; // Now dynamic

    // Database credentials - Consider moving these to a more secure location
    private static final String DB_URL = "jdbc:jtds:sqlserver://sql1server1.database.windows.net:1433;databasename=shopease;encrypt=true;ssl=request";
    private static final String DB_USER = "sqladmin@sql1server1";
    private static final String DB_PASSWORD = "Shopease15";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Get userId from Intent
        userId = getIntent().getIntExtra("USER_ID", -1); // -1 is a default value if not found
        if (userId == -1) {
            Toast.makeText(this, "User ID not found!", Toast.LENGTH_SHORT).show();
            finish(); // Close activity if no user ID
            return;
        }

        // Initialize views
        profileImageView = findViewById(R.id.profileImageView);
        profileName = findViewById(R.id.userNameTextView);
        profileEmail = findViewById(R.id.userEmailTextView);
        logoutButton = findViewById(R.id.logoutButton);
        orderHistoryRecyclerView = findViewById(R.id.orderHistoryRecyclerView);
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Set up RecyclerView
        orderHistoryRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Set up listeners
        logoutButton.setOnClickListener(view -> {
            Toast.makeText(this, "Logged out!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        });

        // Set up BottomNavigationView
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            // Check if Home item is selected
            if (itemId == R.id.navigation_home) {
                Intent homeIntent = new Intent(this, HomeActivity.class);
                homeIntent.putExtra("USER_ID", userId);
                startActivity(homeIntent);
                return true;

                // Check if Cart item is selected
            } else if (itemId == R.id.navigation_cart) {
                Intent cartIntent = new Intent(this, CartActivity.class);
                cartIntent.putExtra("USER_ID", userId);
                startActivity(cartIntent);
                return true;

                // Check if Profile item is selected
            } else if (itemId == R.id.navigation_profile) {
                // No need to start ProfileActivity again if already in ProfileActivity
                return true;
            } else if (itemId == R.id.navigation_About_us) {
                Intent aboutintent = new Intent(this, AboutUsActivity.class);
                aboutintent.putExtra("USER_ID", userId);
                startActivity(aboutintent); // Start ProfileActivity
                return true;
            } else {
                return false;
            }
        });

        // Fetch user data from the database
        fetchUserDataFromDatabase();
        // Fetch order history from the database
        fetchOrderHistoryFromDatabase();
    }

    private void fetchUserDataFromDatabase() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            Connection conn = null;
            PreparedStatement stmt = null;
            ResultSet rs = null;
            try {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                // Corrected query to match new schema
                String query = "SELECT u.username, u.email, up.profile_picture FROM Users u LEFT JOIN UserProfiles up ON u.user_id = up.user_id WHERE u.user_id = ?";
                stmt = conn.prepareStatement(query);
                stmt.setInt(1, userId);
                rs = stmt.executeQuery();

                if (rs.next()) {
                    String username = rs.getString("username");
                    String email = rs.getString("email");
                    String profilePictureUrl = rs.getString("profile_picture");
                    Log.d(TAG, "Profile Picture URL: " + profilePictureUrl); // Debugging line

                    runOnUiThread(() -> {
                        profileName.setText(username);
                        profileEmail.setText(email);
                        // Load profile picture using Picasso
                        if (profilePictureUrl != null && !profilePictureUrl.isEmpty()) {
                            Picasso.get().load(profilePictureUrl)
                                    .into(profileImageView, new com.squareup.picasso.Callback() {
                                        @Override
                                        public void onSuccess() {
                                            Log.d(TAG, "Picasso: Image loaded successfully");
                                        }

                                        @Override
                                        public void onError(Exception e) {
                                            Log.e(TAG, "Picasso: Error loading image", e);
                                            profileImageView.setImageResource(R.drawable.pro_bg);
                                        }
                                    });
                        } else {
                            // Set a default image if no profile picture is available
                            profileImageView.setImageResource(R.drawable.pro_bg);
                        }
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "User not found!", Toast.LENGTH_SHORT).show());
                }
            } catch (SQLException e) {
                Log.e(TAG, "Error fetching user data", e);
                runOnUiThread(() -> Toast.makeText(this, "Error fetching user data: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } finally {
                closeResources(conn, stmt, rs);
            }
        });
    }

    private void fetchOrderHistoryFromDatabase() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            Connection conn = null;
            PreparedStatement stmt = null;
            ResultSet rs = null;
            List<Order> orderList = new ArrayList<>();
            try {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                // Changed query to match new schema
                String query = "SELECT order_id, order_status, total_amount, order_date, shipping_address FROM Orders WHERE user_id = ?";
                stmt = conn.prepareStatement(query);
                stmt.setInt(1, userId);
                rs = stmt.executeQuery();

                while (rs.next()) {
                    int orderId = rs.getInt("order_id");
                    String orderStatus = rs.getString("order_status");
                    double totalAmount = rs.getDouble("total_amount");
                    String orderDate = rs.getString("order_date");
                    String shippingAddress = rs.getString("shipping_address");
                    Order order = new Order(orderId, userId, orderStatus, totalAmount, orderDate, shippingAddress);
                    orderList.add(order);
                }

                runOnUiThread(() -> {
                    orderHistoryAdapter = new OrderHistoryAdapter(orderList);
                    orderHistoryRecyclerView.setAdapter(orderHistoryAdapter);
                });
            } catch (SQLException e) {
                Log.e(TAG, "Error fetching order history", e);
                runOnUiThread(() -> Toast.makeText(this, "Error fetching order history: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } finally {
                closeResources(conn, stmt, rs);
            }
        });
    }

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