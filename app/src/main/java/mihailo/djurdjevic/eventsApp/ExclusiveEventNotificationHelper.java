package mihailo.djurdjevic.eventsApp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class ExclusiveEventNotificationHelper {

    private static final String CHANNEL_ID = "exclusive_events_channel";
    private static final int EXCLUSIVE_NOTIFICATION_ID = 2001;
    private static final int CLOSED_NOTIFICATION_ID = 2002;

    private final Context context;

    public ExclusiveEventNotificationHelper(Context context) {
        this.context = context.getApplicationContext();
    }

    public void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Ekskluzivni dogadjaji",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Notifikacije za nove ekskluzivne dogadjaje");

            NotificationManager notificationManager =
                    context.getSystemService(NotificationManager.class);

            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public void showExclusiveEventNotification(
            Event event,
            int localEventId,
            long remainingSeconds,
            int userId,
            String serverUserId,
            String username,
            String email,
            boolean isAdmin
    ) {
        Intent intent = new Intent(context, EventDetailsActivity.class);

        intent.putExtra("eventId", localEventId);
        intent.putExtra("serverEventId", event.getServerId());
        intent.putExtra("eventName", event.getName());
        intent.putExtra("userId", userId);
        intent.putExtra("serverUserId", serverUserId);
        intent.putExtra("username", username);
        intent.putExtra("email", email);
        intent.putExtra("isAdmin", isAdmin);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        int requestCode = localEventId;

        if (requestCode == -1) {
            requestCode = 0;
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Novi ekskluzivni dogadjaj")
                .setContentText(event.getName() + " - jos " + remainingSeconds + " sekundi za prijavu.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setOnlyAlertOnce(true)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (notificationManager != null) {
            notificationManager.notify(EXCLUSIVE_NOTIFICATION_ID, builder.build());
        }
    }

    public void showRegistrationClosedNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Prozor za prijavu je zatvoren")
                .setContentText("Sledeca prilika za ekskluzivni dogadjaj je za 5 minuta.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (notificationManager != null) {
            notificationManager.notify(CLOSED_NOTIFICATION_ID, builder.build());
        }
    }
}