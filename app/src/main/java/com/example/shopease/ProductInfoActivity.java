package com.example.shopease;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProductInfoActivity extends AppCompatActivity {

    private static final String TAG = "ProductInfoActivity";
    private TextView productName, productPrice, productDescription, stockQuantity;
    private ImageView productImage;
    private Button addToCartButton, buyButton;

    private int userId; // Now dynamic
    private int productId;
    private double price;
    private String imageUrl;
    private String name;

    // Database credentials - Consider securing these in a more secure location
    private static final String DB_URL = "jdbc:jtds:sqlserver://sql1server1.database.windows.net:1433;databaseName=shopease;encrypt=true;ssl=request";
    private static final String DB_USER = "sqladmin@sql1server1";
    private static final String DB_PASSWORD = "Shopease15";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_info);

        // Initialize views
        productName = findViewById(R.id.productName);
        productPrice = findViewById(R.id.productPrice);
        productDescription = findViewById(R.id.productDescription);
        stockQuantity = findViewById(R.id.stockQuantity);
        productImage = findViewById(R.id.productImage);
        addToCartButton = findViewById(R.id.addToCartButton);
        buyButton = findViewById(R.id.buyButton);

        // Retrieve data from Intent
        Intent intent = getIntent();
        name = intent.getStringExtra("productName");
        price = intent.getDoubleExtra("productPrice", 0.0);
        String description = intent.getStringExtra("productDescription");
        int stock = intent.getIntExtra("stockQuantity", 0);
        imageUrl = intent.getStringExtra("productImageUrl");
        productId = intent.getIntExtra("productId", -1);
        userId = intent.getIntExtra("USER_ID", -1); // Get userId from Intent
        if (userId == -1) {
            Toast.makeText(this, "User ID not found!", Toast.LENGTH_SHORT).show();
            finish(); // Close activity if no user ID
            return;
        }

        // Display data
        productName.setText(name);
        productPrice.setText(String.format(Locale.getDefault(), "$%.2f", price));
        productDescription.setText(description);
        stockQuantity.setText(String.format(Locale.getDefault(), "Stock: %d", stock));

        // Load image using Glide with error handling and URL validation
        if (imageUrl != null && !imageUrl.isEmpty() && imageUrl.startsWith("http")) {
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.general)
                    .error(R.drawable.general)
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            Log.e(TAG, "Glide load failed for URL: " + imageUrl, e);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            return false;
                        }
                    })
                    .into(productImage);
        } else {
            Log.e(TAG, "Invalid image URL: " + imageUrl);
            Glide.with(this)
                    .load(R.drawable.general)
                    .into(productImage);
        }

        // Add to Cart Button Listener
        addToCartButton.setOnClickListener(v -> addToCart(userId, productId, 1)); // Add one item by default

        // Buy Now Button Listener
        buyButton.setOnClickListener(v -> buyNow(userId, productId, 1)); // Buy one item by default
    }

    // Add product to the cart in database
    private void addToCart(int userId, int productId, int quantity) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            Connection conn = null;
            PreparedStatement stmt = null;
            ResultSet rs = null;
            try {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                Log.d(TAG, "Database connection successful!");
                // Check if the user has a cart
                int cartId = getOrCreateCart(conn, userId);

                // Check if the product is already in the cart
                String checkQuery = "SELECT quantity FROM CartItems WHERE cart_id = ? AND product_id = ?";
                stmt = conn.prepareStatement(checkQuery);
                stmt.setInt(1, cartId);
                stmt.setInt(2, productId);
                rs = stmt.executeQuery();

                if (rs.next()) {
                    // Product is already in the cart, update the quantity
                    int currentQuantity = rs.getInt("quantity");
                    int newQuantity = currentQuantity + quantity;
                    String updateQuery = "UPDATE CartItems SET quantity = ? WHERE cart_id = ? AND product_id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                        updateStmt.setInt(1, newQuantity);
                        updateStmt.setInt(2, cartId);
                        updateStmt.setInt(3, productId);
                        updateStmt.executeUpdate();
                    }
                    runOnUiThread(() -> Toast.makeText(this, "Cart updated", Toast.LENGTH_SHORT).show());} else {
                    // Product is not in the cart, insert a new row
                    String insertQuery = "INSERT INTO CartItems (cart_id, product_id, quantity) VALUES (?, ?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                        insertStmt.setInt(1, cartId);
                        insertStmt.setInt(2, productId);
                        insertStmt.setInt(3, quantity);
                        insertStmt.executeUpdate();
                    }
                    runOnUiThread(() -> Toast.makeText(this, "Product added to cart", Toast.LENGTH_SHORT).show());
                }
            } catch (SQLException e) {
                Log.e(TAG, "Error adding to cart", e);
                runOnUiThread(() -> Toast.makeText(this, "Error adding to cart", Toast.LENGTH_SHORT).show());
            } finally {
                // Close resources
                closeResources(conn, stmt, rs);
            }
        });
    }

    // Get or create a cart for the user
    private int getOrCreateCart(Connection conn, int userId) throws SQLException {
        String query = "SELECT cart_id FROM Cart WHERE user_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("cart_id");
                } else {
                    // Create a new cart
                    String insertQuery = "INSERT INTO Cart (user_id) VALUES (?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery, PreparedStatement.RETURN_GENERATED_KEYS)) {
                        insertStmt.setInt(1, userId);
                        insertStmt.executeUpdate();
                        try (ResultSet generatedKeys = insertStmt.getGeneratedKeys()) {
                            if (generatedKeys.next()) {
                                return generatedKeys.getInt(1);
                            } else {
                                throw new SQLException("Creating cart failed, no ID obtained.");
                            }
                        }
                    }
                }
            }
        }
    }

    // Close resources utility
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

    // Buy the product (process the order)
    private void buyNow(int userId, int productId, int quantity) {
        Intent intent = new Intent(ProductInfoActivity.this, BuyConfirmationActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("productId", productId);
        intent.putExtra("quantity", quantity);
        intent.putExtra("productPrice", price);
        intent.putExtra("productImageUrl", imageUrl);
        intent.putExtra("productName", name);
        startActivity(intent);
    }
}