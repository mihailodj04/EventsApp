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

    public static final long TEST_EVENT_INTERVAL_MS = 5 * 60 * 1000;
    public static final long TEST_REGISTRATION_WINDOW_MS = 1 * 60 * 1000;

    private final IBinder binder = new ExclusiveEventBinder();

    private DatabaseHelper databaseHelper;
    private ExclusiveEventNotificationHelper notificationHelper;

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
        notificationHelper = new ExclusiveEventNotificationHelper(this);

        notificationHelper.createNotificationChannel();

        running = true;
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

        String newServerUserId = intent.getStringExtra("serverUserId");
        String newUsername = intent.getStringExtra("username");
        String newEmail = intent.getStringExtra("email");

        if (newServerUserId != null) {
            serverUserId = newServerUserId;
        }

        if (newUsername != null) {
            username = newUsername;
        }

        if (newEmail != null) {
            email = newEmail;
        }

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
        long savedExpiresAt = ExclusiveEventPrefs.getExpiresAt(this);
        long nextEventAt = ExclusiveEventPrefs.getNextEventAt(this);
        boolean closedNotificationSent = ExclusiveEventPrefs.isClosedNotificationSent(this);

        if (savedLocalId != -1 && savedExpiresAt > now) {
            continueActiveExclusiveEvent(savedLocalId, savedExpiresAt);
            return;
        }

        if (savedLocalId != -1 && savedExpiresAt > 0 && savedExpiresAt <= now) {
            handleExpiredExclusiveEvent(closedNotificationSent);

            if (nextEventAt > now) {
                sleepUntil(nextEventAt);
                return;
            }

            createExclusiveEvent();
            return;
        }

        if (nextEventAt > now) {
            sleepUntil(nextEventAt);
            return;
        }

        createExclusiveEvent();
    }

    private void continueActiveExclusiveEvent(int savedLocalId, long savedExpiresAt) throws InterruptedException {
        Event activeEvent = databaseHelper.getEventById(savedLocalId);

        if (activeEvent == null) {
            return;
        }

        activeEvent.setExclusive(true);
        activeEvent.setExclusiveUntil(savedExpiresAt);

        setCurrentExclusiveEvent(activeEvent, savedExpiresAt);

        startNotificationCountdown(activeEvent, savedLocalId, savedExpiresAt);
    }

    private void handleExpiredExclusiveEvent(boolean closedNotificationSent) {
        if (!closedNotificationSent) {
            notificationHelper.showRegistrationClosedNotification();
            ExclusiveEventPrefs.setClosedNotificationSent(this, true);
        }
    }

    private void createExclusiveEvent() throws Exception {
        long now = System.currentTimeMillis();
        long expiresAt = now + TEST_REGISTRATION_WINDOW_MS;
        long nextEventAt = now + TEST_EVENT_INTERVAL_MS;

        String timestamp = formatTimestamp(now);
        String eventTime = formatEventTime(now);

        String eventName = "Exclusive Event " + timestamp;

        JSONObject requestBody =
                ExclusiveEventFactory.createExclusiveEventRequestBody(eventName, eventTime);

        JSONObject response = ApiClient.postJson("/events", requestBody);

        Event exclusiveEvent =
                ExclusiveEventFactory.createEventFromResponse(response, expiresAt);

        int localId = saveExclusiveEventLocally(exclusiveEvent, expiresAt, nextEventAt);

        setCurrentExclusiveEvent(exclusiveEvent, expiresAt);

        startNotificationCountdown(exclusiveEvent, localId, expiresAt);
    }

    private String formatTimestamp(long time) {
        return new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())
                .format(new Date(time));
    }

    private String formatEventTime(long now) {
        long tomorrow = now + 24 * 60 * 60 * 1000;

        return new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                .format(new Date(tomorrow));
    }

    private int saveExclusiveEventLocally(Event exclusiveEvent, long expiresAt, long nextEventAt) {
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

        return localId;
    }

    private void setCurrentExclusiveEvent(Event event, long expiresAt) {
        currentExclusiveEventName = event.getName();
        currentExclusiveServerId = event.getServerId();
        currentExclusiveExpiresAt = expiresAt;
    }

    private void startNotificationCountdown(Event event, int localEventId, long expiresAt) throws InterruptedException {
        while (running && System.currentTimeMillis() < expiresAt) {
            long remainingMs = expiresAt - System.currentTimeMillis();
            long remainingSeconds = Math.max(0, remainingMs / 1000);

            notificationHelper.showExclusiveEventNotification(
                    event,
                    localEventId,
                    remainingSeconds,
                    userId,
                    serverUserId,
                    username,
                    email,
                    isAdmin
            );

            Thread.sleep(1000);
        }

        if (running && !ExclusiveEventPrefs.isClosedNotificationSent(this)) {
            notificationHelper.showRegistrationClosedNotification();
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