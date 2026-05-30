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

public class InterestedEventsActivity extends AppCompatActivity {

    private EventAdapter adapter;
    private DatabaseHelper databaseHelper;

    private int userId;
    private String serverUserId;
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
        serverUserId = getIntent().getStringExtra("serverUserId");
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
            intent.putExtra("serverEventId", selectedEvent.getServerId());
            intent.putExtra("eventName", selectedEvent.getName());
            intent.putExtra("userId", userId);
            intent.putExtra("serverUserId", serverUserId);
            intent.putExtra("username", username);
            intent.putExtra("email", email);
            startActivity(intent);
        });

        loadInterestedEvents();
        syncAttendanceFromServer();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInterestedEvents();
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

                runOnUiThread(this::loadInterestedEvents);

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(this::loadInterestedEvents);
            }
        }).start();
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