package com.example.shopease;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeActivity extends AppCompatActivity implements ProductAdapter.OnItemClickListener, NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "HomeActivity";
    private EditText searchBar;
    private ImageButton logoutButton, goToCartButton;
    private RecyclerView recyclerView;
    private ProductAdapter productAdapter;
    private List<Product> productList;
    private List<Product> originalProductList; // Store the original list
    private BottomNavigationView bottomNavigationView;
    private int userId; // Add userId variable
    private Button adminButton;
    private boolean isAdmin = false;

    // Database credentials - Consider moving these to a more secure location
    private static final String DB_URL = "jdbc:jtds:sqlserver://sql1server1.database.windows.net:1433;databasename=shopease;encrypt=true;ssl=request";
    private static final String DB_USER = "sqladmin@sql1server1";
    private static final String DB_PASSWORD = "Shopease15";

    // Navigation Drawer
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Get userId from Intent
        userId = getIntent().getIntExtra("USER_ID", -1); // -1 is a default value if not found
        isAdmin = getIntent().getBooleanExtra("IS_ADMIN", false);
        if (userId == -1) {
            Toast.makeText(this, "User ID not found!", Toast.LENGTH_SHORT).show();
            finish(); // Close activity if no user ID
            return;
        }

        // Initialize views
        searchBar = findViewById(R.id.searchBar);
        logoutButton = findViewById(R.id.logoutButton);
        goToCartButton = findViewById(R.id.goToCartButton);
        recyclerView = findViewById(R.id.recyclerView);
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        adminButton = findViewById(R.id.adminButton);

        // Set up RecyclerView and Adapter
        productList = new ArrayList<>();
        originalProductList = new ArrayList<>(); // Initialize the original list
        productAdapter = new ProductAdapter(productList, this, this); // Pass 'this' as the listener and context
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(productAdapter);

        // Set up listeners
        logoutButton.setOnClickListener(view -> {
            Toast.makeText(this, "Logged out!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
        });

        goToCartButton.setOnClickListener(view -> {
            Intent cartIntent = new Intent(this, CartActivity.class);
            cartIntent.putExtra("USER_ID", userId); // Pass userId to CartActivity
            startActivity(cartIntent);
        });
        // Show/hide admin button based on isAdmin flag
        if (isAdmin) {
            adminButton.setVisibility(View.VISIBLE);
            adminButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, AdminActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            adminButton.setVisibility(View.GONE);
        }

        // Set up BottomNavigationView
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            // Check if Home item is selected
            if (itemId == R.id.navigation_home) {
                // No need to start HomeActivity again if already in HomeActivity
                return true;

                // Check if Cart item is selected
            } else if (itemId == R.id.navigation_cart) {
                Intent cartIntent = new Intent(this, CartActivity.class);
                cartIntent.putExtra("USER_ID", userId); // Pass userId to CartActivity
                startActivity(cartIntent); // Start CartActivity
                return true;

                // Check if Profile item is selected
            } else if (itemId == R.id.navigation_profile) {
                Intent profileIntent = new Intent(this, ProfileActivity.class);
                profileIntent.putExtra("USER_ID", userId); // Pass userId to ProfileActivity
                startActivity(profileIntent); // Start ProfileActivity
                return true;

            } else if (itemId == R.id.navigation_About_us) {
                Intent aboutintent = new Intent(this, AboutUsActivity.class);
                aboutintent.putExtra("USER_ID", userId); // Pass userId to AboutUsActivity
                startActivity(aboutintent); // Start AboutUsActivity
                return true;
            }

            return false;
        });

        // Fetch data from the database
        fetchDataFromDatabase();

        //------------------------------------------------------------------------------------------
        // Navigation Drawer setup
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        //------------------------------------------------------------------------------------------
        // Set up search functionality
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void fetchDataFromDatabase() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            List<Product> data = new ArrayList<>();
            Connection conn = null;
            PreparedStatement stmt = null;
            ResultSet rs = null;
            try {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                Log.d(TAG, "Database connection successful!");
                String query = "SELECT product_id, ProductName, Price, Description, stock_quantity, image_url FROM Products";
                stmt = conn.prepareStatement(query);
                rs = stmt.executeQuery();
                while (rs.next()) {
                    int productId = rs.getInt("product_id");
                    String productName = rs.getString("ProductName");
                    double price = rs.getDouble("Price");
                    String description = rs.getString("Description");
                    int stockQuantity = rs.getInt("stock_quantity");
                    String image_url = rs.getString("image_url"); // Get the image URL

                    // Add product with fetched details
                    data.add(new Product(productName, price, description, stockQuantity, image_url, productId)); // Pass the image URL
                }
            } catch (SQLException e) {
                Log.e(TAG, "Error fetching products", e);
                runOnUiThread(() -> Toast.makeText(this, "Error fetching products: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } finally {
                closeResources(conn, stmt, rs);
            }

            // Update UI with fetched data
            runOnUiThread(() -> {
                productList.clear();
                originalProductList.clear(); // Clear the original list
                productList.addAll(data);
                originalProductList.addAll(data); // Add all data to the original list
                productAdapter.notifyDataSetChanged();
            });
        });
    }

    private void filterProducts(String query) {
        List<Product> filteredList = new ArrayList<>();
        if (query.isEmpty()) {
            filteredList.addAll(originalProductList); // Show all products if query is empty
        } else {
            for (Product product : originalProductList) {
                if (product.getName().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(product);
                }
            }
        }
        productList.clear();
        productList.addAll(filteredList);
        productAdapter.notifyDataSetChanged();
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

    @Override
    public void onItemClick(Product product) {
        Intent intent = new Intent(HomeActivity.this, ProductInfoActivity.class);
        intent.putExtra("productName", product.getName());
        intent.putExtra("productPrice", product.getPrice());
        intent.putExtra("productDescription", product.getDescription());
        intent.putExtra("stockQuantity", product.getStockQuantity());
        intent.putExtra("productImageUrl", product.getImageUrl()); // Corrected key: productImageUrl
        intent.putExtra("productId", product.getProductId()); // Pass the product ID
        intent.putExtra("USER_ID", userId); // Pass userId to ProductInfoActivity
        startActivity(intent);
    }

    //----------------------------------------------------------------------------------------------
    // Navigation Drawer Methods
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            // Handle the home action
            // No need to start HomeActivity again if already in HomeActivity
        } else if (id == R.id.nav_cart) {
            // Handle the cart action
            Intent cartIntent = new Intent(this, CartActivity.class);
            cartIntent.putExtra("USER_ID", userId); // Pass userId to CartActivity
            startActivity(cartIntent);
        } else if (id == R.id.nav_profile) {
            // Handle the profile action
                        Intent profileIntent = new Intent(this, ProfileActivity.class);
                        profileIntent.putExtra("USER_ID", userId); // Pass userId to ProfileActivity
                        startActivity(profileIntent);
                    } else if (id == R.id.nav_about_us) {
                        // Handle the about us action
                        Intent aboutIntent = new Intent(this, AboutUsActivity.class);
                        aboutIntent.putExtra("USER_ID", userId); // Pass userId to AboutUsActivity
                        startActivity(aboutIntent);
                    } else if (id == R.id.nav_contact_us) {
                        // Handle the contact us action
                        Intent contactIntent = new Intent(this, ContactUsActivity.class);
                        contactIntent.putExtra("USER_ID", userId); // Pass userId to ContactUsActivity
                        startActivity(contactIntent);
                    } else if (id == R.id.nav_faq) {
                        // Handle the contact us action
                        Intent contactIntent = new Intent(this, FaqActivity.class);
                        contactIntent.putExtra("USER_ID", userId); // Pass userId to FaqActivity
                        startActivity(contactIntent);
                    }

                    drawerLayout.closeDrawer(GravityCompat.START);
                    return true;
                }

                @Override
                public void onBackPressed() {
                    if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                        drawerLayout.closeDrawer(GravityCompat.START);
                    } else {
                        super.onBackPressed();
                    }
                }
            }