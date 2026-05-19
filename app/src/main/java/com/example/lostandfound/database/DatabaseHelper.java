package com.example.lostandfound.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.lostandfound.model.LostItem;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "lostandfound.db";
    private static final int DB_VERSION = 2; // bumped from 1 → 2

    public static final String TABLE = "items";
    public static final String COL_ID = "id";
    public static final String COL_POST_TYPE = "post_type";
    public static final String COL_NAME = "name";
    public static final String COL_PHONE = "phone";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_DATETIME = "date_time";
    public static final String COL_LOCATION = "location";
    public static final String COL_IMAGE_PATH = "image_path";
    public static final String COL_LAT = "latitude";
    public static final String COL_LNG = "longitude";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String create = "CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_POST_TYPE + " TEXT, " +
                COL_NAME + " TEXT, " +
                COL_PHONE + " TEXT, " +
                COL_CATEGORY + " TEXT, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_DATETIME + " TEXT, " +
                COL_LOCATION + " TEXT, " +
                COL_IMAGE_PATH + " TEXT, " +
                COL_LAT + " REAL DEFAULT 0, " +
                COL_LNG + " REAL DEFAULT 0)";
        db.execSQL(create);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_LAT + " REAL DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_LNG + " REAL DEFAULT 0");
        }
    }

    public long insertItem(LostItem item) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_POST_TYPE, item.getPostType());
        cv.put(COL_NAME, item.getName());
        cv.put(COL_PHONE, item.getPhone());
        cv.put(COL_CATEGORY, item.getCategory());
        cv.put(COL_DESCRIPTION, item.getDescription());
        cv.put(COL_DATETIME, item.getDateTime());
        cv.put(COL_LOCATION, item.getLocation());
        cv.put(COL_IMAGE_PATH, item.getImagePath());
        cv.put(COL_LAT, item.getLatitude());
        cv.put(COL_LNG, item.getLongitude());
        long id = db.insert(TABLE, null, cv);
        db.close();
        return id;
    }

    public List<LostItem> getAllItems() {
        List<LostItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, null, null, null, null, COL_ID + " DESC");
        if (c.moveToFirst()) {
            do { list.add(cursorToItem(c)); } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    public List<LostItem> searchItems(String query, String category) {
        List<LostItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String selection = null;
        List<String> args = new ArrayList<>();
        boolean hasQuery = query != null && !query.trim().isEmpty();
        boolean hasCat = category != null && !category.equals("All");
        if (hasQuery && hasCat) {
            selection = "(" + COL_NAME + " LIKE ? OR " + COL_DESCRIPTION + " LIKE ? OR " + COL_LOCATION + " LIKE ?) AND " + COL_CATEGORY + " = ?";
            args.add("%" + query + "%"); args.add("%" + query + "%"); args.add("%" + query + "%"); args.add(category);
        } else if (hasQuery) {
            selection = COL_NAME + " LIKE ? OR " + COL_DESCRIPTION + " LIKE ? OR " + COL_LOCATION + " LIKE ?";
            args.add("%" + query + "%"); args.add("%" + query + "%"); args.add("%" + query + "%");
        } else if (hasCat) {
            selection = COL_CATEGORY + " = ?";
            args.add(category);
        }
        Cursor c = db.query(TABLE, null, selection,
                args.isEmpty() ? null : args.toArray(new String[0]),
                null, null, COL_ID + " DESC");
        if (c.moveToFirst()) {
            do { list.add(cursorToItem(c)); } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    public void deleteItem(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    private LostItem cursorToItem(Cursor c) {
        return new LostItem(
                c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_POST_TYPE)),
                c.getString(c.getColumnIndexOrThrow(COL_NAME)),
                c.getString(c.getColumnIndexOrThrow(COL_PHONE)),
                c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION)),
                c.getString(c.getColumnIndexOrThrow(COL_DATETIME)),
                c.getString(c.getColumnIndexOrThrow(COL_LOCATION)),
                c.getString(c.getColumnIndexOrThrow(COL_IMAGE_PATH)),
                c.getDouble(c.getColumnIndexOrThrow(COL_LAT)),
                c.getDouble(c.getColumnIndexOrThrow(COL_LNG))
        );
    }
}