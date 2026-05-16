package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class EventsActivity extends AppCompatActivity {

    private int userId;
    private String username;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        TextView tvUsername = findViewById(R.id.tvUsername);
        Button btnEvents = findViewById(R.id.btnEvents);
        Button btnMyEvents = findViewById(R.id.btnMyEvents);

        Bundle bundle = getIntent().getExtras();

        if (bundle != null) {
            userId = bundle.getInt("userId", -1);
            username = bundle.getString("username");
            email = bundle.getString("email");

            if (username != null) {
                tvUsername.setText(username);
            }
        }

        EventsFragment eventsFragment = new EventsFragment();

        Bundle eventsBundle = new Bundle();
        eventsBundle.putInt("userId", userId);
        eventsBundle.putString("username", username);
        eventsBundle.putString("email", email);
        eventsFragment.setArguments(eventsBundle);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.eventsFragmentContainer, eventsFragment)
                .commit();

        btnEvents.setOnClickListener(v -> {
            EventsFragment newEventsFragment = new EventsFragment();

            Bundle fragmentBundle = new Bundle();
            fragmentBundle.putInt("userId", userId);
            fragmentBundle.putString("username", username);
            fragmentBundle.putString("email", email);
            newEventsFragment.setArguments(fragmentBundle);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.eventsFragmentContainer, newEventsFragment)
                    .commit();
        });

        btnMyEvents.setOnClickListener(v -> {
            MyEventsFragment myEventsFragment = new MyEventsFragment();

            Bundle fragmentBundle = new Bundle();
            fragmentBundle.putInt("userId", userId);
            fragmentBundle.putString("username", username);
            fragmentBundle.putString("email", email);

            myEventsFragment.setArguments(fragmentBundle);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.eventsFragmentContainer, myEventsFragment)
                    .commit();
        });
    }
}