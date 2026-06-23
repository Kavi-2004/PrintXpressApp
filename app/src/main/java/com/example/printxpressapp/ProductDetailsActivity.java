package com.example.printxpressapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

public class ProductDetailsActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 101;
    private int quantity = 100;
    private int basePriceValue = 1500; 
    private int deliveryCharge = 0;
    private boolean isArtworkUploaded = false;
    
    private TextView tvQuantity, tvTotalAmount;
    private ImageView ivUploadedArtwork;
    private MaterialCardView cardArtworkPreview;
    private LinearLayout uploadPrompt;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Setup Bottom Navigation
        setupBottomNavigation();

        // Get data from Dashboard
        String productName = getIntent().getStringExtra("product_name");
        String priceStr = getIntent().getStringExtra("price");
        
        TextView tvName = findViewById(R.id.tvProductName);
        TextView tvPrice = findViewById(R.id.tvProductPrice);
        
        if (productName != null) tvName.setText(productName);
        if (priceStr != null) {
            tvPrice.setText("Starting from " + priceStr);
            try {
                basePriceValue = Integer.parseInt(priceStr.replaceAll("[^0-9]", ""));
            } catch (Exception e) {
                basePriceValue = 1500;
            }
        }

        tvQuantity = findViewById(R.id.tvQuantity);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        ivUploadedArtwork = findViewById(R.id.ivUploadedArtwork);
        cardArtworkPreview = findViewById(R.id.cardArtworkPreview);
        uploadPrompt = findViewById(R.id.uploadPrompt);

        findViewById(R.id.btnPlus).setOnClickListener(v -> {
            quantity += 50;
            updateUI();
        });

        findViewById(R.id.btnMinus).setOnClickListener(v -> {
            if (quantity > 50) {
                quantity -= 50;
                updateUI();
            }
        });

        RadioGroup rgDelivery = findViewById(R.id.rgDelivery);
        if (rgDelivery != null) {
            rgDelivery.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.rbHome) {
                    deliveryCharge = 350;
                } else {
                    deliveryCharge = 0;
                }
                updateUI();
            });
        }

        findViewById(R.id.btnUpload).setOnClickListener(v -> {
            Intent gallery = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
            startActivityForResult(gallery, PICK_IMAGE);
        });

        findViewById(R.id.btnPlaceOrder).setOnClickListener(v -> {
            if (!isArtworkUploaded) {
                Toast.makeText(this, "Please upload your artwork first!", Toast.LENGTH_SHORT).show();
                return;
            }

            int finalTotal = calculateTotal();
            
            new AlertDialog.Builder(this)
                .setTitle("Confirm Order")
                .setMessage("Item: " + (productName != null ? productName : "Product") + "\nQty: " + quantity + "\nTotal: Rs. " + finalTotal)
                .setPositiveButton("Confirm", (dialog, which) -> {
                    String orderId = "PX" + (System.currentTimeMillis() % 100000);
                    
                    // Trigger Order Confirmation Alert (Handled inside insertOrder)
                    dbHelper.insertOrder(orderId, 
                            productName != null ? productName : "Product", 
                            "Order Confirmed", 
                            "Rs. " + finalTotal);

                    // Seasonal Promotions / Bulk Order Alerts
                    if (quantity >= 500) {
                        dbHelper.insertNotification("Bulk Order Reward!", 
                            "You just unlocked a 10% discount coupon for your next bulk order over 500 units!");
                    }
                    
                    if (productName != null && productName.toLowerCase().contains("card")) {
                        dbHelper.insertNotification("Festive Designs Available", 
                            "Check out our new premium gold-foil festive designs for the upcoming holiday season!");
                    }

                    Toast.makeText(this, "Order placed! Check Notifications.", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(ProductDetailsActivity.this, OrderTrackingActivity.class);
                    intent.putExtra("order_id", orderId);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
        });

        updateUI();
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_dashboard) {
                    startActivity(new Intent(this, DashboardActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_tracking) {
                    startActivity(new Intent(this, OrderTrackingActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_help) {
                    startActivity(new Intent(this, DesignSupportActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    finish();
                    return true;
                }
                return false;
            });
        }
    }

    private int calculateTotal() {
        return ((basePriceValue * quantity) / 100) + deliveryCharge;
    }

    private void updateUI() {
        if (tvQuantity != null) tvQuantity.setText(String.valueOf(quantity));
        if (tvTotalAmount != null) tvTotalAmount.setText("Rs. " + calculateTotal());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == PICK_IMAGE && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            if (ivUploadedArtwork != null) {
                ivUploadedArtwork.setImageURI(imageUri);
                isArtworkUploaded = true;
                if (cardArtworkPreview != null) {
                    cardArtworkPreview.setVisibility(View.VISIBLE);
                }
                if (uploadPrompt != null) {
                    uploadPrompt.setVisibility(View.GONE);
                }
                Toast.makeText(this, "Artwork selected!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
