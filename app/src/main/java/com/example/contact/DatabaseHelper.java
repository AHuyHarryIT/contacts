package com.example.contact;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "contacts.db";
    public static final int DB_VER = 3;

    public static final String TBL = "details";
    public static final String COL_ID = "person_id";
    public static final String COL_NAME = "name";
    public static final String COL_DOB = "dob";
    public static final String COL_EMAIL = "email";
    public static final String COL_AVATAR = "avatar_res";
    public static final String COL_AVATAR_URI = "avatar_uri";

    public DatabaseHelper(Context ctx) {
        super(ctx, DB_NAME, null, DB_VER);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TBL + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_NAME + " TEXT," +
                COL_DOB + " TEXT," +
                COL_EMAIL + " TEXT," +
                COL_AVATAR + " INTEGER DEFAULT 0," +
                COL_AVATAR_URI + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        if (oldV < 2)
            db.execSQL("ALTER TABLE " + TBL + " ADD COLUMN " + COL_AVATAR + " INTEGER DEFAULT 0");
        if (oldV < 3)
            db.execSQL("ALTER TABLE " + TBL + " ADD COLUMN " + COL_AVATAR_URI + " TEXT");
    }

    public long insertPerson(String name, String dob, String email, int avatarRes, String avatarUri) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_DOB, dob);
        cv.put(COL_EMAIL, email);
        cv.put(COL_AVATAR, avatarRes);
        cv.put(COL_AVATAR_URI, avatarUri);
        return db.insert(TBL, null, cv);
    }

    public List<Person> getAllPersons() {
        List<Person> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TBL, null, null, null, null, null, COL_NAME + " ASC");
        int iId = c.getColumnIndexOrThrow(COL_ID);
        int iName = c.getColumnIndexOrThrow(COL_NAME);
        int iDob = c.getColumnIndexOrThrow(COL_DOB);
        int iEmail = c.getColumnIndexOrThrow(COL_EMAIL);
        int iAvatar = c.getColumnIndexOrThrow(COL_AVATAR);
        int iAvatarUri = c.getColumnIndexOrThrow(COL_AVATAR_URI);
        while (c.moveToNext()) {
            list.add(new Person(
                    c.getLong(iId),
                    c.getString(iName),
                    c.getString(iDob),
                    c.getString(iEmail),
                    c.getInt(iAvatar),
                    c.getString(iAvatarUri)
            ));
        }
        c.close();
        return list;
    }
}