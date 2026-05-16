package mihailo.djurdjevic.eventsApp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.TextUtils;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EventsApp.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_EVENTS = "events";

    public static final String USER_ID = "id";
    public static final String USER_USERNAME = "username";
    public static final String USER_EMAIL = "email";
    public static final String USER_PASSWORD = "lozinka";

    public static final String EVENT_ID = "id";
    public static final String EVENT_NAME = "naziv";
    public static final String EVENT_DESCRIPTION = "opis";
    public static final String EVENT_LOCATION = "lokacija";
    public static final String EVENT_DATE_TIME = "datumVreme";
    public static final String EVENT_CATEGORY = "kategorija";
    public static final String EVENT_IMAGE_RES_ID = "imageResId";
    public static final String EVENT_PROMOTED = "promoted";
    public static final String EVENT_CAPACITY = "kapacitet";
    public static final String EVENT_ATTENDING_COUNT = "brojPrisutnih";
    public static final String EVENT_AVERAGE_RATING = "prosecnaOcena";
    public static final String EVENT_RATING_COUNT = "brojOcena";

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

        String createEventsTable =
                "CREATE TABLE " + TABLE_EVENTS + " (" +
                        EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        EVENT_NAME + " TEXT NOT NULL, " +
                        EVENT_DESCRIPTION + " TEXT, " +
                        EVENT_LOCATION + " TEXT NOT NULL, " +
                        EVENT_DATE_TIME + " TEXT NOT NULL, " +
                        EVENT_CATEGORY + " TEXT NOT NULL, " +
                        EVENT_IMAGE_RES_ID + " INTEGER DEFAULT 0, " +
                        EVENT_PROMOTED + " INTEGER DEFAULT 0 CHECK(" + EVENT_PROMOTED + " IN (0, 1)), " +
                        EVENT_CAPACITY + " INTEGER DEFAULT 0 CHECK(" + EVENT_CAPACITY + " >= 0), " +
                        EVENT_ATTENDING_COUNT + " INTEGER DEFAULT 0 CHECK(" + EVENT_ATTENDING_COUNT + " >= 0), " +
                        EVENT_AVERAGE_RATING + " REAL DEFAULT 0 CHECK(" + EVENT_AVERAGE_RATING + " BETWEEN 0 AND 5), " +
                        EVENT_RATING_COUNT + " INTEGER DEFAULT 0 CHECK(" + EVENT_RATING_COUNT + " >= 0), " +
                        "CHECK(" + EVENT_PROMOTED + " = 0 OR " + EVENT_CAPACITY + " > 0), " +
                        "CHECK(" + EVENT_PROMOTED + " = 0 OR " + EVENT_ATTENDING_COUNT + " <= " + EVENT_CAPACITY + ")" +
                        ");";

        db.execSQL(createUsersTable);
        db.execSQL(createEventsTable);

        insertDefaultEvents(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void insertDefaultEvents(SQLiteDatabase db) {
        insertEventInternal(db, "EXIT Festival",
                "Najveci muzicki festival u regionu sa brojnim domacim i stranim izvodjacima.",
                "Petrovaradin, Novi Sad",
                "15.07.2026 18:00",
                "Festival",
                R.drawable.exit,
                true,
                50000,
                0,
                0,
                0);

        insertEventInternal(db, "Neon Party",
                "Velika nocna zurka sa DJ programom i specijalnim svetlosnim efektima.",
                "Stark Arena, Beograd",
                "10.06.2026 22:00",
                "Party",
                R.drawable.musiclogo,
                true,
                200,
                0,
                0,
                0);

        insertEventInternal(db, "Balkan Music Fest",
                "Specijalni festival popularne muzike sa vise bina.",
                "Usce, Beograd",
                "21.08.2026 17:00",
                "Festival",
                R.drawable.musiclogo,
                true,
                10000,
                0,
                0,
                0);

        insertEventInternal(db, "Beer Fest",
                "Festival piva, muzike i dobre atmosfere.",
                "Usce, Beograd",
                "12.08.2026 16:00",
                "Festival",
                R.drawable.beer,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Hamlet",
                "Pozorisna predstava po cuvenom Sekspirovom delu.",
                "JDP, Beograd",
                "01.03.2025 19:30",
                "Stand-Up & Theater",
                R.drawable.party,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Filharmonija",
                "Koncert klasicne muzike u izvodjenju Beogradske filharmonije.",
                "Kolarac, Beograd",
                "11.06.2026 19:00",
                "Concert",
                R.drawable.party,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Stand Up Night",
                "Vece stand-up komedije sa poznatim komicarima.",
                "Dom omladine, Beograd",
                "20.05.2026 20:00",
                "Stand-Up & Theater",
                R.drawable.standup,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Art Expo",
                "Izlozba savremene umetnosti i fotografije.",
                "Galerija Matice srpske, Novi Sad",
                "05.09.2026 12:00",
                "Exhibition",
                R.drawable.party,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Rock Concert",
                "Koncert domacih rock bendova.",
                "Hala sportova, Pancevo",
                "25.06.2026 21:00",
                "Concert",
                R.drawable.party,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Retro Party",
                "Zurke sa hitovima osamdesetih i devedesetih.",
                "Klub Fest, Zemun",
                "18.05.2026 22:00",
                "Party",
                R.drawable.musiclogo,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Museum Night",
                "Noc muzeja sa specijalnim vodjenim turama.",
                "Narodni muzej, Beograd",
                "02.02.2025 18:00",
                "Exhibition",
                R.drawable.party,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Jazz Evening",
                "Vece jazz muzike u intimnoj atmosferi.",
                "Jazz Basta, Beograd",
                "30.04.2025 20:30",
                "Concert",
                R.drawable.party,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Food Festival",
                "Festival hrane sa domacim i internacionalnim specijalitetima.",
                "Kej, Novi Sad",
                "19.07.2026 13:00",
                "Festival",
                R.drawable.party,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Comedy Show",
                "Pozorisno-komicni program za sve generacije.",
                "Pozoriste na Terazijama, Beograd",
                "28.03.2025 20:00",
                "Stand-Up & Theater",
                R.drawable.standup,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Tech Exhibition",
                "Izlozba novih tehnologija i uredjaja.",
                "Sajam, Beograd",
                "22.09.2026 10:00",
                "Exhibition",
                R.drawable.party,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Summer Party",
                "Letnja zurka na otvorenom.",
                "Ada Ciganlija, Beograd",
                "01.07.2026 21:00",
                "Party",
                R.drawable.party,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Acoustic Night",
                "Akusticni koncert mladih izvodjaca.",
                "KC Grad, Beograd",
                "17.10.2026 20:00",
                "Concert",
                R.drawable.party,
                false,
                0,
                0,
                0,
                0);

        insertEventInternal(db, "Street Art Expo",
                "Izlozba ulicne umetnosti i grafita.",
                "Dorcol Platz, Beograd",
                "14.01.2025 14:00",
                "Exhibition",
                R.drawable.party,
                false,
                0,
                0,
                0,
                0);
    }

    private long insertEventInternal(SQLiteDatabase db, String name, String description, String location,
                                     String dateTime, String category, int imageResId, boolean promoted,
                                     int capacity, int attendingCount, double averageRating, int ratingCount) {

        ContentValues values = new ContentValues();
        values.put(EVENT_NAME, name);
        values.put(EVENT_DESCRIPTION, description);
        values.put(EVENT_LOCATION, location);
        values.put(EVENT_DATE_TIME, dateTime);
        values.put(EVENT_CATEGORY, category);
        values.put(EVENT_IMAGE_RES_ID, imageResId);
        values.put(EVENT_PROMOTED, promoted ? 1 : 0);
        values.put(EVENT_CAPACITY, capacity);
        values.put(EVENT_ATTENDING_COUNT, attendingCount);
        values.put(EVENT_AVERAGE_RATING, averageRating);
        values.put(EVENT_RATING_COUNT, ratingCount);

        return db.insert(TABLE_EVENTS, null, values);
    }

    public long insertEvent(Event event) {
        SQLiteDatabase db = getWritableDatabase();

        return insertEventInternal(
                db,
                event.getName(),
                event.getDescription(),
                event.getLocation(),
                event.getDateTime(),
                event.getCategory(),
                event.getImageResId(),
                event.isPromoted(),
                event.getCapacity(),
                event.getAttendingCount(),
                event.getAverageRating(),
                event.getRatingCount()
        );
    }

    public ArrayList<Event> getAllEvents() {
        ArrayList<Event> events = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_EVENTS,
                null,
                null,
                null,
                null,
                null,
                EVENT_PROMOTED + " DESC, " + EVENT_ID + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                events.add(cursorToEvent(cursor));
            }

            cursor.close();
        }

        return events;
    }

    public ArrayList<Event> getEventsByCategory(String category) {
        ArrayList<Event> events = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_EVENTS,
                null,
                EVENT_CATEGORY + " = ?",
                new String[]{category},
                null,
                null,
                EVENT_PROMOTED + " DESC, " + EVENT_ID + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                events.add(cursorToEvent(cursor));
            }

            cursor.close();
        }

        return events;
    }

    public ArrayList<String> getAllCategories() {
        ArrayList<String> categories = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                true,
                TABLE_EVENTS,
                new String[]{EVENT_CATEGORY},
                null,
                null,
                null,
                null,
                EVENT_CATEGORY + " ASC",
                null
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                categories.add(cursor.getString(cursor.getColumnIndexOrThrow(EVENT_CATEGORY)));
            }

            cursor.close();
        }

        return categories;
    }

    public Event getEventByName(String name) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_EVENTS,
                null,
                EVENT_NAME + " = ?",
                new String[]{name},
                null,
                null,
                null
        );

        Event event = null;

        if (cursor != null && cursor.moveToFirst()) {
            event = cursorToEvent(cursor);
            cursor.close();
        }

        return event;
    }

    public Event getEventById(int eventId) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_EVENTS,
                null,
                EVENT_ID + " = ?",
                new String[]{String.valueOf(eventId)},
                null,
                null,
                null
        );

        Event event = null;

        if (cursor != null && cursor.moveToFirst()) {
            event = cursorToEvent(cursor);
            cursor.close();
        }

        return event;
    }

    private Event cursorToEvent(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(EVENT_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(EVENT_NAME));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(EVENT_DESCRIPTION));
        String location = cursor.getString(cursor.getColumnIndexOrThrow(EVENT_LOCATION));
        String dateTime = cursor.getString(cursor.getColumnIndexOrThrow(EVENT_DATE_TIME));
        String category = cursor.getString(cursor.getColumnIndexOrThrow(EVENT_CATEGORY));
        int imageResId = cursor.getInt(cursor.getColumnIndexOrThrow(EVENT_IMAGE_RES_ID));
        boolean promoted = cursor.getInt(cursor.getColumnIndexOrThrow(EVENT_PROMOTED)) == 1;
        int capacity = cursor.getInt(cursor.getColumnIndexOrThrow(EVENT_CAPACITY));
        int attendingCount = cursor.getInt(cursor.getColumnIndexOrThrow(EVENT_ATTENDING_COUNT));
        double averageRating = cursor.getDouble(cursor.getColumnIndexOrThrow(EVENT_AVERAGE_RATING));
        int ratingCount = cursor.getInt(cursor.getColumnIndexOrThrow(EVENT_RATING_COUNT));

        return new Event(
                id,
                name,
                description,
                location,
                dateTime,
                category,
                imageResId,
                promoted,
                capacity,
                attendingCount,
                averageRating,
                ratingCount
        );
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