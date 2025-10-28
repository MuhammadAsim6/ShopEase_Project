package com.example.shopease;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FaqActivity extends AppCompatActivity {

    private RecyclerView faqRecyclerView;
    private FaqAdapter faqAdapter;
    private List<FaqItem> faqItemList;
    private EditText searchBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faq);

        faqRecyclerView = findViewById(R.id.faqRecyclerView);
        searchBar = findViewById(R.id.searchBar);
        faqRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        faqItemList = generateFaqItems();
        faqAdapter = new FaqAdapter(faqItemList);
        faqRecyclerView.setAdapter(faqAdapter);

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterFaqItems(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private List<FaqItem> generateFaqItems() {
        List<FaqItem> items = new ArrayList<>();
        items.add(new FaqItem("What is Shopease?", "Shopease is a mobile app that allows you to browse and purchase a wide variety of products online."));
        items.add(new FaqItem("How do I create an account?", "You can create an account by clicking on the 'Sign Up' button and filling in the required information."));
        items.add(new FaqItem("How do I place an order?", "To place an order, simply add the desired items to your cart and proceed to checkout."));
        items.add(new FaqItem("What payment methods do you accept?", "We accept major credit cards, debit cards, and PayPal."));
        items.add(new FaqItem("How can I track my order?", "You can track your order by going to the 'My Orders' section in your account."));
        items.add(new FaqItem("What is your return policy?", "We offer a 30-day return policy for most items. Please check the product page for specific return details."));
        items.add(new FaqItem("How do I contact customer support?", "You can contact our customer support team via email, phone, or through the 'Contact Us' page in the app."));
        items.add(new FaqItem("Is my payment information secure?", "Yes, we use industry-standard encryption to protect your payment information."));
        items.add(new FaqItem("Can I cancel my order?", "You can cancel your order within 24 hours of placing it. Please contact customer support for assistance."));
        items.add(new FaqItem("How long does shipping take?", "Shipping times vary depending on your location and the shipping method selected. You can find estimated delivery times on the product page."));
        items.add(new FaqItem("Do you offer international shipping?", "Yes, we offer international shipping to many countries. Please check our shipping policy for more details."));
        items.add(new FaqItem("How do I change my password?", "You can change your password by going to the 'Profile' section in your account settings."));
        items.add(new FaqItem("What should I do if I receive a damaged item?", "If you receive a damaged item, please contact customer support immediately with photos of the damage."));
        items.add(new FaqItem("How do I redeem a coupon code?", "You can redeem a coupon code during the checkout process."));
        items.add(new FaqItem("Can I save items to a wishlist?", "Yes, you can save items to a wishlist by clicking the heart icon on the product page."));
        return items;
    }

    private void filterFaqItems(String query) {
        List<FaqItem> filteredList = new ArrayList<>();
        for (FaqItem item : faqItemList) {
            if (item.getQuestion().toLowerCase(Locale.getDefault()).contains(query.toLowerCase(Locale.getDefault())) ||
                    item.getAnswer().toLowerCase(Locale.getDefault()).contains(query.toLowerCase(Locale.getDefault()))) {
                filteredList.add(item);
            }
        }
        faqAdapter.setFaqItems(filteredList);
    }
}