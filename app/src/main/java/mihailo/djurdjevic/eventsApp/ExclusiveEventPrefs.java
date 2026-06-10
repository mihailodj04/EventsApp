package mihailo.djurdjevic.eventsApp;

import android.content.Context;
import android.content.SharedPreferences;

public class ExclusiveEventPrefs {

    private static final String PREFS_NAME = "exclusive_event_prefs";

    private static final String KEY_SERVER_ID = "exclusive_event_server_id";
    private static final String KEY_LOCAL_ID = "exclusive_event_local_id";
    private static final String KEY_EXPIRES_AT = "exclusive_event_expires_at";

    private static final String KEY_NEXT_EVENT_AT = "exclusive_next_event_at";
    private static final String KEY_CLOSED_NOTIFICATION_SENT = "exclusive_closed_notification_sent";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void saveExclusiveEvent(Context context, String serverId, int localId, long expiresAt) {
        getPrefs(context)
                .edit()
                .putString(KEY_SERVER_ID, serverId)
                .putInt(KEY_LOCAL_ID, localId)
                .putLong(KEY_EXPIRES_AT, expiresAt)
                .apply();
    }

    public static String getServerId(Context context) {
        return getPrefs(context).getString(KEY_SERVER_ID, null);
    }

    public static int getLocalId(Context context) {
        return getPrefs(context).getInt(KEY_LOCAL_ID, -1);
    }

    public static long getExpiresAt(Context context) {
        return getPrefs(context).getLong(KEY_EXPIRES_AT, 0);
    }

    public static void saveNextEventAt(Context context, long nextEventAt) {
        getPrefs(context)
                .edit()
                .putLong(KEY_NEXT_EVENT_AT, nextEventAt)
                .apply();
    }

    public static long getNextEventAt(Context context) {
        return getPrefs(context).getLong(KEY_NEXT_EVENT_AT, 0);
    }

    public static void setClosedNotificationSent(Context context, boolean sent) {
        getPrefs(context)
                .edit()
                .putBoolean(KEY_CLOSED_NOTIFICATION_SENT, sent)
                .apply();
    }

    public static boolean isClosedNotificationSent(Context context) {
        return getPrefs(context).getBoolean(KEY_CLOSED_NOTIFICATION_SENT, false);
    }

    public static void clear(Context context) {
        getPrefs(context)
                .edit()
                .clear()
                .apply();
    }
}