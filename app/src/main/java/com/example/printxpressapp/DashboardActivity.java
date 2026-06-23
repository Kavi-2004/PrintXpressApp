package com.example.printxpressapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

public class DashboardActivity extends AppCompatActivity {

    private EditText etSearch;
    private MaterialCardView cardBusinessCards, cardTShirts, cardFlyers, cardPosters, btnTrackOrder;
    private TextView tvGreeting, tvCategoryLabel;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Personalized Greeting
        tvGreeting = findViewById(R.id.tvGreeting);
        if (tvGreeting != null) {
            String name = sharedPreferences.getString("name", "User");
            tvGreeting.setText("Hello, " + name + " 👋");
        }

        // Notification Icon
        ImageView ivNotifications = findViewById(R.id.ivNotifications);
        if (ivNotifications != null) {
            ivNotifications.setOnClickListener(v -> {
                startActivity(new Intent(DashboardActivity.this, NotificationsActivity.class));
            });
        }

        // Initialize Views
        btnTrackOrder = findViewById(R.id.btnTrackOrder);
        tvCategoryLabel = findViewById(R.id.tvCategoryLabel);
        cardBusinessCards = findViewById(R.id.cardBusinessCards);
        cardTShirts = findViewById(R.id.cardTShirts);
        cardFlyers = findViewById(R.id.cardFlyers);
        cardPosters = findViewById(R.id.cardPosters);

        // Track Order Navigation
        if (btnTrackOrder != null) {
            btnTrackOrder.setOnClickListener(v -> {
                startActivity(new Intent(DashboardActivity.this, OrderTrackingActivity.class));
            });
        }

        // Search Logic
        etSearch = findViewById(R.id.etSearch);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterProducts(s.toString().toLowerCase());
                }
                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        // Bottom Navigation (Synchronized)
        setupBottomNavigation();

        setupCategoryClicks();
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_dashboard);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_dashboard) return true;
                
                Intent intent;
                if (id == R.id.nav_tracking) intent = new Intent(this, OrderTrackingActivity.class);
                else if (id == R.id.nav_help) intent = new Intent(this, DesignSupportActivity.class);
                else if (id == R.id.nav_profile) intent = new Intent(this, ProfileActivity.class);
                else return false;

                startActivity(intent);
                overridePendingTransition(0, 0);
                finish();
                return true;
            });
        }
    }

    private void filterProducts(String query) {
        if (query.isEmpty()) {
            showAllContent();
            return;
        }
        if (btnTrackOrder != null) btnTrackOrder.setVisibility(View.GONE);
        if (tvCategoryLabel != null) tvCategoryLabel.setText("Search Results");

        if (cardBusinessCards != null) cardBusinessCards.setVisibility("business cards".contains(query) ? View.VISIBLE : View.GONE);
        if (cardTShirts != null) cardTShirts.setVisibility("t-shirts custom".contains(query) ? View.VISIBLE : View.GONE);
        if (cardFlyers != null) cardFlyers.setVisibility("flyers flyers".contains(query) ? View.VISIBLE : View.GONE);
        if (cardPosters != null) cardPosters.setVisibility("posters prints".contains(query) ? View.VISIBLE : View.GONE);
    }

    private void showAllContent() {
        if (btnTrackOrder != null) btnTrackOrder.setVisibility(View.VISIBLE);
        if (tvCategoryLabel != null) tvCategoryLabel.setText("Our Specialities");
        if (cardBusinessCards != null) cardBusinessCards.setVisibility(View.VISIBLE);
        if (cardTShirts != null) cardTShirts.setVisibility(View.VISIBLE);
        if (cardFlyers != null) cardFlyers.setVisibility(View.VISIBLE);
        if (cardPosters != null) cardPosters.setVisibility(View.VISIBLE);
    }

    private void setupCategoryClicks() {
        if (cardBusinessCards != null) cardBusinessCards.setOnClickListener(v -> openDetails("Business Cards", "Rs. 1500"));
        if (cardTShirts != null) cardTShirts.setOnClickListener(v -> openDetails("Custom T-Shirts", "Rs. 2500"));
        if (cardFlyers != null) cardFlyers.setOnClickListener(v -> openDetails("Flyers", "Rs. 1000"));
        if (cardPosters != null) cardPosters.setOnClickListener(v -> openDetails("Posters", "Rs. 1200"));
    }

    private void openDetails(String name, String price) {
        Intent intent = new Intent(DashboardActivity.this, ProductDetailsActivity.class);
        intent.putExtra("product_name", name);
        intent.putExtra("price", price);
        startActivity(intent);
    }
}
