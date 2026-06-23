package com.example.printxpressapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class ProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 1;
    private TextView tvUserName, tvUserEmail, tvPhone, tvSavedAddress;
    private ImageView ivProfilePic;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "UserPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_profile);

            sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

            // Initialize Views
            tvUserName = findViewById(R.id.tvUserName);
            tvUserEmail = findViewById(R.id.tvUserEmail);
            tvPhone = findViewById(R.id.tvPhone);
            tvSavedAddress = findViewById(R.id.tvSavedAddress);
            ivProfilePic = findViewById(R.id.ivProfilePic);

            // Header Actions
            View ivBack = findViewById(R.id.ivBack);
            if (ivBack != null) ivBack.setOnClickListener(v -> finish());

            View ivEdit = findViewById(R.id.ivEdit);
            if (ivEdit != null) ivEdit.setOnClickListener(v -> showUpdateProfileDialog());

            loadUserData();

            // Profile Picture Logic
            View fabUpload = findViewById(R.id.fabUploadImage);
            if (fabUpload != null) {
                fabUpload.setOnClickListener(v -> {
                    try {
                        Intent gallery = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
                        startActivityForResult(gallery, PICK_IMAGE);
                    } catch (Exception e) {
                        Toast.makeText(this, "Unable to open gallery", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            // Sign Out Logic
            View btnLogout = findViewById(R.id.btnLogout);
            if (btnLogout != null) {
                btnLogout.setOnClickListener(v -> {
                    // Clear current session on sign out
                    sharedPreferences.edit()
                        .putBoolean("isLoggedIn", false)
                        .putString("email", "")
                        .putString("name", "")
                        .apply();
                        
                    Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
            }

            setupBottomNavigation();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Critical error loading profile", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setupBottomNavigation() {
        try {
            BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.nav_profile);
                bottomNav.setOnItemSelectedListener(item -> {
                    int id = item.getItemId();
                    if (id == R.id.nav_profile) return true;
                    
                    Intent intent = null;
                    if (id == R.id.nav_dashboard) intent = new Intent(this, DashboardActivity.class);
                    else if (id == R.id.nav_tracking) intent = new Intent(this, OrderTrackingActivity.class);
                    else if (id == R.id.nav_help) intent = new Intent(this, DesignSupportActivity.class);

                    if (intent != null) {
                        startActivity(intent);
                        overridePendingTransition(0, 0);
                        finish();
                        return true;
                    }
                    return false;
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadUserData() {
        if (sharedPreferences == null) return;

        // Use the logged-in email to fetch user-specific data
        String userEmail = sharedPreferences.getString("email", "default");
        
        // Load data using user-specific keys (prefixed with email)
        String name = sharedPreferences.getString(userEmail + "_name", sharedPreferences.getString("name", "John Doe"));
        String phone = sharedPreferences.getString(userEmail + "_phone", sharedPreferences.getString("phone", "Not Provided"));
        String address = sharedPreferences.getString(userEmail + "_address", sharedPreferences.getString("address", "Set your address"));
        String imageUriString = sharedPreferences.getString("profile_image_" + userEmail, null);

        if (tvUserName != null) tvUserName.setText(name);
        if (tvPhone != null) tvPhone.setText(phone);
        if (tvUserEmail != null) tvUserEmail.setText(userEmail);
        if (tvSavedAddress != null) tvSavedAddress.setText(address);

        if (imageUriString != null && ivProfilePic != null) {
            try {
                ivProfilePic.setImageURI(Uri.parse(imageUriString));
            } catch (Exception e) {
                ivProfilePic.setImageResource(R.drawable.profileicon);
            }
        } else {
            ivProfilePic.setImageResource(R.drawable.profileicon);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == PICK_IMAGE && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null && ivProfilePic != null) {
                try {
                    String userEmail = sharedPreferences.getString("email", "default");
                    
                    // Save image locally with a user-specific name
                    InputStream inputStream = getContentResolver().openInputStream(imageUri);
                    File file = new File(getFilesDir(), "profile_image_" + userEmail + ".jpg");
                    OutputStream outputStream = new FileOutputStream(file);
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = inputStream.read(buffer)) > 0) {
                        outputStream.write(buffer, 0, length);
                    }
                    outputStream.close();
                    inputStream.close();

                    Uri localUri = Uri.fromFile(file);
                    ivProfilePic.setImageURI(localUri);
                    
                    // Store the user-specific URI
                    sharedPreferences.edit().putString("profile_image_" + userEmail, localUri.toString()).apply();
                    Toast.makeText(this, "Profile picture saved!", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void showUpdateProfileDialog() {
        try {
            String userEmail = sharedPreferences.getString("email", "default");
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Update Profile");
            
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_update_profile, null);
            EditText etName = dialogView.findViewById(R.id.etNewName);
            EditText etEmail = dialogView.findViewById(R.id.etNewEmail);
            EditText etPhone = dialogView.findViewById(R.id.etNewPhone);
            EditText etAddress = dialogView.findViewById(R.id.etNewAddress);

            // Populate with user-specific persistent data
            if (etName != null) etName.setText(sharedPreferences.getString(userEmail + "_name", sharedPreferences.getString("name", "")));
            if (etEmail != null) etEmail.setText(userEmail);
            if (etPhone != null) etPhone.setText(sharedPreferences.getString(userEmail + "_phone", sharedPreferences.getString("phone", "")));
            if (etAddress != null) etAddress.setText(sharedPreferences.getString(userEmail + "_address", sharedPreferences.getString("address", "")));

            builder.setView(dialogView);
            builder.setPositiveButton("Save Changes", (dialog, which) -> {
                String name = (etName != null) ? etName.getText().toString().trim() : "";
                String email = (etEmail != null) ? etEmail.getText().toString().trim() : "";
                String phone = (etPhone != null) ? etPhone.getText().toString().trim() : "";
                String address = (etAddress != null) ? etAddress.getText().toString().trim() : "";

                if (!name.isEmpty()) {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    
                    // Update current session keys
                    editor.putString("name", name);
                    editor.putString("email", email);
                    
                    // Update user-specific persistent keys
                    editor.putString(email + "_name", name);
                    editor.putString(email + "_phone", phone);
                    editor.putString(email + "_address", address);
                    
                    editor.apply();
                    loadUserData();
                    Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                }
            });
            builder.setNegativeButton("Cancel", null);
            builder.show();
        } catch (Exception e) {
            Toast.makeText(this, "Error opening editor", Toast.LENGTH_SHORT).show();
        }
    }
}
