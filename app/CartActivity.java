package com.example.shopease;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity {

    private static final String TAG = "CartActivity";
    private RecyclerView recyclerView;
    private List<CartItem> cartItems;
    private CartAdapter cartAdapter;
    private SQLiteDatabase db;
    private BottomNavigationView bottomNavigationView;
    private NavController navController;

    // Database name and table name
    private static final String DATABASE_NAME = "shopease.db"; 
    private static final String CART_TABLE_NAME = "Cart";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.cartRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize BottomNavigationView
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        setupBottomNavigationView();

        // Initialize the database
        try {
            db = openOrCreateDatabase(DATABASE_NAME, MODE_PRIVATE, null);
            createCartTableIfNotExists();
        } catch (Exception e) {
            Log.e(TAG, "Error opening or creating database", e);
            Toast.makeText(this, "Error accessing database", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fetch cart items from the database
        fetchCartItems();
    }

    private void setupBottomNavigationView() {
        // Find the NavHostFragment
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment); 
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();

            // Set up the BottomNavigationView with the NavController
            androidx.navigation.ui.NavigationUI.setupWithNavController(bottomNavigationView, navController);

            // Handle item selection manually for specific cases (e.g., Home)
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_home) {
                    // Handle Home navigation
                    Intent intent = new Intent(this, HomeActivity.class); 
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); 
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.navigation_cart) {
                    navController.navigate(R.id.navigation_cart);
                    return true;
                } else if (itemId == R.id.navigation_profile){
                    navController.navigate(R.id.navigation_profile);
                    return true;
                }
                return false;
            });
        }
    }

    private void createCartTableIfNotExists() {
        // SQL statement to create the Cart table if it doesn't exist
        String createTableQuery = "CREATE TABLE IF NOT EXISTS " + CART_TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId TEXT, " +
                "productName TEXT, " +
                "price REAL, " +
                "quantity INTEGER)";
        db.execSQL(createTableQuery);
    }

    private void fetchCartItems() {
        String userId = getCurrentUserId();

        // Example query - adapt this to your actual table/column names
        String query = "SELECT * FROM " + CART_TABLE_NAME + " WHERE userId = ?";
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, new String[]{userId});
            cartItems = new ArrayList<>();

            while (cursor.moveToNext()) {
                String productName = cursor.getString(cursor.getColumnIndexOrThrow("productName"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));

                CartItem cartItem = new CartItem(productName, price, quantity);
                cartItems.add(cartItem);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching cart items", e);
            Toast.makeText(this, "Error fetching cart items", Toast.LENGTH_SHORT).show();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        // Set up RecyclerView adapter
        cartAdapter = new CartAdapter(cartItems);
        recyclerView.setAdapter(cartAdapter);
    }

    private String getCurrentUserId() {
        // Replace this with actual logic to get the current user ID
        return "123";  
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}