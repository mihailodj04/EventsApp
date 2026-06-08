package mihailo.djurdjevic.eventsApp;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ExclusiveEventService extends Service {

    public static final long TEST_EVENT_INTERVAL_MS = 60 * 1000;
    public static final long TEST_REGISTRATION_WINDOW_MS = 30 * 1000;

    private final IBinder binder = new ExclusiveEventBinder();

    private DatabaseHelper databaseHelper;
    private Thread serviceThread;
    private boolean running = false;

    private String currentExclusiveEventName = "";
    private String currentExclusiveServerId = "";
    private long currentExclusiveExpiresAt = 0;

    public class ExclusiveEventBinder extends Binder {
        public ExclusiveEventService getService() {
            return ExclusiveEventService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        databaseHelper = new DatabaseHelper(this);
        running = true;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startExclusiveEventLoop();
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        startExclusiveEventLoop();
        return binder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        running = false;

        if (serviceThread != null) {
            serviceThread.interrupt();
        }

        super.onDestroy();
    }

    private void startExclusiveEventLoop() {
        if (serviceThread != null && serviceThread.isAlive()) {
            return;
        }

        serviceThread = new Thread(() -> {
            while (running) {
                try {
                    createExclusiveEvent();

                    Thread.sleep(TEST_EVENT_INTERVAL_MS);

                } catch (InterruptedException e) {
                    running = false;
                } catch (Exception e) {
                    e.printStackTrace();

                    try {
                        Thread.sleep(TEST_EVENT_INTERVAL_MS);
                    } catch (InterruptedException interruptedException) {
                        running = false;
                    }
                }
            }
        });

        serviceThread.start();
    }

    private void createExclusiveEvent() throws Exception {
        long now = System.currentTimeMillis();
        long expiresAt = now + TEST_REGISTRATION_WINDOW_MS;

        String timestamp = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())
                .format(new Date(now));

        String eventTime = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                .format(new Date(now + 24 * 60 * 60 * 1000));

        String eventName = "Exclusive Event " + timestamp;

        JSONObject requestBody = new JSONObject();
        requestBody.put("name", eventName);
        requestBody.put("description", "Ekskluzivni dogadjaj kreiran automatski iz servisa.");
        requestBody.put("location", "Online");
        requestBody.put("eventTime", eventTime);
        requestBody.put("category", "Concert");
        requestBody.put("promoted", true);
        requestBody.put("capacity", 20);

        JSONObject response = ApiClient.postJson("/events", requestBody);

        Event exclusiveEvent = new Event(
                -1,
                response.getString("_id"),
                response.getString("name"),
                response.optString("description", ""),
                response.getString("location"),
                response.getString("eventTime"),
                response.getString("category"),
                R.drawable.ic_launcher_foreground,
                response.optBoolean("promoted", false),
                response.optInt("capacity", 0),
                response.optInt("numberOfAttendees", 0),
                response.optDouble("avgRating", 0),
                response.optInt("numberOfRatings", 0),
                true,
                expiresAt
        );

        databaseHelper.saveEventFromServer(exclusiveEvent);

        Event localEvent = databaseHelper.getEventByServerId(exclusiveEvent.getServerId());

        int localId = -1;

        if (localEvent != null) {
            localId = localEvent.getId();
        }

        ExclusiveEventPrefs.saveExclusiveEvent(
                this,
                exclusiveEvent.getServerId(),
                localId,
                expiresAt
        );

        currentExclusiveEventName = exclusiveEvent.getName();
        currentExclusiveServerId = exclusiveEvent.getServerId();
        currentExclusiveExpiresAt = expiresAt;
    }

    public String getCurrentExclusiveEventName() {
        return currentExclusiveEventName;
    }

    public String getCurrentExclusiveServerId() {
        return currentExclusiveServerId;
    }

    public long getCurrentExclusiveExpiresAt() {
        return currentExclusiveExpiresAt;
    }

    public long getRemainingSeconds() {
        long remainingMs = currentExclusiveExpiresAt - System.currentTimeMillis();

        if (remainingMs <= 0) {
            return 0;
        }

        return remainingMs / 1000;
    }
}