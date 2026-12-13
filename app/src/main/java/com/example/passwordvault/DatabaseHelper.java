package com.example.passwordvault;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "vault.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_CREDENTIALS = "credentials";
    private static final String COL_ID = "id";
    private static final String COL_SITE = "site_name";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "encrypted_password";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableSql = "CREATE TABLE " + TABLE_CREDENTIALS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SITE + " TEXT NOT NULL, "
                + COL_USERNAME + " TEXT NOT NULL, "
                + COL_PASSWORD + " TEXT NOT NULL)";
        db.execSQL(createTableSql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CREDENTIALS);
        onCreate(db);
    }

    // CREATE
    public boolean addCredential(Credential credential) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SITE, credential.getSiteName());
        values.put(COL_USERNAME, credential.getUsername());
        values.put(COL_PASSWORD, credential.getEncryptedPassword());

        long rowId = db.insert(TABLE_CREDENTIALS, null, values);
        db.close();
        return rowId != -1;
    }

    // READ
    public List<Credential> getAllCredentials() {
        List<Credential> credentialList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CREDENTIALS, null);
        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
            String site = cursor.getString(cursor.getColumnIndexOrThrow(COL_SITE));
            String user = cursor.getString(cursor.getColumnIndexOrThrow(COL_USERNAME));
            String encPass = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD));

            credentialList.add(new Credential(id, site, user, encPass));
        }

        cursor.close();
        db.close();
        return credentialList;
    }

    // DELETE
    public void deleteCredential(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_CREDENTIALS + " WHERE " + COL_ID + " = ?", new Object[]{id});
        db.close();
    }
}
