package mihailo.djurdjevic.eventsApp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;

public class EventsActivity extends AppCompatActivity {

    private int userId;
    private String serverUserId;
    private String username;
    private String email;
    private boolean isAdmin;
    private ExclusiveEventService exclusiveEventService;
    private boolean serviceBound = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        TextView tvUsername = findViewById(R.id.tvUsername);
        Button btnEvents = findViewById(R.id.btnEvents);
        Button btnMyEvents = findViewById(R.id.btnMyEvents);
        Button btnFriends = findViewById(R.id.btnFriends);

        Bundle bundle = getIntent().getExtras();

        if (bundle != null) {
            userId = bundle.getInt("userId", -1);
            serverUserId = bundle.getString("serverUserId");
            username = bundle.getString("username");
            email = bundle.getString("email");
            isAdmin = bundle.getBoolean("isAdmin", false);

            if (username != null) {
                tvUsername.setText(username);
            }
        }

        openEventsFragment();
        requestNotificationPermissionIfNeeded();
        Intent serviceIntent = new Intent(this, ExclusiveEventService.class);
        serviceIntent.putExtra("userId", userId);
        serviceIntent.putExtra("serverUserId", serverUserId);
        serviceIntent.putExtra("username", username);
        serviceIntent.putExtra("email", email);
        serviceIntent.putExtra("isAdmin", isAdmin);

        startService(serviceIntent);
        bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE);
        btnEvents.setOnClickListener(v -> openEventsFragment());

        btnMyEvents.setOnClickListener(v -> openMyEventsFragment());

        btnFriends.setOnClickListener(v -> openFriendsFragment());
    }
    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ExclusiveEventService.ExclusiveEventBinder binder =
                    (ExclusiveEventService.ExclusiveEventBinder) service;

            exclusiveEventService = binder.getService();
            serviceBound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            exclusiveEventService = null;
            serviceBound = false;
        }

    };

    private Bundle createUserBundle() {
        Bundle bundle = new Bundle();
        bundle.putInt("userId", userId);
        bundle.putString("serverUserId", serverUserId);
        bundle.putString("username", username);
        bundle.putString("email", email);
        bundle.putBoolean("isAdmin", isAdmin);
        return bundle;
    }

    private void openEventsFragment() {
        EventsFragment eventsFragment = new EventsFragment();
        eventsFragment.setArguments(createUserBundle());

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.eventsFragmentContainer, eventsFragment)
                .commit();
    }

    private void openMyEventsFragment() {
        MyEventsFragment myEventsFragment = new MyEventsFragment();
        myEventsFragment.setArguments(createUserBundle());

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.eventsFragmentContainer, myEventsFragment)
                .commit();
    }

    private void openFriendsFragment() {
        FriendsFragment friendsFragment = new FriendsFragment();
        friendsFragment.setArguments(createUserBundle());

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.eventsFragmentContainer, friendsFragment)
                .commit();
    }
    @Override
    protected void onDestroy() {
        if (serviceBound) {
            unbindService(serviceConnection);
            serviceBound = false;
        }

        super.onDestroy();
    }
    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        1001
                );
            }
        }
    }
}