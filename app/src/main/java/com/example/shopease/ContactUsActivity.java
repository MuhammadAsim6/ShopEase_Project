package com.example.shopease;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ContactUsActivity extends AppCompatActivity {

    private TextView emailTextView;
    private TextView phoneTextView;
    private TextView websiteTextView;
    private TextView addressTextView;
    private TextView socialMediaTextView;
    private EditText messageEditText;
    private Button sendMessageButton;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us);

        // Initialize views
        emailTextView = findViewById(R.id.emailTextView);
        phoneTextView = findViewById(R.id.phoneTextView);
        websiteTextView = findViewById(R.id.websiteTextView);
        addressTextView = findViewById(R.id.addressTextView);
        socialMediaTextView = findViewById(R.id.socialMediaTextView);
        messageEditText = findViewById(R.id.messageEditText);
        sendMessageButton = findViewById(R.id.sendMessageButton);

        // Set contact information (replace with your actual information)
        emailTextView.setText(R.string.your_email);
        phoneTextView.setText(R.string.your_phone);
        websiteTextView.setText(R.string.your_website);
        addressTextView.setText(R.string.your_address);
        socialMediaTextView.setText(R.string.your_address);

        // Set click listeners for contact methods
        emailTextView.setOnClickListener(view -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:" + getString(R.string.your_email)));
            startActivity(Intent.createChooser(emailIntent, "Send email"));
        });

        phoneTextView.setOnClickListener(view -> {
            Intent phoneIntent = new Intent(Intent.ACTION_DIAL);
            phoneIntent.setData(Uri.parse("tel:" + getString(R.string.your_phone)));
            startActivity(phoneIntent);
        });

        websiteTextView.setOnClickListener(view -> {
            Intent websiteIntent = new Intent(Intent.ACTION_VIEW);
            websiteIntent.setData(Uri.parse(getString(R.string.your_website)));
            startActivity(websiteIntent);
        });

        // Set click listener for send message button
        sendMessageButton.setOnClickListener(view -> {
            String message = messageEditText.getText().toString();
            if (!message.isEmpty()) {
                // Here you would typically send the message to your server or email
                // For this example, we'll just show a toast
                Toast.makeText(this, "Message sent!", Toast.LENGTH_SHORT).show();
                messageEditText.setText(""); // Clear the message field
            } else {
                Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            }
        });
    }
}