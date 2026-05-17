package mihailo.djurdjevic.eventsApp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class InterestedEventsActivity extends AppCompatActivity {

    private EventAdapter adapter;
    private DatabaseHelper databaseHelper;

    private int userId;
    private String username;
    private String email;

    private ListView listInterestedEvents;
    private TextView txtNoInterestedEvents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interested_events);

        databaseHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("userId", -1);
        username = getIntent().getStringExtra("username");
        email = getIntent().getStringExtra("email");

        listInterestedEvents = findViewById(R.id.listInterestedEvents);
        txtNoInterestedEvents = findViewById(R.id.txtNoInterestedEvents);

        adapter = new EventAdapter(this, new ArrayList<>());
        listInterestedEvents.setAdapter(adapter);

        listInterestedEvents.setOnItemClickListener((parent, view, position, id) -> {
            Event selectedEvent = (Event) adapter.getItem(position);

            Intent intent = new Intent(this, EventDetailsActivity.class);
            intent.putExtra("eventId", selectedEvent.getId());
            intent.putExtra("eventName", selectedEvent.getName());
            intent.putExtra("userId", userId);
            intent.putExtra("username", username);
            intent.putExtra("email", email);
            startActivity(intent);
        });

        loadInterestedEvents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInterestedEvents();
    }

    private void loadInterestedEvents() {
        ArrayList<Event> interestedEvents = databaseHelper.getInterestedEvents(userId);
        adapter.setEvents(interestedEvents);

        if (interestedEvents.isEmpty()) {
            txtNoInterestedEvents.setVisibility(View.VISIBLE);
            listInterestedEvents.setVisibility(View.GONE);
        } else {
            txtNoInterestedEvents.setVisibility(View.GONE);
            listInterestedEvents.setVisibility(View.VISIBLE);
        }
    }
}