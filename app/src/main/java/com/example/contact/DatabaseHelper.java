package com.example.contact;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "contacts.db";
    public static final int DB_VER = 2;

    public static final String TABLE_NAME = "details";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_DOB = "dob";
    public static final String COL_EMAIL = "email";
    public static final String COL_AVATAR_URI = "avatar_uri";

    public DatabaseHelper(Context ctx) {
        super(ctx, DB_NAME, null, DB_VER);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_NAME + " TEXT," +
                COL_DOB + " TEXT," +
                COL_EMAIL + " TEXT," +
                COL_AVATAR_URI + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        Log.w(getClass().getSimpleName(),
                TABLE_NAME + " table updated to version " + newV + " - old data lost");
        onCreate(db);
    }

    public void insertContact(String name, String dob, String email, String avatarUri) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues rowValues = new ContentValues();
        rowValues.put(COL_NAME, name);
        rowValues.put(COL_DOB, dob);
        rowValues.put(COL_EMAIL, email);
        rowValues.put(COL_AVATAR_URI, avatarUri);
        db.insertOrThrow(TABLE_NAME, null, rowValues);
    }

    public List<Contact> getAllContacts() {
        List<Contact> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.query(
                TABLE_NAME,
                new String[]{COL_ID, COL_NAME, COL_DOB, COL_EMAIL, COL_AVATAR_URI},
                null, null, null, null,
                COL_NAME + " ASC"
        );

        int iId = c.getColumnIndexOrThrow(COL_ID);
        int iName = c.getColumnIndexOrThrow(COL_NAME);
        int iDob = c.getColumnIndexOrThrow(COL_DOB);
        int iEmail = c.getColumnIndexOrThrow(COL_EMAIL);
        int iAvatarUri = c.getColumnIndexOrThrow(COL_AVATAR_URI);

        while (c.moveToNext()) {
            list.add(new Contact(
                    c.getLong(iId),
                    c.getString(iName),
                    c.getString(iDob),
                    c.getString(iEmail),
                    c.getString(iAvatarUri)
            ));
        }
        c.close();
        return list;
    }

    public void updateContact(long id, String name, String dob, String email, String avatarUri) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_DOB, dob);
        values.put(COL_EMAIL, email);
        values.put(COL_AVATAR_URI, avatarUri);
        db.update(TABLE_NAME, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void deleteContact(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_NAME, COL_ID + "=?", new String[]{String.valueOf(id)});
    }
}