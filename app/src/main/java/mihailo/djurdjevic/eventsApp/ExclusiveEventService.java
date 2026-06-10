package mihailo.djurdjevic.eventsApp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ExclusiveEventService extends Service {

    public static final long TEST_EVENT_INTERVAL_MS = 5 * 60 * 1000;
    public static final long TEST_REGISTRATION_WINDOW_MS = 1 * 60 * 1000;

    private static final String CHANNEL_ID = "exclusive_events_channel";
    private static final int EXCLUSIVE_NOTIFICATION_ID = 2001;
    private static final int CLOSED_NOTIFICATION_ID = 2002;

    private final IBinder binder = new ExclusiveEventBinder();

    private DatabaseHelper databaseHelper;
    private Thread serviceThread;
    private boolean running = false;

    private int userId = -1;
    private String serverUserId;
    private String username;
    private String email;
    private boolean isAdmin;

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

        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        readUserDataFromIntent(intent);
        startExclusiveEventLoop();

        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        readUserDataFromIntent(intent);
        startExclusiveEventLoop();

        return binder;
    }

    @Override
    public void onDestroy() {
        running = false;

        if (serviceThread != null) {
            serviceThread.interrupt();
        }

        super.onDestroy();
    }

    private void readUserDataFromIntent(Intent intent) {
        if (intent == null) {
            return;
        }

        userId = intent.getIntExtra("userId", userId);
        serverUserId = intent.getStringExtra("serverUserId");
        username = intent.getStringExtra("username");
        email = intent.getStringExtra("email");
        isAdmin = intent.getBooleanExtra("isAdmin", isAdmin);
    }

    private void startExclusiveEventLoop() {
        if (serviceThread != null && serviceThread.isAlive()) {
            return;
        }

        running = true;

        serviceThread = new Thread(() -> {
            while (running) {
                try {
                    handleExclusiveEventState();
                } catch (InterruptedException e) {
                    running = false;
                } catch (Exception e) {
                    e.printStackTrace();

                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException interruptedException) {
                        running = false;
                    }
                }
            }
        });

        serviceThread.start();
    }

    private void handleExclusiveEventState() throws Exception {
        long now = System.currentTimeMillis();

        int savedLocalId = ExclusiveEventPrefs.getLocalId(this);
        String savedServerId = ExclusiveEventPrefs.getServerId(this);
        long savedExpiresAt = ExclusiveEventPrefs.getExpiresAt(this);
        long nextEventAt = ExclusiveEventPrefs.getNextEventAt(this);
        boolean closedNotificationSent = ExclusiveEventPrefs.isClosedNotificationSent(this);

        if (savedLocalId != -1 && savedExpiresAt > now) {
            Event activeEvent = databaseHelper.getEventById(savedLocalId);

            if (activeEvent != null) {
                currentExclusiveEventName = activeEvent.getName();
                currentExclusiveServerId = activeEvent.getServerId();
                currentExclusiveExpiresAt = savedExpiresAt;

                startNotificationCountdown(activeEvent, savedLocalId, savedExpiresAt);
                return;
            }
        }

        if (savedLocalId != -1 && savedExpiresAt > 0 && savedExpiresAt <= now) {
            if (!closedNotificationSent) {
                showRegistrationClosedNotification();
                ExclusiveEventPrefs.setClosedNotificationSent(this, true);
            }

            if (nextEventAt > now) {
                sleepUntil(nextEventAt);
                return;
            }
        }

        if (nextEventAt > now) {
            sleepUntil(nextEventAt);
            return;
        }

        createExclusiveEvent();
    }

    private void createExclusiveEvent() throws Exception {
        long now = System.currentTimeMillis();
        long expiresAt = now + TEST_REGISTRATION_WINDOW_MS;
        long nextEventAt = now + TEST_EVENT_INTERVAL_MS;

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

        ExclusiveEventPrefs.saveNextEventAt(this, nextEventAt);
        ExclusiveEventPrefs.setClosedNotificationSent(this, false);

        currentExclusiveEventName = exclusiveEvent.getName();
        currentExclusiveServerId = exclusiveEvent.getServerId();
        currentExclusiveExpiresAt = expiresAt;

        startNotificationCountdown(exclusiveEvent, localId, expiresAt);
    }

    private void startNotificationCountdown(Event event, int localEventId, long expiresAt) throws InterruptedException {
        while (running && System.currentTimeMillis() < expiresAt) {
            long remainingMs = expiresAt - System.currentTimeMillis();
            long remainingSeconds = Math.max(0, remainingMs / 1000);

            showExclusiveEventNotification(event, localEventId, remainingSeconds);

            Thread.sleep(1000);
        }

        if (running && !ExclusiveEventPrefs.isClosedNotificationSent(this)) {
            showRegistrationClosedNotification();
            ExclusiveEventPrefs.setClosedNotificationSent(this, true);
        }
    }

    private void sleepUntil(long targetTime) throws InterruptedException {
        while (running && System.currentTimeMillis() < targetTime) {
            long remainingMs = targetTime - System.currentTimeMillis();
            long sleepTime = Math.min(remainingMs, 1000);
            Thread.sleep(sleepTime);
        }
    }

    private void showExclusiveEventNotification(Event event, int localEventId, long remainingSeconds) {
        Intent intent = new Intent(this, EventDetailsActivity.class);
        intent.putExtra("eventId", localEventId);
        intent.putExtra("serverEventId", event.getServerId());
        intent.putExtra("eventName", event.getName());
        intent.putExtra("userId", userId);
        intent.putExtra("serverUserId", serverUserId);
        intent.putExtra("username", username);
        intent.putExtra("email", email);
        intent.putExtra("isAdmin", isAdmin);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Novi ekskluzivni dogadjaj")
                .setContentText(event.getName() + " - jos " + remainingSeconds + " sekundi za prijavu.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setOnlyAlertOnce(true)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (notificationManager != null) {
            notificationManager.notify(EXCLUSIVE_NOTIFICATION_ID, builder.build());
        }
    }

    private void showRegistrationClosedNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Prozor za prijavu je zatvoren")
                .setContentText("Sledeca prilika za ekskluzivni dogadjaj je za 5 minuta.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (notificationManager != null) {
            notificationManager.notify(CLOSED_NOTIFICATION_ID, builder.build());
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Ekskluzivni dogadjaji",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Notifikacije za nove ekskluzivne dogadjaje");

            NotificationManager notificationManager = getSystemService(NotificationManager.class);

            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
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