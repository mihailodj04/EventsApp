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
    private static final int DATABASE_VERSION = 6;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_EVENTS = "events";
    public static final String TABLE_ATTENDANCE = "attendance";
    public static final String TABLE_RATINGS = "ratings";

    public static final String USER_ID = "id";
    public static final String USER_USERNAME = "username";
    public static final String USER_EMAIL = "email";
    public static final String USER_PASSWORD = "lozinka";

    public static final String USER_SERVER_ID = "serverId";
    public static final String USER_IS_ADMIN = "isAdmin";

    public static final String EVENT_ID = "id";
    public static final String EVENT_SERVER_ID = "serverId";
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

    public static final String EVENT_EXCLUSIVE = "isExclusive";
    public static final String EVENT_EXCLUSIVE_UNTIL = "exclusiveUntil";

    public static final String ATTENDANCE_ID = "id";
    public static final String ATTENDANCE_USER_ID = "userId";
    public static final String ATTENDANCE_EVENT_ID = "eventId";
    public static final String ATTENDANCE_STATUS = "prisustvo";

    public static final String STATUS_INTERESTED = "ZAINTERESOVAN";
    public static final String STATUS_ATTENDING = "PRISUSTVUJE";

    public static final String RATING_ID = "id";
    public static final String RATING_USER_ID = "userId";
    public static final String RATING_EVENT_ID = "eventId";
    public static final String RATING_VALUE = "rating";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    private String getEventOrderByDate() {
        return EVENT_PROMOTED + " DESC, " +
                "substr(" + EVENT_DATE_TIME + ", 7, 4) || " +
                "substr(" + EVENT_DATE_TIME + ", 4, 2) || " +
                "substr(" + EVENT_DATE_TIME + ", 1, 2) || " +
                "substr(" + EVENT_DATE_TIME + ", 12, 2) || " +
                "substr(" + EVENT_DATE_TIME + ", 15, 2) DESC";
    }

    private String getEventOrderByDateWithAlias(String alias) {
        return alias + "." + EVENT_PROMOTED + " DESC, " +
                "substr(" + alias + "." + EVENT_DATE_TIME + ", 7, 4) || " +
                "substr(" + alias + "." + EVENT_DATE_TIME + ", 4, 2) || " +
                "substr(" + alias + "." + EVENT_DATE_TIME + ", 1, 2) || " +
                "substr(" + alias + "." + EVENT_DATE_TIME + ", 12, 2) || " +
                "substr(" + alias + "." + EVENT_DATE_TIME + ", 15, 2) DESC";
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable =
                "CREATE TABLE " + TABLE_USERS + " (" +
                        USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        USER_SERVER_ID + " TEXT UNIQUE, " +
                        USER_USERNAME + " TEXT UNIQUE NOT NULL, " +
                        USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                        USER_PASSWORD + " TEXT NOT NULL, " +
                        USER_IS_ADMIN + " INTEGER DEFAULT 0 CHECK(" + USER_IS_ADMIN + " IN (0, 1))" +
                        ");";

        String createEventsTable =
                "CREATE TABLE " + TABLE_EVENTS + " (" +
                        EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        EVENT_SERVER_ID + " TEXT UNIQUE, " +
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
                        EVENT_EXCLUSIVE + " INTEGER DEFAULT 0 CHECK(" + EVENT_EXCLUSIVE + " IN (0, 1)), " +
                        EVENT_EXCLUSIVE_UNTIL + " INTEGER DEFAULT 0, " +
                        "CHECK(" + EVENT_PROMOTED + " = 0 OR " + EVENT_CAPACITY + " > 0), " +
                        "CHECK(" + EVENT_PROMOTED + " = 0 OR " + EVENT_ATTENDING_COUNT + " <= " + EVENT_CAPACITY + ")" +
                        ");";

        String createAttendanceTable =
                "CREATE TABLE " + TABLE_ATTENDANCE + " (" +
                        ATTENDANCE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        ATTENDANCE_USER_ID + " INTEGER NOT NULL, " +
                        ATTENDANCE_EVENT_ID + " INTEGER NOT NULL, " +
                        ATTENDANCE_STATUS + " TEXT NOT NULL CHECK(" +
                        ATTENDANCE_STATUS + " IN ('" + STATUS_INTERESTED + "', '" + STATUS_ATTENDING + "')), " +
                        "FOREIGN KEY(" + ATTENDANCE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + USER_ID + "), " +
                        "FOREIGN KEY(" + ATTENDANCE_EVENT_ID + ") REFERENCES " + TABLE_EVENTS + "(" + EVENT_ID + "), " +
                        "UNIQUE(" + ATTENDANCE_USER_ID + ", " + ATTENDANCE_EVENT_ID + ")" +
                        ");";

        String createRatingsTable =
                "CREATE TABLE " + TABLE_RATINGS + " (" +
                        RATING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        RATING_USER_ID + " INTEGER NOT NULL, " +
                        RATING_EVENT_ID + " INTEGER NOT NULL, " +
                        RATING_VALUE + " INTEGER NOT NULL CHECK(" + RATING_VALUE + " BETWEEN 1 AND 5), " +
                        "FOREIGN KEY(" + RATING_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + USER_ID + "), " +
                        "FOREIGN KEY(" + RATING_EVENT_ID + ") REFERENCES " + TABLE_EVENTS + "(" + EVENT_ID + "), " +
                        "UNIQUE(" + RATING_USER_ID + ", " + RATING_EVENT_ID + ")" +
                        ");";

        db.execSQL(createUsersTable);
        db.execSQL(createEventsTable);
        db.execSQL(createAttendanceTable);
        db.execSQL(createRatingsTable);

        insertDefaultEvents(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RATINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDANCE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void insertDefaultEvents(SQLiteDatabase db) {
        insertEventInternal(db,null, "EXIT Festival",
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

        insertEventInternal(db,null, "Neon Party",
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

        insertEventInternal(db,null, "Balkan Music Fest",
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

        insertEventInternal(db,null, "Beer Fest",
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

        insertEventInternal(db,null, "Hamlet",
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

        insertEventInternal(db,null, "Filharmonija",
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

        insertEventInternal(db,null, "Stand Up Night",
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

        insertEventInternal(db,null, "Art Expo",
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

        insertEventInternal(db,null, "Rock Concert",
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

        insertEventInternal(db,null, "Retro Party",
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

        insertEventInternal(db,null, "Museum Night",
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

        insertEventInternal(db,null, "Jazz Evening",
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

        insertEventInternal(db,null, "Food Festival",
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

        insertEventInternal(db,null, "Comedy Show",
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

        insertEventInternal(db,null, "Tech Exhibition",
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

        insertEventInternal(db,null, "Summer Party",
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

        insertEventInternal(db,null, "Acoustic Night",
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

        insertEventInternal(db,null, "Street Art Expo",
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

    private long insertEventInternal(SQLiteDatabase db, String serverId, String name, String description, String location,
                                     String dateTime, String category, int imageResId, boolean promoted,
                                     int capacity, int attendingCount, double averageRating, int ratingCount) {

        ContentValues values = new ContentValues();
        values.put(EVENT_SERVER_ID, serverId);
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
        values.put(EVENT_EXCLUSIVE, 0);
        values.put(EVENT_EXCLUSIVE_UNTIL, 0);


        return db.insert(TABLE_EVENTS, null, values);
    }

    public long insertEvent(Event event) {
        SQLiteDatabase db = getWritableDatabase();

        return insertEventInternal(
                db,
                event.getServerId(),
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
    public long saveEventFromServer(Event event) {
        SQLiteDatabase db = getWritableDatabase();

        Event existingEvent = getEventByServerId(event.getServerId());

        boolean finalExclusive = event.isExclusive();
        long finalExclusiveUntil = event.getExclusiveUntil();

        if (existingEvent != null && existingEvent.isExclusive()) {
            finalExclusive = true;

            if (finalExclusiveUntil == 0) {
                finalExclusiveUntil = existingEvent.getExclusiveUntil();
            }
        }

        ContentValues values = new ContentValues();
        values.put(EVENT_SERVER_ID, event.getServerId());
        values.put(EVENT_NAME, event.getName());
        values.put(EVENT_DESCRIPTION, event.getDescription());
        values.put(EVENT_LOCATION, event.getLocation());
        values.put(EVENT_DATE_TIME, event.getDateTime());
        values.put(EVENT_CATEGORY, event.getCategory());
        values.put(EVENT_IMAGE_RES_ID, event.getImageResId());
        values.put(EVENT_PROMOTED, event.isPromoted() ? 1 : 0);
        values.put(EVENT_CAPACITY, event.getCapacity());
        values.put(EVENT_ATTENDING_COUNT, event.getAttendingCount());
        values.put(EVENT_AVERAGE_RATING, event.getAverageRating());
        values.put(EVENT_RATING_COUNT, event.getRatingCount());
        values.put(EVENT_EXCLUSIVE, finalExclusive ? 1 : 0);
        values.put(EVENT_EXCLUSIVE_UNTIL, finalExclusiveUntil);

        long insertResult = db.insertWithOnConflict(
                TABLE_EVENTS,
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );

        if (insertResult != -1) {
            return insertResult;
        }

        int updatedRows = db.update(
                TABLE_EVENTS,
                values,
                EVENT_SERVER_ID + " = ?",
                new String[]{event.getServerId()}
        );

        return updatedRows;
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
                getEventOrderByDate()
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
                getEventOrderByDate()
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

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                event = cursorToEvent(cursor);
            }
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

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                event = cursorToEvent(cursor);
            }
            cursor.close();
        }

        return event;
    }
    public Event getEventByServerId(String serverId) {
        if (TextUtils.isEmpty(serverId)) {
            return null;
        }

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_EVENTS,
                null,
                EVENT_SERVER_ID + " = ?",
                new String[]{serverId},
                null,
                null,
                null
        );

        Event event = null;

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                event = cursorToEvent(cursor);
            }
            cursor.close();
        }

        return event;
    }

    public boolean saveAttendanceFromServer(int userId, int eventId, String status) {
        if (userId == -1 || eventId == -1 || TextUtils.isEmpty(status)) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(ATTENDANCE_USER_ID, userId);
        values.put(ATTENDANCE_EVENT_ID, eventId);
        values.put(ATTENDANCE_STATUS, status);

        int updatedRows = db.update(
                TABLE_ATTENDANCE,
                values,
                ATTENDANCE_USER_ID + " = ? AND " + ATTENDANCE_EVENT_ID + " = ?",
                new String[]{String.valueOf(userId), String.valueOf(eventId)}
        );

        if (updatedRows > 0) {
            return true;
        }

        long insertResult = db.insert(TABLE_ATTENDANCE, null, values);

        return insertResult != -1;
    }

    private Event cursorToEvent(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(EVENT_ID));
        String serverId = cursor.getString(cursor.getColumnIndexOrThrow(EVENT_SERVER_ID));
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
        boolean exclusive = cursor.getInt(cursor.getColumnIndexOrThrow(EVENT_EXCLUSIVE)) == 1;
        long exclusiveUntil = cursor.getLong(cursor.getColumnIndexOrThrow(EVENT_EXCLUSIVE_UNTIL));


        return new Event(
                id,
                serverId,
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
                ratingCount,
                exclusive,
                exclusiveUntil
        );
    }

    private String getAttendanceStatus(int userId, int eventId) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_ATTENDANCE,
                new String[]{ATTENDANCE_STATUS},
                ATTENDANCE_USER_ID + " = ? AND " + ATTENDANCE_EVENT_ID + " = ?",
                new String[]{String.valueOf(userId), String.valueOf(eventId)},
                null,
                null,
                null
        );

        String status = null;

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                status = cursor.getString(cursor.getColumnIndexOrThrow(ATTENDANCE_STATUS));
            }
            cursor.close();
        }

        return status;
    }

    public boolean markInterested(int userId, int eventId) {
        if (userId == -1 || eventId == -1) {
            return false;
        }

        String currentStatus = getAttendanceStatus(userId, eventId);

        if (STATUS_INTERESTED.equals(currentStatus) || STATUS_ATTENDING.equals(currentStatus)) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(ATTENDANCE_USER_ID, userId);
        values.put(ATTENDANCE_EVENT_ID, eventId);
        values.put(ATTENDANCE_STATUS, STATUS_INTERESTED);

        long result = db.insert(TABLE_ATTENDANCE, null, values);

        return result != -1;
    }

    public int markAttending(int userId, int eventId) {
        if (userId == -1 || eventId == -1) {
            return -2;
        }

        String currentStatus = getAttendanceStatus(userId, eventId);

        if (STATUS_ATTENDING.equals(currentStatus)) {
            return 0;
        }

        Event event = getEventById(eventId);

        if (event == null) {
            return -2;
        }

        if (event.isPromoted() && event.getFreePlaces() <= 0) {
            return -1;
        }

        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();

        try {
            if (STATUS_INTERESTED.equals(currentStatus)) {
                ContentValues values = new ContentValues();
                values.put(ATTENDANCE_STATUS, STATUS_ATTENDING);

                db.update(
                        TABLE_ATTENDANCE,
                        values,
                        ATTENDANCE_USER_ID + " = ? AND " + ATTENDANCE_EVENT_ID + " = ?",
                        new String[]{String.valueOf(userId), String.valueOf(eventId)}
                );
            } else {
                ContentValues values = new ContentValues();
                values.put(ATTENDANCE_USER_ID, userId);
                values.put(ATTENDANCE_EVENT_ID, eventId);
                values.put(ATTENDANCE_STATUS, STATUS_ATTENDING);

                long insertResult = db.insert(TABLE_ATTENDANCE, null, values);

                if (insertResult == -1) {
                    return -2;
                }
            }

            ContentValues eventValues = new ContentValues();
            eventValues.put(EVENT_ATTENDING_COUNT, event.getAttendingCount() + 1);

            db.update(
                    TABLE_EVENTS,
                    eventValues,
                    EVENT_ID + " = ?",
                    new String[]{String.valueOf(eventId)}
            );

            db.setTransactionSuccessful();
            return 1;

        } finally {
            db.endTransaction();
        }
    }

    public ArrayList<Event> getInterestedEvents(int userId) {
        return getEventsByAttendanceStatus(userId, STATUS_INTERESTED);
    }

    public ArrayList<Event> getAttendingEvents(int userId) {
        return getEventsByAttendanceStatus(userId, STATUS_ATTENDING);
    }

    private ArrayList<Event> getEventsByAttendanceStatus(int userId, String status) {
        ArrayList<Event> events = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String query =
                "SELECT e.* FROM " + TABLE_EVENTS + " e " +
                        "INNER JOIN " + TABLE_ATTENDANCE + " a ON e." + EVENT_ID + " = a." + ATTENDANCE_EVENT_ID + " " +
                        "WHERE a." + ATTENDANCE_USER_ID + " = ? AND a." + ATTENDANCE_STATUS + " = ? " +
                        "ORDER BY " + getEventOrderByDateWithAlias("e");

        Cursor cursor = db.rawQuery(
                query,
                new String[]{String.valueOf(userId), status}
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                events.add(cursorToEvent(cursor));
            }
            cursor.close();
        }

        return events;
    }

    public boolean hasUserRatedEvent(int userId, int eventId) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_RATINGS,
                new String[]{RATING_ID},
                RATING_USER_ID + " = ? AND " + RATING_EVENT_ID + " = ?",
                new String[]{String.valueOf(userId), String.valueOf(eventId)},
                null,
                null,
                null
        );

        boolean hasRated = false;

        if (cursor != null) {
            hasRated = cursor.moveToFirst();
            cursor.close();
        }

        return hasRated;
    }
    public int getUserRatingForEvent(int userId, int eventId) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_RATINGS,
                new String[]{RATING_VALUE},
                RATING_USER_ID + " = ? AND " + RATING_EVENT_ID + " = ?",
                new String[]{String.valueOf(userId), String.valueOf(eventId)},
                null,
                null,
                null
        );

        int rating = 0;

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                rating = cursor.getInt(cursor.getColumnIndexOrThrow(RATING_VALUE));
            }
            cursor.close();
        }

        return rating;
    }
    public boolean saveRatingFromServer(int userId, int eventId, int rating) {
        if (userId == -1 || eventId == -1 || rating < 1 || rating > 5) {
            return false;
        }

        if (hasUserRatedEvent(userId, eventId)) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(RATING_USER_ID, userId);
        values.put(RATING_EVENT_ID, eventId);
        values.put(RATING_VALUE, rating);

        long result = db.insert(TABLE_RATINGS, null, values);

        return result != -1;
    }

    public int rateEvent(int userId, int eventId, int rating) {
        if (userId == -1 || eventId == -1 || rating < 1 || rating > 5) {
            return -1;
        }

        if (hasUserRatedEvent(userId, eventId)) {
            return 0;
        }

        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();

        try {
            ContentValues values = new ContentValues();
            values.put(RATING_USER_ID, userId);
            values.put(RATING_EVENT_ID, eventId);
            values.put(RATING_VALUE, rating);

            long insertResult = db.insert(TABLE_RATINGS, null, values);

            if (insertResult == -1) {
                return -1;
            }

            updateEventRatingData(db, eventId);

            db.setTransactionSuccessful();
            return 1;

        } finally {
            db.endTransaction();
        }
    }

    private void updateEventRatingData(SQLiteDatabase db, int eventId) {
        Cursor cursor = db.rawQuery(
                "SELECT AVG(" + RATING_VALUE + "), COUNT(" + RATING_VALUE + ") " +
                        "FROM " + TABLE_RATINGS +
                        " WHERE " + RATING_EVENT_ID + " = ?",
                new String[]{String.valueOf(eventId)}
        );

        double averageRating = 0;
        int ratingCount = 0;

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                averageRating = cursor.getDouble(0);
                ratingCount = cursor.getInt(1);
            }
            cursor.close();
        }

        ContentValues values = new ContentValues();
        values.put(EVENT_AVERAGE_RATING, averageRating);
        values.put(EVENT_RATING_COUNT, ratingCount);

        db.update(
                TABLE_EVENTS,
                values,
                EVENT_ID + " = ?",
                new String[]{String.valueOf(eventId)}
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
    public boolean registerUserFromServer(String serverId, String username, String email, String password, boolean isAdmin) {
        if (TextUtils.isEmpty(serverId) || TextUtils.isEmpty(username) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        String hashedPassword = PasswordHasher.hashPassword(password);

        ContentValues values = new ContentValues();
        values.put(USER_SERVER_ID, serverId);
        values.put(USER_USERNAME, username);
        values.put(USER_EMAIL, email);
        values.put(USER_PASSWORD, hashedPassword);
        values.put(USER_IS_ADMIN, isAdmin ? 1 : 0);

        long result = db.insertWithOnConflict(
                TABLE_USERS,
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );

        if (result != -1) {
            return true;
        }

        int updatedRows = db.update(
                TABLE_USERS,
                values,
                USER_USERNAME + " = ?",
                new String[]{username}
        );

        return updatedRows > 0;
    }
    public boolean saveUserFromServer(String serverId, String username, String email, String password, boolean isAdmin) {
        if (TextUtils.isEmpty(serverId) || TextUtils.isEmpty(username) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        String hashedPassword = PasswordHasher.hashPassword(password);

        ContentValues values = new ContentValues();
        values.put(USER_SERVER_ID, serverId);
        values.put(USER_USERNAME, username);
        values.put(USER_EMAIL, email);
        values.put(USER_PASSWORD, hashedPassword);
        values.put(USER_IS_ADMIN, isAdmin ? 1 : 0);

        long insertResult = db.insertWithOnConflict(
                TABLE_USERS,
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );

        if (insertResult != -1) {
            return true;
        }

        int updatedRows = db.update(
                TABLE_USERS,
                values,
                USER_USERNAME + " = ?",
                new String[]{username}
        );

        return updatedRows > 0;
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

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                userId = cursor.getInt(cursor.getColumnIndexOrThrow(USER_ID));
            }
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

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                email = cursor.getString(cursor.getColumnIndexOrThrow(USER_EMAIL));
            }
            cursor.close();
        }

        return email;
    }
    public String getUserServerId(String username) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{USER_SERVER_ID},
                USER_USERNAME + " = ?",
                new String[]{username},
                null,
                null,
                null
        );

        String serverId = null;

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                serverId = cursor.getString(cursor.getColumnIndexOrThrow(USER_SERVER_ID));
            }
            cursor.close();
        }

        return serverId;
    }
    public boolean isUserAdmin(String username) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{USER_IS_ADMIN},
                USER_USERNAME + " = ?",
                new String[]{username},
                null,
                null,
                null
        );

        boolean isAdmin = false;

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                isAdmin = cursor.getInt(cursor.getColumnIndexOrThrow(USER_IS_ADMIN)) == 1;
            }
            cursor.close();
        }

        return isAdmin;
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