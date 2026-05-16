package mihailo.djurdjevic.eventsApp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.TextUtils;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EventsApp.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_USERS = "users";

    public static final String USER_ID = "id";
    public static final String USER_USERNAME = "username";
    public static final String USER_EMAIL = "email";
    public static final String USER_PASSWORD = "lozinka";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);

        // Ovo je potrebno da bi SQLite proveravao strane ključeve.
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable =
                "CREATE TABLE " + TABLE_USERS + " (" +
                        USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        USER_USERNAME + " TEXT UNIQUE NOT NULL, " +
                        USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                        USER_PASSWORD + " TEXT NOT NULL" +
                        ");";

        db.execSQL(createUsersTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    public boolean registerUser(String username, String email, String password) {
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        String hashedPassword = PasswordHasher.hashPassword(password);

        ContentValues values = new ContentValues();
        values.put(USER_USERNAME, username);
        values.put(USER_EMAIL, email);
        values.put(USER_PASSWORD, hashedPassword);

        long result = db.insert(TABLE_USERS, null, values);

        return result != -1;
    }

    public boolean loginUser(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{USER_PASSWORD},
                USER_USERNAME + " = ?",
                new String[]{username},
                null,
                null,
                null
        );

        if (cursor == null || !cursor.moveToFirst()) {
            if (cursor != null) {
                cursor.close();
            }
            return false;
        }

        String storedHashedPassword = cursor.getString(cursor.getColumnIndexOrThrow(USER_PASSWORD));
        cursor.close();

        return PasswordHasher.verifyPassword(password, storedHashedPassword);
    }

    public int getUserId(String username) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{USER_ID},
                USER_USERNAME + " = ?",
                new String[]{username},
                null,
                null,
                null
        );

        int userId = -1;

        if (cursor != null && cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(USER_ID));
            cursor.close();
        }

        return userId;
    }

    public String getUserEmail(String username) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{USER_EMAIL},
                USER_USERNAME + " = ?",
                new String[]{username},
                null,
                null,
                null
        );

        String email = "";

        if (cursor != null && cursor.moveToFirst()) {
            email = cursor.getString(cursor.getColumnIndexOrThrow(USER_EMAIL));
            cursor.close();
        }

        return email;
    }

    public boolean changePassword(String username, String currentPassword, String newPassword) {
        if (!loginUser(username, currentPassword)) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        String newHashedPassword = PasswordHasher.hashPassword(newPassword);

        ContentValues values = new ContentValues();
        values.put(USER_PASSWORD, newHashedPassword);

        int updatedRows = db.update(
                TABLE_USERS,
                values,
                USER_USERNAME + " = ?",
                new String[]{username}
        );

        return updatedRows > 0;
    }
}