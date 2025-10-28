package com.example.shopease;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AboutUsActivity extends AppCompatActivity {

    private ImageView aboutUsLogo;
    private TextView aboutUsAppName, aboutUsTagline, aboutUsStoryTitle, aboutUsStoryContent,
            aboutUsMissionTitle, aboutUsMissionContent, aboutUsValuesTitle, aboutUsValuesContent,
            aboutUsContactTitle, aboutUsContactContent;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_us); // Corrected layout file name

        // Initialize views
        aboutUsLogo = findViewById(R.id.aboutUsLogo);
        aboutUsAppName = findViewById(R.id.aboutUsAppName);
        aboutUsTagline = findViewById(R.id.aboutUsTagline);
        aboutUsStoryTitle = findViewById(R.id.aboutUsStoryTitle);
        aboutUsStoryContent = findViewById(R.id.aboutUsStoryContent);
        aboutUsMissionTitle = findViewById(R.id.aboutUsMissionTitle);
        aboutUsMissionContent = findViewById(R.id.aboutUsMissionContent);
        aboutUsValuesTitle = findViewById(R.id.aboutUsValuesTitle);
        aboutUsValuesContent = findViewById(R.id.aboutUsValuesContent);
        aboutUsContactTitle = findViewById(R.id.aboutUsContactTitle);
        aboutUsContactContent = findViewById(R.id.aboutUsContactContent);
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Set up BottomNavigationView
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                startActivity(new Intent(AboutUsActivity.this, HomeActivity.class));
                return true;
            } else if (itemId == R.id.navigation_cart) {
                startActivity(new Intent(AboutUsActivity.this, CartActivity.class));
                return true;
            } else if (itemId == R.id.navigation_profile) {
                startActivity(new Intent(AboutUsActivity.this, ProfileActivity.class));
                return true;
            } else if (itemId == R.id.navigation_About_us) { // Corrected ID
                // Already in AboutUsActivity, do nothing
                return true;
            }
            return false;
        });
        bottomNavigationView.setSelectedItemId(R.id.navigation_About_us); // Corrected ID



    }
}