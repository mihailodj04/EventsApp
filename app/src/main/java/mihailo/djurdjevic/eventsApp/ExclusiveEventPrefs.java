package mihailo.djurdjevic.eventsApp;

import android.content.Context;
import android.content.SharedPreferences;

public class ExclusiveEventPrefs {

    private static final String PREFS_NAME = "exclusive_event_prefs";

    private static final String KEY_EVENT_SERVER_ID = "exclusive_event_server_id";
    private static final String KEY_EVENT_LOCAL_ID = "exclusive_event_local_id";
    private static final String KEY_EXPIRES_AT = "exclusive_event_expires_at";

    public static void saveExclusiveEvent(Context context, String serverId, int localId, long expiresAt) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        prefs.edit()
                .putString(KEY_EVENT_SERVER_ID, serverId)
                .putInt(KEY_EVENT_LOCAL_ID, localId)
                .putLong(KEY_EXPIRES_AT, expiresAt)
                .apply();
    }

    public static String getEventServerId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_EVENT_SERVER_ID, null);
    }

    public static int getEventLocalId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_EVENT_LOCAL_ID, -1);
    }

    public static long getExpiresAt(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getLong(KEY_EXPIRES_AT, 0);
    }

    public static boolean isWindowOpen(Context context, String serverId) {
        String savedServerId = getEventServerId(context);
        long expiresAt = getExpiresAt(context);

        return serverId != null
                && serverId.equals(savedServerId)
                && expiresAt > System.currentTimeMillis();
    }

    public static void clear(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}