package com.example.nextgig.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class FavoriteDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "nextgig_favorites.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_FAVORITES = "favorites";
    private static final String COLUMN_EVENT_ID = "event_id";
    private static final String COLUMN_CREATED_AT = "created_at";

    private static FavoriteDatabaseHelper instance;

    public static synchronized FavoriteDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new FavoriteDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private FavoriteDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_FAVORITES + " (" +
                COLUMN_EVENT_ID + " TEXT PRIMARY KEY, " +
                COLUMN_CREATED_AT + " INTEGER)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        onCreate(db);
    }

    public synchronized void addFavorite(String eventId) {
        if (eventId == null) return;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EVENT_ID, eventId);
        values.put(COLUMN_CREATED_AT, System.currentTimeMillis());
        db.insertWithOnConflict(TABLE_FAVORITES, null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public synchronized void removeFavorite(String eventId) {
        if (eventId == null) return;
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FAVORITES, COLUMN_EVENT_ID + " = ?", new String[]{eventId});
    }

    public synchronized boolean isFavorite(String eventId) {
        if (eventId == null) return false;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_FAVORITES,
                new String[]{COLUMN_EVENT_ID},
                COLUMN_EVENT_ID + " = ?",
                new String[]{eventId},
                null, null, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    public synchronized List<String> getAllFavoriteEventIds() {
        List<String> favoriteIds = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_FAVORITES,
                new String[]{COLUMN_EVENT_ID},
                null, null, null, null,
                COLUMN_CREATED_AT + " DESC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String eventId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_ID));
                favoriteIds.add(eventId);
            }
            cursor.close();
        }
        return favoriteIds;
    }
}
