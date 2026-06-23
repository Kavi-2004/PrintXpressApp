package com.example.printxpressapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class OrderTrackingActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvOrderId, tvOrderStatus, tvStep1, tvStep2, tvStep3;
    private ImageView ivStep1, ivStep2, ivStep3, ivBack, ivRefresh;
    private View line1, line2;
    private LinearLayout ordersContainer;
    private MaterialButton btnCancelOrder;
    private Handler handler = new Handler();
    private String activeOrderNumber = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_tracking);

        dbHelper = new DatabaseHelper(this);

        // Initialize Views
        tvOrderId = findViewById(R.id.tvOrderId);
        tvOrderStatus = findViewById(R.id.tvOrderStatus);
        ivStep1 = findViewById(R.id.ivStep1);
        ivStep2 = findViewById(R.id.ivStep2);
        ivStep3 = findViewById(R.id.ivStep3);
        tvStep1 = findViewById(R.id.tvStep1);
        tvStep2 = findViewById(R.id.tvStep2);
        tvStep3 = findViewById(R.id.tvStep3);
        line1 = findViewById(R.id.line1);
        line2 = findViewById(R.id.line2);
        ordersContainer = findViewById(R.id.ordersContainer);
        btnCancelOrder = findViewById(R.id.btnCancelOrder);
        ivBack = findViewById(R.id.ivBack);
        ivRefresh = findViewById(R.id.ivRefresh);

        // Header Actions
        if (ivBack != null) ivBack.setOnClickListener(v -> finish());
        if (ivRefresh != null) ivRefresh.setOnClickListener(v -> loadOrders());

        // Setup Bottom Navigation
        setupBottomNavigation();

        // Support Button Logic
        findViewById(R.id.btnNeedHelp).setOnClickListener(v -> {
            startActivity(new Intent(OrderTrackingActivity.this, DesignSupportActivity.class));
        });

        // Cancel Button Logic
        if (btnCancelOrder != null) {
            btnCancelOrder.setOnClickListener(v -> cancelCurrentOrder());
        }

        // Load all orders
        loadOrders();

        // If an order ID was passed, track it
        String intentOrderId = getIntent().getStringExtra("order_id");
        if (intentOrderId != null) {
            startTracking(intentOrderId);
        } else {
            // Default to the first order if available
            Cursor cursor = dbHelper.getAllOrders();
            if (cursor.moveToFirst()) {
                startTracking(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ORDER_NUMBER)));
            }
            cursor.close();
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_tracking);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_tracking) return true;
                
                if (id == R.id.nav_dashboard) {
                    startActivity(new Intent(this, DashboardActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                } else if (id == R.id.nav_help) {
                    startActivity(new Intent(this, DesignSupportActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                }
                return false;
            });
        }
    }

    private void loadOrders() {
        ordersContainer.removeAllViews();
        Cursor cursor = dbHelper.getAllOrders();

        if (cursor.moveToFirst()) {
            do {
                String orderNo = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ORDER_NUMBER));
                String product = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_NAME));
                String price = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRICE));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STATUS));

                addOrderCard(orderNo, product, price, status);
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    private void addOrderCard(String orderNo, String product, String price, String status) {
        View cardView = LayoutInflater.from(this).inflate(R.layout.item_order_compact, ordersContainer, false);
        
        TextView tvNo = cardView.findViewById(R.id.tvOrderNo);
        TextView tvProd = cardView.findViewById(R.id.tvProduct);
        TextView tvPrice = cardView.findViewById(R.id.tvPrice);
        TextView tvStat = cardView.findViewById(R.id.tvStatus);

        tvNo.setText("Order #" + orderNo);
        tvProd.setText(product);
        tvPrice.setText(price);
        tvStat.setText(status);

        if (status.equals("Ready for Pickup")) {
            tvStat.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
        } else if (status.equals("Cancelled")) {
            tvStat.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
        }

        cardView.setOnClickListener(v -> startTracking(orderNo));
        ordersContainer.addView(cardView);
    }

    private void startTracking(String orderNumber) {
        activeOrderNumber = orderNumber;
        tvOrderId.setText("Order #" + orderNumber);
        
        String currentStatus = "Order Confirmed";
        Cursor cursor = dbHelper.getReadableDatabase().query(DatabaseHelper.TABLE_ORDERS, 
                new String[]{DatabaseHelper.COLUMN_STATUS}, 
                DatabaseHelper.COLUMN_ORDER_NUMBER + "=?", 
                new String[]{orderNumber}, null, null, null);
        if (cursor.moveToFirst()) {
            currentStatus = cursor.getString(0);
        }
        cursor.close();

        tvOrderStatus.setText(currentStatus);
        resetTimeline();
        handler.removeCallbacksAndMessages(null);

        if (currentStatus.equals("Cancelled")) {
            btnCancelOrder.setVisibility(View.GONE);
            return;
        }

        // Apply steps based on initial status
        if (currentStatus.equals("Order Confirmed")) {
            btnCancelOrder.setVisibility(View.VISIBLE);
            setActiveStep(ivStep1, null, tvStep1, ContextCompat.getColor(this, R.color.primary_color));

            // 5 Seconds Update: In Production
            handler.postDelayed(() -> {
                if (!activeOrderNumber.equals(orderNumber)) return;
                btnCancelOrder.setVisibility(View.GONE);
                updateStatus("In Production");
                setActiveStep(ivStep2, line1, tvStep2, ContextCompat.getColor(this, R.color.primary_color));
                dbHelper.updateOrderStatus(activeOrderNumber, "In Production");
                loadOrders(); 
            }, 5000);

            // 15 Seconds Update: Quality Check
            handler.postDelayed(() -> {
                if (!activeOrderNumber.equals(orderNumber)) return;
                updateStatus("Quality Check");
                dbHelper.updateOrderStatus(activeOrderNumber, "Quality Check");
                loadOrders();
            }, 15000);

            // 20 Seconds Update: Ready for Pickup
            handler.postDelayed(() -> {
                if (!activeOrderNumber.equals(orderNumber)) return;
                updateStatus("Ready for Pickup");
                setActiveStep(ivStep3, line2, tvStep3, ContextCompat.getColor(this, android.R.color.holo_green_dark));
                dbHelper.updateOrderStatus(activeOrderNumber, "Ready for Pickup");
                loadOrders();
            }, 20000);

        } else if (currentStatus.equals("In Production") || currentStatus.equals("Quality Check")) {
            btnCancelOrder.setVisibility(View.GONE);
            setActiveStep(ivStep1, null, tvStep1, ContextCompat.getColor(this, R.color.primary_color));
            setActiveStep(ivStep2, line1, tvStep2, ContextCompat.getColor(this, R.color.primary_color));
            
            // If already in production, jump to Ready in 5 seconds for demonstration
            handler.postDelayed(() -> {
                if (!activeOrderNumber.equals(orderNumber)) return;
                updateStatus("Ready for Pickup");
                setActiveStep(ivStep3, line2, tvStep3, ContextCompat.getColor(this, android.R.color.holo_green_dark));
                dbHelper.updateOrderStatus(activeOrderNumber, "Ready for Pickup");
                loadOrders();
            }, 5000);

        } else if (currentStatus.equals("Ready for Pickup")) {
            btnCancelOrder.setVisibility(View.GONE);
            int green = ContextCompat.getColor(this, android.R.color.holo_green_dark);
            setActiveStep(ivStep1, null, tvStep1, green);
            setActiveStep(ivStep2, line1, tvStep2, green);
            setActiveStep(ivStep3, line2, tvStep3, green);
        }
    }

    private void cancelCurrentOrder() {
        if (!activeOrderNumber.isEmpty()) {
            handler.removeCallbacksAndMessages(null);
            dbHelper.updateOrderStatus(activeOrderNumber, "Cancelled");
            updateStatus("Cancelled");
            btnCancelOrder.setVisibility(View.GONE);
            resetTimeline();
            loadOrders();
            Toast.makeText(this, "Order " + activeOrderNumber + " cancelled.", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateStatus(String status) {
        tvOrderStatus.setText(status);
    }

    private void setActiveStep(ImageView iv, View line, TextView tv, int color) {
        iv.setBackgroundTintList(ColorStateList.valueOf(color));
        iv.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.white)));
        if (line != null) line.setBackgroundColor(color);
        if (tv != null) {
            tv.setTextColor(color);
            tv.setTypeface(null, Typeface.BOLD);
        }
    }

    private void resetTimeline() {
        int lightGray = ContextCompat.getColor(this, R.color.light_gray);
        int gray = ContextCompat.getColor(this, R.color.gray_text);
        int divider = ContextCompat.getColor(this, R.color.divider);

        ImageView[] ivs = {ivStep1, ivStep2, ivStep3};
        TextView[] tvs = {tvStep1, tvStep2, tvStep3};
        for (int i = 0; i < 3; i++) {
            if (ivs[i] != null) {
                ivs[i].setBackgroundTintList(ColorStateList.valueOf(lightGray));
                ivs[i].setImageTintList(ColorStateList.valueOf(gray));
            }
            if (tvs[i] != null) {
                tvs[i].setTextColor(gray);
                tvs[i].setTypeface(null, Typeface.NORMAL);
            }
        }

        if (line1 != null) line1.setBackgroundColor(divider);
        if (line2 != null) line2.setBackgroundColor(divider);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
