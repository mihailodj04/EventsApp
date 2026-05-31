package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class EventsActivity extends AppCompatActivity {

    private int userId;
    private String serverUserId;
    private String username;
    private String email;
    private boolean isAdmin;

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

        btnEvents.setOnClickListener(v -> openEventsFragment());

        btnMyEvents.setOnClickListener(v -> openMyEventsFragment());

        btnFriends.setOnClickListener(v -> openFriendsFragment());
    }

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
}