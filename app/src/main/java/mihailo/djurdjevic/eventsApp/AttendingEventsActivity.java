package mihailo.djurdjevic.eventsApp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class AttendingEventsActivity extends AppCompatActivity {

    private EventAdapter upcomingAdapter;
    private EventAdapter pastAdapter;
    private DatabaseHelper databaseHelper;

    private int userId;
    private String serverUserId;
    private String username;
    private String email;

    private TextView txtNoAttendingEvents;
    private TextView txtUpcomingHeader;
    private TextView txtPastHeader;

    private ListView listUpcomingEvents;
    private ListView listPastEvents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attending_events);

        databaseHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("userId", -1);
        serverUserId = getIntent().getStringExtra("serverUserId");
        username = getIntent().getStringExtra("username");
        email = getIntent().getStringExtra("email");

        txtNoAttendingEvents = findViewById(R.id.txtNoAttendingEvents);
        txtUpcomingHeader = findViewById(R.id.txtUpcomingHeader);
        txtPastHeader = findViewById(R.id.txtPastHeader);

        listUpcomingEvents = findViewById(R.id.listUpcomingEvents);
        listPastEvents = findViewById(R.id.listPastEvents);

        upcomingAdapter = new EventAdapter(this, new ArrayList<>());
        pastAdapter = new EventAdapter(this, new ArrayList<>(), true, event -> {
            Intent intent = new Intent(this, RatingActivity.class);
            intent.putExtra("eventId", event.getId());
            intent.putExtra("serverEventId", event.getServerId());
            intent.putExtra("eventName", event.getName());
            intent.putExtra("userId", userId);
            intent.putExtra("serverUserId", serverUserId);
            intent.putExtra("username", username);
            intent.putExtra("email", email);
            startActivity(intent);
        });

        listUpcomingEvents.setAdapter(upcomingAdapter);
        listPastEvents.setAdapter(pastAdapter);

        listUpcomingEvents.setOnItemClickListener((parent, view, position, id) -> {
            Event selectedEvent = (Event) upcomingAdapter.getItem(position);
            openDetails(selectedEvent);
        });

        listPastEvents.setOnItemClickListener((parent, view, position, id) -> {
            Event selectedEvent = (Event) pastAdapter.getItem(position);
            openDetails(selectedEvent);
        });

        loadAttendingEvents();
        syncAttendanceFromServer();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAttendingEvents();
    }

    private void syncAttendanceFromServer() {
        if (TextUtils.isEmpty(serverUserId)) {
            Toast.makeText(this, "Nedostaje server ID korisnika.", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                JSONArray response = ApiClient.getJsonArray("/attendance/" + serverUserId);

                for (int i = 0; i < response.length(); i++) {
                    JSONObject attendanceObj = response.getJSONObject(i);

                    String commitment = attendanceObj.getString("commitment");

                    if (!attendanceObj.has("event") || attendanceObj.isNull("event")) {
                        continue;
                    }

                    JSONObject eventObj = attendanceObj.getJSONObject("event");

                    Event serverEvent = new Event(
                            -1,
                            eventObj.getString("_id"),
                            eventObj.getString("name"),
                            eventObj.optString("description", ""),
                            eventObj.getString("location"),
                            eventObj.getString("eventTime"),
                            eventObj.getString("category"),
                            R.drawable.ic_launcher_foreground,
                            eventObj.optBoolean("promoted", false),
                            eventObj.optInt("capacity", 0),
                            eventObj.optInt("numberOfAttendees", 0),
                            eventObj.optDouble("avgRating", 0),
                            eventObj.optInt("numberOfRatings", 0)
                    );

                    databaseHelper.saveEventFromServer(serverEvent);

                    Event localEvent = databaseHelper.getEventByServerId(serverEvent.getServerId());

                    if (localEvent != null) {
                        databaseHelper.saveAttendanceFromServer(
                                userId,
                                localEvent.getId(),
                                commitment
                        );
                    }
                }

                runOnUiThread(this::loadAttendingEvents);

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(this::loadAttendingEvents);
            }
        }).start();
    }

    private void loadAttendingEvents() {
        ArrayList<Event> attendingEvents = databaseHelper.getAttendingEvents(userId);

        ArrayList<Event> upcomingEvents = new ArrayList<>();
        ArrayList<Event> pastEvents = new ArrayList<>();

        for (Event event : attendingEvents) {
            if (event.isPast()) {
                pastEvents.add(event);
            } else {
                upcomingEvents.add(event);
            }
        }

        upcomingAdapter.setEvents(upcomingEvents);
        pastAdapter.setEvents(pastEvents);

        if (attendingEvents.isEmpty()) {
            txtNoAttendingEvents.setVisibility(View.VISIBLE);
        } else {
            txtNoAttendingEvents.setVisibility(View.GONE);
        }

        if (upcomingEvents.isEmpty()) {
            txtUpcomingHeader.setVisibility(View.GONE);
            listUpcomingEvents.setVisibility(View.GONE);
        } else {
            txtUpcomingHeader.setVisibility(View.VISIBLE);
            listUpcomingEvents.setVisibility(View.VISIBLE);
        }

        if (pastEvents.isEmpty()) {
            txtPastHeader.setVisibility(View.GONE);
            listPastEvents.setVisibility(View.GONE);
        } else {
            txtPastHeader.setVisibility(View.VISIBLE);
            listPastEvents.setVisibility(View.VISIBLE);
        }
    }

    private void openDetails(Event selectedEvent) {
        Intent intent = new Intent(this, EventDetailsActivity.class);
        intent.putExtra("eventId", selectedEvent.getId());
        intent.putExtra("serverEventId", selectedEvent.getServerId());
        intent.putExtra("eventName", selectedEvent.getName());
        intent.putExtra("userId", userId);
        intent.putExtra("serverUserId", serverUserId);
        intent.putExtra("username", username);
        intent.putExtra("email", email);
        startActivity(intent);
    }
}