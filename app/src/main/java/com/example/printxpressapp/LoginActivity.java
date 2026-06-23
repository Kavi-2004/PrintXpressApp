package com.example.printxpressapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmailPhone, etPassword;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "UserPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        etEmailPhone = findViewById(R.id.etEmailPhone);
        etPassword = findViewById(R.id.etPassword);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnSubmitLogin).setOnClickListener(v -> {
            String emailPhone = etEmailPhone.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (emailPhone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                if (dbHelper.checkUser(emailPhone, password)) {
                    // Save session
                    String fullName = dbHelper.getUserName(emailPhone);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("email", emailPhone);
                    editor.putString("name", fullName);
                    editor.putBoolean("isLoggedIn", true);
                    editor.apply();

                    Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "Invalid Email/Phone or Password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        findViewById(R.id.tvGoToRegister).setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });
    }
}