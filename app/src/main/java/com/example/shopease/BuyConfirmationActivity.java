package com.example.shopease;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BuyConfirmationActivity extends AppCompatActivity {

    private static final String TAG = "BuyConfirmationActivity";
    private TextView productNameTextView, productPriceTextView, totalAmountTextView;
    private EditText quantityInput, shippingAddressInput;
    private Button confirmOrderButton;
    private BottomNavigationView bottomNavigationView;
    private ImageView productImage;

    private String productName;
    private double productPrice;
    private int productId;
    private String imageUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy_confirmation);

        // Initialize views
        productNameTextView = findViewById(R.id.productName);
        productPriceTextView = findViewById(R.id.productPrice);
        totalAmountTextView = findViewById(R.id.totalAmount);
        quantityInput = findViewById(R.id.quantityInput);
        shippingAddressInput = findViewById(R.id.shippingAddressInput);
        confirmOrderButton = findViewById(R.id.confirmOrderButton);
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        productImage = findViewById(R.id.productImage);

        // Get data from Intent
        productName = getIntent().getStringExtra("productName");
        productPrice = getIntent().getDoubleExtra("productPrice", 0.0);
        productId = getIntent().getIntExtra("productId", -1);
        imageUrl = getIntent().getStringExtra("productImageUrl");

        // Display data
        productNameTextView.setText("Product: " + productName);
        productPriceTextView.setText(String.format("Price: $%.2f", productPrice));
        if (imageUrl != null && !imageUrl.isEmpty() && imageUrl.startsWith("http")) {
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.general)
                    .error(R.drawable.general)
                    .into(productImage);
        } else {
            Log.e(TAG, "Invalid image URL: " + imageUrl);
            Glide.with(this)
                    .load(R.drawable.general)
                    .into(productImage);
        }

        // Handle quantity input
        quantityInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                calculateTotalAmount();
            }
        });

        confirmOrderButton.setOnClickListener(v -> confirmOrder());
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                startActivity(new Intent(BuyConfirmationActivity.this, HomeActivity.class));
                return true;
            } else if (itemId == R.id.navigation_cart) {
                startActivity(new Intent(BuyConfirmationActivity.this, CartActivity.class));
                return true;
            } else if (itemId == R.id.navigation_profile) {
                startActivity(new Intent(BuyConfirmationActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });
        calculateTotalAmount();
    }

    private void calculateTotalAmount() {
        try {
            int quantity = Integer.parseInt(quantityInput.getText().toString());
            double total = quantity * productPrice;
            totalAmountTextView.setText(String.format("Total: $%.2f", total));
        } catch (NumberFormatException e) {
            totalAmountTextView.setText("Total: $0.00");
        }
    }

    private void confirmOrder() {
        String shippingAddress = shippingAddressInput.getText().toString();
        int quantity;

        try {
            quantity = Integer.parseInt(quantityInput.getText().toString());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid quantity!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (shippingAddress.isEmpty()) {
            Toast.makeText(this, "Enter a shipping address!", Toast.LENGTH_SHORT).show();
            return;
        }
        int userId = UserPreferences.getCurrentUserId(this);
        if (userId != -1) {
            String orderDate = getCurrentDate();
            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.execute(() -> {
                try {
                    SQLServerHelper.addOrder(userId, productId, quantity, productPrice, shippingAddress, orderDate);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Order confirmed!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                } catch (Exception e) {
                    Log.e(TAG, "Error confirming order", e);
                    runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            });
        } else {
            Log.e(TAG, "No user logged in.");
            Toast.makeText(this, "No user logged in.", Toast.LENGTH_SHORT).show();
        }
    }
    private String getCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        return dateFormat.format(new Date());
    }
}