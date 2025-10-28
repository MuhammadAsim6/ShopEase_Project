package com.example.shopease;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdminActivity extends AppCompatActivity {

    private static final String TAG = "AdminActivity";
    private EditText productNameEditText, productPriceEditText, productImageUrlEditText, productDescriptionEditText, productStockQuantityEditText;
    private Button addProductButton;

    // Database credentials
    private static final String DB_URL = "jdbc:jtds:sqlserver://sql1server1.database.windows.net:1433;databasename=shopease;encrypt=true;ssl=request";
    private static final String DB_USER = "sqladmin@sql1server1";
    private static final String DB_PASSWORD = "Shopease15";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        productNameEditText = findViewById(R.id.productNameEditText);
        productPriceEditText = findViewById(R.id.productPriceEditText);
        productImageUrlEditText = findViewById(R.id.productImageUrlEditText);
        productDescriptionEditText = findViewById(R.id.productDescriptionEditText);
        productStockQuantityEditText = findViewById(R.id.productStockQuantityEditText);
        addProductButton = findViewById(R.id.addProductButton);

        addProductButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addProduct();
            }
        });
    }

    private void addProduct() {
        String productName = productNameEditText.getText().toString().trim();
        String productPriceStr = productPriceEditText.getText().toString().trim();
        String productImageUrl = productImageUrlEditText.getText().toString().trim();
        String productDescription = productDescriptionEditText.getText().toString().trim();
        String productStockQuantityStr = productStockQuantityEditText.getText().toString().trim();

        if (productName.isEmpty() || productPriceStr.isEmpty() || productImageUrl.isEmpty() || productDescription.isEmpty() || productStockQuantityStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double productPrice;
        int productStockQuantity;
        try {
            productPrice = Double.parseDouble(productPriceStr);
            productStockQuantity = Integer.parseInt(productStockQuantityStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price or stock quantity", Toast.LENGTH_SHORT).show();
            return;
        }

        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            Connection conn = null;
            PreparedStatement pstmt = null;
            try {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                String query = "INSERT INTO Products (ProductName, Price, image_url, Description, stock_quantity) VALUES (?, ?, ?, ?, ?)";
                pstmt = conn.prepareStatement(query);
                pstmt.setString(1, productName);
                pstmt.setDouble(2, productPrice);
                pstmt.setString(3, productImageUrl);
                pstmt.setString(4, productDescription);
                pstmt.setInt(5, productStockQuantity);
                pstmt.executeUpdate();

                runOnUiThread(() -> {
                    Toast.makeText(this, "Product added successfully", Toast.LENGTH_SHORT).show();
                    // Clear fields after adding
                    productNameEditText.setText("");
                    productPriceEditText.setText("");
                    productImageUrlEditText.setText("");
                    productDescriptionEditText.setText("");
                    productStockQuantityEditText.setText("");
                });
            } catch (SQLException e) {
                Log.e(TAG, "Error adding product", e);
                runOnUiThread(() -> Toast.makeText(this, "Error adding product", Toast.LENGTH_SHORT).show());
            } finally {
                closeResources(conn, pstmt);
            }
        });
    }

    private void closeResources(Connection conn, PreparedStatement pstmt) {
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
}