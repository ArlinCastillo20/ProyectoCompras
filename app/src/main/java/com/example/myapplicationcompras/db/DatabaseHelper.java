package com.example.myapplicationcompras.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.myapplicationcompras.models.ShoppingItem;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "shopping_list.db";
    private static final int DATABASE_VERSION = 1;

    // Table name and columns
    public static final String TABLE_SHOPPING = "shopping_items";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_PRODUCT_NAME = "product_name";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_DATE = "date";

    private static final String CREATE_TABLE_SHOPPING =
            "CREATE TABLE " + TABLE_SHOPPING + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_PRODUCT_NAME + " TEXT NOT NULL, " +
            COLUMN_STATUS + " TEXT NOT NULL, " +
            COLUMN_DATE + " INTEGER NOT NULL);";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_SHOPPING);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SHOPPING);
        onCreate(db);
    }

    // Add a new shopping item
    public long addShoppingItem(ShoppingItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PRODUCT_NAME, item.getProductName());
        values.put(COLUMN_STATUS, item.getStatus());
        values.put(COLUMN_DATE, item.getDate());
        long id = db.insert(TABLE_SHOPPING, null, values);
        db.close();
        return id;
    }

    // Get all shopping items
    public List<ShoppingItem> getAllItems() {
        List<ShoppingItem> items = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_SHOPPING;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                ShoppingItem item = new ShoppingItem();
                item.setId(cursor.getLong(cursor.getColumnIndex(COLUMN_ID)));
                item.setProductName(cursor.getString(cursor.getColumnIndex(COLUMN_PRODUCT_NAME)));
                item.setStatus(cursor.getString(cursor.getColumnIndex(COLUMN_STATUS)));
                item.setDate(cursor.getLong(cursor.getColumnIndex(COLUMN_DATE)));
                items.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return items;
    }

    // Get items filtered by status
    public List<ShoppingItem> getItemsByStatus(String status) {
        List<ShoppingItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selectQuery = "SELECT * FROM " + TABLE_SHOPPING + " WHERE " + COLUMN_STATUS + " = ?";
        Cursor cursor = db.rawQuery(selectQuery, new String[]{status});

        if (cursor.moveToFirst()) {
            do {
                ShoppingItem item = new ShoppingItem();
                item.setId(cursor.getLong(cursor.getColumnIndex(COLUMN_ID)));
                item.setProductName(cursor.getString(cursor.getColumnIndex(COLUMN_PRODUCT_NAME)));
                item.setStatus(cursor.getString(cursor.getColumnIndex(COLUMN_STATUS)));
                item.setDate(cursor.getLong(cursor.getColumnIndex(COLUMN_DATE)));
                items.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return items;
    }

    // Get items by date range
    public List<ShoppingItem> getItemsByDateRange(long startDate, long endDate) {
        List<ShoppingItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selectQuery = "SELECT * FROM " + TABLE_SHOPPING +
                           " WHERE " + COLUMN_DATE + " BETWEEN ? AND ?";
        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(startDate), String.valueOf(endDate)});

        if (cursor.moveToFirst()) {
            do {
                ShoppingItem item = new ShoppingItem();
                item.setId(cursor.getLong(cursor.getColumnIndex(COLUMN_ID)));
                item.setProductName(cursor.getString(cursor.getColumnIndex(COLUMN_PRODUCT_NAME)));
                item.setStatus(cursor.getString(cursor.getColumnIndex(COLUMN_STATUS)));
                item.setDate(cursor.getLong(cursor.getColumnIndex(COLUMN_DATE)));
                items.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return items;
    }

    // Update shopping item status
    public int updateItemStatus(long id, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, status);
        return db.update(TABLE_SHOPPING, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    // Delete shopping item
    public void deleteItem(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SHOPPING, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
    }
}
