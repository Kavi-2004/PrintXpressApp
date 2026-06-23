package com.example.printxpressapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "PrintXpress.db";
    public static final int DATABASE_VERSION = 3; // Incremented version for orders table

    // User Table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_FULL_NAME = "full_name";
    public static final String COLUMN_EMAIL_PHONE = "email_phone";
    public static final String COLUMN_PASSWORD = "password";

    // Notifications Table
    public static final String TABLE_NOTIFICATIONS = "notifications";
    public static final String COLUMN_NOTIF_ID = "notif_id";
    public static final String COLUMN_NOTIF_TITLE = "title";
    public static final String COLUMN_NOTIF_MESSAGE = "message";
    public static final String COLUMN_NOTIF_TIME = "time";

    // Orders Table
    public static final String TABLE_ORDERS = "orders";
    public static final String COLUMN_ORDER_ID_PK = "order_id_pk";
    public static final String COLUMN_ORDER_NUMBER = "order_number";
    public static final String COLUMN_PRODUCT_NAME = "product_name";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_PRICE = "price";
    public static final String COLUMN_TIME = "order_time";

    private static final String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_FULL_NAME + " TEXT, " +
            COLUMN_EMAIL_PHONE + " TEXT UNIQUE, " +
            COLUMN_PASSWORD + " TEXT)";

    private static final String CREATE_NOTIFICATIONS_TABLE = "CREATE TABLE " + TABLE_NOTIFICATIONS + " (" +
            COLUMN_NOTIF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_NOTIF_TITLE + " TEXT, " +
            COLUMN_NOTIF_MESSAGE + " TEXT, " +
            COLUMN_NOTIF_TIME + " DATETIME DEFAULT CURRENT_TIMESTAMP)";

    private static final String CREATE_ORDERS_TABLE = "CREATE TABLE " + TABLE_ORDERS + " (" +
            COLUMN_ORDER_ID_PK + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_ORDER_NUMBER + " TEXT, " +
            COLUMN_PRODUCT_NAME + " TEXT, " +
            COLUMN_STATUS + " TEXT, " +
            COLUMN_PRICE + " TEXT, " +
            COLUMN_TIME + " DATETIME DEFAULT CURRENT_TIMESTAMP)";

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_NOTIFICATIONS_TABLE);
        db.execSQL(CREATE_ORDERS_TABLE);
        
        // Insert a dummy order initially for testing
        db.execSQL("INSERT INTO " + TABLE_ORDERS + " (" + COLUMN_ORDER_NUMBER + ", " + COLUMN_PRODUCT_NAME + ", " + COLUMN_STATUS + ", " + COLUMN_PRICE + ") VALUES ('#PX-99231', 'Premium Business Cards', 'Order Confirmed', 'Rs. 1500')");
        
        // Seasonal promotion alert
        insertNotification(db, "Festive Discount!", "Get 20% off on all bulk orders this Christmas season!");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            db.execSQL(CREATE_ORDERS_TABLE);
        }
    }

    // User methods
    public boolean insertUser(String fullName, String emailPhone, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FULL_NAME, fullName);
        values.put(COLUMN_EMAIL_PHONE, emailPhone);
        values.put(COLUMN_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String emailPhone, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID}, COLUMN_EMAIL_PHONE + "=? AND " + COLUMN_PASSWORD + "=?", new String[]{emailPhone, password}, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public String getUserName(String emailPhone) {
        SQLiteDatabase db = this.getReadableDatabase();
        String name = "";
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_FULL_NAME}, COLUMN_EMAIL_PHONE + "=?", new String[]{emailPhone}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            name = cursor.getString(0);
            cursor.close();
        }
        return name;
    }

    public boolean isEmailPhoneExists(String emailPhone) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID}, COLUMN_EMAIL_PHONE + "=?", new String[]{emailPhone}, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    // Notification methods
    public void insertNotification(String title, String message) {
        SQLiteDatabase db = this.getWritableDatabase();
        insertNotification(db, title, message);
    }
    
    private void insertNotification(SQLiteDatabase db, String title, String message) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTIF_TITLE, title);
        values.put(COLUMN_NOTIF_MESSAGE, message);
        db.insert(TABLE_NOTIFICATIONS, null, values);
    }

    public Cursor getAllNotifications() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NOTIFICATIONS + " ORDER BY " + COLUMN_NOTIF_ID + " DESC", null);
    }
    
    public void deleteAllNotifications() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NOTIFICATIONS, null, null);
    }

    // Order methods
    public void insertOrder(String orderNumber, String productName, String status, String price) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORDER_NUMBER, orderNumber);
        values.put(COLUMN_PRODUCT_NAME, productName);
        values.put(COLUMN_STATUS, status);
        values.put(COLUMN_PRICE, price);
        db.insert(TABLE_ORDERS, null, values);
        
        // Automatically send notification for order confirmation
        insertNotification("Order Confirmed", "Your order " + orderNumber + " for " + productName + " has been placed successfully!");
    }

    public Cursor getAllOrders() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ORDERS + " ORDER BY " + COLUMN_ORDER_ID_PK + " DESC", null);
    }
    
    public void updateOrderStatus(String orderNumber, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, newStatus);
        db.update(TABLE_ORDERS, values, COLUMN_ORDER_NUMBER + "=?", new String[]{orderNumber});
        
        if (newStatus.equalsIgnoreCase("Completed") || newStatus.equalsIgnoreCase("Ready for Pickup")) {
            insertNotification("Order " + newStatus, "Great news! Your order " + orderNumber + " is now " + newStatus.toLowerCase() + ".");
        }
    }
}
