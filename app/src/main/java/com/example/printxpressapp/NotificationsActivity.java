package com.example.printxpressapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NotificationsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private LinearLayout notificationContainer;
    private View emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        dbHelper = new DatabaseHelper(this);
        notificationContainer = findViewById(R.id.notificationContainer);
        emptyState = findViewById(R.id.emptyState);

        // Back button logic
        ImageView ivBack = findViewById(R.id.ivBack);
        if (ivBack != null) {
            ivBack.setOnClickListener(v -> finish());
        }

        // Delete all notifications logic with confirmation
        ImageView ivClearAll = findViewById(R.id.ivClearAll);
        if (ivClearAll != null) {
            ivClearAll.setOnClickListener(v -> {
                if (notificationContainer.getChildCount() > 1 || (emptyState != null && emptyState.getVisibility() == View.GONE)) {
                    new AlertDialog.Builder(this)
                            .setTitle("Clear All Notifications")
                            .setMessage("Are you sure you want to delete all notifications?")
                            .setPositiveButton("Delete All", (dialog, which) -> {
                                dbHelper.deleteAllNotifications();
                                loadNotifications();
                                Toast.makeText(this, "All notifications deleted", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                } else {
                    Toast.makeText(this, "No notifications to delete", Toast.LENGTH_SHORT).show();
                }
            });
        }

        setupBottomNavigation();
        loadNotifications();
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_dashboard) {
                    startActivity(new Intent(this, DashboardActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                } else if (id == R.id.nav_tracking) {
                    startActivity(new Intent(this, OrderTrackingActivity.class));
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

    private void loadNotifications() {
        if (notificationContainer == null) return;
        
        notificationContainer.removeAllViews();
        // Keep emptyState view if it exists
        if (emptyState != null) {
            notificationContainer.addView(emptyState);
        }

        Cursor cursor = dbHelper.getAllNotifications();

        if (cursor != null && cursor.getCount() > 0 && cursor.moveToFirst()) {
            if (emptyState != null) emptyState.setVisibility(View.GONE);
            do {
                String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTIF_TITLE));
                String message = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTIF_MESSAGE));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTIF_TIME));

                addNotificationCard(title, message, time);
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            if (emptyState != null) emptyState.setVisibility(View.VISIBLE);
        }
    }

    private void addNotificationCard(String title, String message, String time) {
        View cardView = LayoutInflater.from(this).inflate(R.layout.item_notification, notificationContainer, false);

        TextView tvTitle = cardView.findViewById(R.id.tvNotifTitle);
        TextView tvMessage = cardView.findViewById(R.id.tvNotifMessage);
        TextView tvTime = cardView.findViewById(R.id.tvNotifTime);
        ImageView ivIcon = cardView.findViewById(R.id.ivNotifIcon);

        tvTitle.setText(title);
        tvMessage.setText(message);
        tvTime.setText(time);

        // Icon logic based on notification type
        String lowerTitle = title.toLowerCase();
        if (lowerTitle.contains("placed") || lowerTitle.contains("confirmed")) {
            ivIcon.setImageResource(android.R.drawable.checkbox_on_background);
        } else if (lowerTitle.contains("completed") || lowerTitle.contains("ready")) {
            ivIcon.setImageResource(android.R.drawable.ic_menu_today);
        } else if (lowerTitle.contains("discount") || lowerTitle.contains("festive") || lowerTitle.contains("promotion") || lowerTitle.contains("alert")) {
            ivIcon.setImageResource(android.R.drawable.star_big_on);
        } else if (lowerTitle.contains("cancelled")) {
            ivIcon.setImageResource(android.R.drawable.ic_delete);
        } else {
            ivIcon.setImageResource(android.R.drawable.ic_dialog_info);
        }

        notificationContainer.addView(cardView, 0); // Add at top
    }
}
