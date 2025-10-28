package com.example.shopease;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnItemClickListener {

    private static final String TAG = "CartActivity";
    private RecyclerView recyclerView;
    private List<CartItem> cartItems = new ArrayList<>();
    private CartAdapter cartAdapter;
    private BottomNavigationView bottomNavigationView;
    private TextView emptyCartTextView;
    private int userId;

    private static final String DB_URL = "jdbc:jtds:sqlserver://sql1server1.database.windows.net:1433;databasename=shopease;encrypt=true;ssl=request";
    private static final String DB_USER = "sqladmin@sql1server1";
    private static final String DB_PASSWORD = "Shopease15";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // Get userId from Intent
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User ID not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        recyclerView = findViewById(R.id.cartRecyclerView);
        emptyCartTextView = findViewById(R.id.emptyCartTextView);
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // RecyclerView setup
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(cartItems, this, this);
        recyclerView.setAdapter(cartAdapter);

        // BottomNavigationView setup
        setupBottomNavigationView();

        // Fetch cart items
        fetchCartItems();
    }

    private void setupBottomNavigationView() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                Intent homeIntent = new Intent(this, HomeActivity.class);
                homeIntent.putExtra("USER_ID", userId);
                startActivity(homeIntent);
                return true;
            } else if (itemId == R.id.navigation_profile) {
                Intent profileIntent = new Intent(this, ProfileActivity.class);
                profileIntent.putExtra("USER_ID", userId);
                startActivity(profileIntent);
                return true;
            } else if (itemId == R.id.navigation_About_us) {
                Intent aboutIntent = new Intent(this, AboutUsActivity.class);
                aboutIntent.putExtra("USER_ID", userId);
                startActivity(aboutIntent);
                return true;
            } else {
                return false;
            }
        });
    }

    private void fetchCartItems() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            Connection conn = null;
            PreparedStatement pstmt = null;
            ResultSet rs = null;
            try {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                Log.d(TAG, "Database connection successful!");
                int cartId = getCartId(conn, userId);

                if (cartId != -1) {
                    String query = "SELECT p.ProductName, p.Price, ci.quantity, ci.cart_item_id, p.image_url, p.product_id " +
                            "FROM CartItems ci " +
                            "JOIN Products p ON ci.product_id = p.product_id " +
                            "WHERE ci.cart_id = ?";
                    pstmt = conn.prepareStatement(query);
                    pstmt.setInt(1, cartId);
                    rs = pstmt.executeQuery();

                    List<CartItem> data = new ArrayList<>();
                    while (rs.next()) {
                        String productName = rs.getString("ProductName");
                        double price = rs.getDouble("Price");
                        int quantity = rs.getInt("quantity");
                        int cartItemId = rs.getInt("cart_item_id");
                        String imageUrl = rs.getString("image_url");
                        int productId = rs.getInt("product_id");
                        data.add(new CartItem(productName, price, quantity, cartItemId, imageUrl, productId));
                    }

                    runOnUiThread(() -> {
                        cartItems.clear();
                        cartItems.addAll(data);
                        cartAdapter.notifyDataSetChanged();
                        if (cartItems.isEmpty()) {
                            emptyCartTextView.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        } else {
                            emptyCartTextView.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                        }
                    });
                } else {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "No cart found for this user.", Toast.LENGTH_LONG).show();
                        emptyCartTextView.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    });
                }
            } catch (SQLException e) {
                Log.e(TAG, "Error fetching cart items", e);
                runOnUiThread(() -> Toast.makeText(this, "Failed to load cart items.", Toast.LENGTH_LONG).show());
            } finally {
                closeResources(conn, pstmt, rs);
            }
        });
    }

    private void closeResources(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                Log.e(TAG, "Error closing ResultSet", e);
            }
        }
        if (pstmt != null) {
            try {
                pstmt.close();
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

    private int getCartId(Connection conn, int userId) throws SQLException {
        String query = "SELECT cart_id FROM Cart WHERE user_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("cart_id");
                } else {
                    return -1; // No cart found
                }
            }
        }
    }

    @Override
    public void onItemClick(CartItem cartItem) {
        // Handle item click (go to BuyConfirmationActivity)
        Intent intent = new Intent(CartActivity.this, BuyConfirmationActivity.class);
        intent.putExtra("USER_ID", userId);
        intent.putExtra("productId", cartItem.getProductId());
        intent.putExtra("quantity", cartItem.getQuantity());
        intent.putExtra("productPrice", cartItem.getPrice());
        intent.putExtra("productImageUrl", cartItem.getImageUrl());
        intent.putExtra("productName", cartItem.getProductName());
        startActivity(intent);
    }

    @Override
    public void onRemoveItem(CartItem cartItem) {
        removeItemFromDatabase(cartItem);
    }

    private void removeItemFromDatabase(CartItem cartItem) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            Connection conn = null;
            PreparedStatement pstmt = null;
            try {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                String query = "DELETE FROM CartItems WHERE cart_item_id = ?";
                pstmt = conn.prepareStatement(query);
                pstmt.setInt(1, cartItem.getCartItemId());
                pstmt.executeUpdate();
                runOnUiThread(() -> {
                    cartItems.remove(cartItem);
                    cartAdapter.notifyDataSetChanged();
                    if (cartItems.isEmpty()) {
                        emptyCartTextView.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    }
                });
            } catch (SQLException e) {
                Log.e(TAG, "Error removing item", e);
                runOnUiThread(() -> Toast.makeText(this, "Failed to remove item.", Toast.LENGTH_LONG).show());
            } finally {
                closeResources(conn, pstmt, null);
            }
        });
    }
}