package mihailo.djurdjevic.eventsApp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class EventsFragment extends Fragment {

    private EventAdapter adapter;
    private DatabaseHelper databaseHelper;

    private int userId;
    private String serverUserId;
    private String username;
    private String email;
    private boolean isAdmin;

    public EventsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_events, container, false);

        databaseHelper = new DatabaseHelper(requireContext());

        Bundle args = getArguments();
        if (args != null) {
            userId = args.getInt("userId", -1);
            serverUserId = args.getString("serverUserId");
            username = args.getString("username");
            email = args.getString("email");
            isAdmin = args.getBoolean("isAdmin", false);
        }

        ListView listEvents = view.findViewById(R.id.listEvents);

        Button btnAll = view.findViewById(R.id.btnAll);
        Button btnParty = view.findViewById(R.id.btnParty);
        Button btnFestival = view.findViewById(R.id.btnFestival);
        Button btnTheater = view.findViewById(R.id.btnTheater);
        Button btnConcert = view.findViewById(R.id.btnConcert);
        Button btnExhibition = view.findViewById(R.id.btnExhibition);
        Button btnAddEvent = view.findViewById(R.id.btnAddEvent);

        if (isAdmin) {
            btnAddEvent.setVisibility(View.VISIBLE);
        } else {
            btnAddEvent.setVisibility(View.GONE);
        }

        adapter = new EventAdapter(requireActivity(), databaseHelper.getAllEvents());
        listEvents.setAdapter(adapter);
        loadEventsFromServer();

        listEvents.setOnItemClickListener((parent, view1, position, id) -> {
            Event selectedEvent = (Event) adapter.getItem(position);

            Intent intent = new Intent(requireActivity(), EventDetailsActivity.class);
            intent.putExtra("eventId", selectedEvent.getId());
            intent.putExtra("serverEventId", selectedEvent.getServerId());
            intent.putExtra("eventName", selectedEvent.getName());
            intent.putExtra("userId", userId);
            intent.putExtra("serverUserId", serverUserId);
            intent.putExtra("username", username);
            intent.putExtra("email", email);
            intent.putExtra("isAdmin", isAdmin);
            startActivity(intent);
        });

        btnAll.setOnClickListener(v ->
                adapter.setEvents(databaseHelper.getAllEvents())
        );

        btnParty.setOnClickListener(v ->
                adapter.setEvents(databaseHelper.getEventsByCategory("Party"))
        );

        btnFestival.setOnClickListener(v ->
                adapter.setEvents(databaseHelper.getEventsByCategory("Festival"))
        );

        btnTheater.setOnClickListener(v ->
                adapter.setEvents(databaseHelper.getEventsByCategory("Stand-Up & Theater"))
        );

        btnConcert.setOnClickListener(v ->
                adapter.setEvents(databaseHelper.getEventsByCategory("Concert"))
        );

        btnExhibition.setOnClickListener(v ->
                adapter.setEvents(databaseHelper.getEventsByCategory("Exhibition"))
        );

        btnAddEvent.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), CreateEventActivity.class);
            intent.putExtra("userId", userId);
            intent.putExtra("serverUserId", serverUserId);
            intent.putExtra("username", username);
            intent.putExtra("email", email);
            intent.putExtra("isAdmin", isAdmin);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (adapter != null && databaseHelper != null) {
            adapter.setEvents(databaseHelper.getAllEvents());
        }
    }
    private void loadEventsFromServer() {
        new Thread(() -> {
            try {
                JSONArray response = ApiClient.getJsonArray("/events");

                for (int i = 0; i < response.length(); i++) {
                    JSONObject obj = response.getJSONObject(i);

                    Event event = new Event(
                            -1,
                            obj.getString("_id"),
                            obj.getString("name"),
                            obj.optString("description", ""),
                            obj.getString("location"),
                            obj.getString("eventTime"),
                            obj.getString("category"),
                            R.drawable.ic_launcher_foreground,
                            obj.optBoolean("promoted", false),
                            obj.optInt("capacity", 0),
                            obj.optInt("numberOfAttendees", 0),
                            obj.optDouble("avgRating", 0),
                            obj.optInt("numberOfRatings", 0)
                    );

                    databaseHelper.saveEventFromServer(event);
                }

                if (!isAdded()) {
                    return;
                }

                requireActivity().runOnUiThread(() -> {
                    if (adapter != null) {
                        adapter.setEvents(databaseHelper.getAllEvents());
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();

                if (!isAdded()) {
                    return;
                }

                requireActivity().runOnUiThread(() -> {
                    if (adapter != null) {
                        adapter.setEvents(databaseHelper.getAllEvents());
                    }
                });
            }
        }).start();
    }
}