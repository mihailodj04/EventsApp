package mihailo.djurdjevic.eventsApp;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Event {

    private int id;
    private String serverId;
    private String name;
    private String description;
    private String location;
    private String dateTime;
    private String category;
    private int imageResId;
    private boolean promoted;
    private int capacity;
    private int attendingCount;
    private double averageRating;
    private int ratingCount;
    private boolean exclusive;
    private long exclusiveUntil;

    public Event(int id, String serverId, String name, String description, String location, String dateTime,
                 String category, int imageResId, boolean promoted, int capacity,
                 int attendingCount, double averageRating, int ratingCount,
                 boolean exclusive, long exclusiveUntil) {
        this.id = id;
        this.serverId = serverId;
        this.name = name;
        this.description = description;
        this.location = location;
        this.dateTime = dateTime;
        this.category = category;
        this.imageResId = imageResId;
        this.promoted = promoted;
        this.capacity = capacity;
        this.attendingCount = attendingCount;
        this.averageRating = averageRating;
        this.ratingCount = ratingCount;
        this.exclusive = exclusive;
        this.exclusiveUntil = exclusiveUntil;
    }

    public Event(int id, String serverId, String name, String description, String location, String dateTime,
                 String category, int imageResId, boolean promoted, int capacity,
                 int attendingCount, double averageRating, int ratingCount) {
        this(id, serverId, name, description, location, dateTime, category, imageResId,
                promoted, capacity, attendingCount, averageRating, ratingCount, false, 0);
    }

    public Event(int id, String name, String description, String location, String dateTime,
                 String category, int imageResId, boolean promoted, int capacity,
                 int attendingCount, double averageRating, int ratingCount) {
        this(id, null, name, description, location, dateTime, category, imageResId,
                promoted, capacity, attendingCount, averageRating, ratingCount, false, 0);
    }

    public Event(String name, String description, String location, String dateTime,
                 String category, int imageResId, boolean promoted, int capacity,
                 int attendingCount, double averageRating, int ratingCount) {
        this(-1, null, name, description, location, dateTime, category, imageResId,
                promoted, capacity, attendingCount, averageRating, ratingCount, false, 0);
    }

    public Event(String name, String description, String location, String dateTime,
                 String category, int imageResId) {
        this(-1, null, name, description, location, dateTime, category, imageResId,
                false, 0, 0, 0, 0, false, 0);
    }

    public boolean isPast() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

        try {
            Date eventDate = sdf.parse(dateTime);
            Date currentDate = new Date();

            return eventDate != null && eventDate.before(currentDate);
        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void addRating(int rating) {
        averageRating = ((averageRating * ratingCount) + rating) / (ratingCount + 1);
        ratingCount++;
    }

    public int getFreePlaces() {
        return capacity - attendingCount;
    }

    public boolean isExclusiveWindowOpen() {
        return exclusive && exclusiveUntil > System.currentTimeMillis();
    }

    public int getId() {
        return id;
    }

    public String getServerId() {
        return serverId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getDateTime() {
        return dateTime;
    }

    public String getCategory() {
        return category;
    }

    public int getImageResId() {
        return imageResId;
    }

    public boolean isPromoted() {
        return promoted;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getAttendingCount() {
        return attendingCount;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public boolean isExclusive() {
        return exclusive;
    }

    public long getExclusiveUntil() {
        return exclusiveUntil;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setServerId(String serverId) {
        this.serverId = serverId;
    }

    public void setAttendingCount(int attendingCount) {
        this.attendingCount = attendingCount;
    }

    public void setExclusive(boolean exclusive) {
        this.exclusive = exclusive;
    }

    public void setExclusiveUntil(long exclusiveUntil) {
        this.exclusiveUntil = exclusiveUntil;
    }
}