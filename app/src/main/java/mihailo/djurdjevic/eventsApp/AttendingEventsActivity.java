package mihailo.djurdjevic.eventsApp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class AttendingEventsActivity extends AppCompatActivity {

    private EventAdapter upcomingAdapter;
    private EventAdapter pastAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attending_events);

        TextView txtNoAttendingEvents = findViewById(R.id.txtNoAttendingEvents);
        TextView txtUpcomingHeader = findViewById(R.id.txtUpcomingHeader);
        TextView txtPastHeader = findViewById(R.id.txtPastHeader);

        ListView listUpcomingEvents = findViewById(R.id.listUpcomingEvents);
        ListView listPastEvents = findViewById(R.id.listPastEvents);

        ArrayList<Event> upcomingEvents = new ArrayList<>();
        ArrayList<Event> pastEvents = new ArrayList<>();

        for (Event event : AppData.attendingEvents) {
            if (event.isPast()) {
                pastEvents.add(event);
            } else {
                upcomingEvents.add(event);
            }
        }

        if (AppData.attendingEvents.isEmpty()) {
            txtNoAttendingEvents.setVisibility(View.VISIBLE);
            txtUpcomingHeader.setVisibility(View.GONE);
            txtPastHeader.setVisibility(View.GONE);
            listUpcomingEvents.setVisibility(View.GONE);
            listPastEvents.setVisibility(View.GONE);
        } else {
            txtNoAttendingEvents.setVisibility(View.GONE);
        }

        if (!upcomingEvents.isEmpty()) {
            txtUpcomingHeader.setVisibility(View.VISIBLE);
            listUpcomingEvents.setVisibility(View.VISIBLE);

            upcomingAdapter = new EventAdapter(this, upcomingEvents);
            listUpcomingEvents.setAdapter(upcomingAdapter);

            listUpcomingEvents.setOnItemClickListener((parent, view, position, id) -> {
                Event selectedEvent = (Event) upcomingAdapter.getItem(position);

                Intent intent = new Intent(this, EventDetailsActivity.class);
                intent.putExtra("eventName", selectedEvent.getName());
                startActivity(intent);
            });
        }

        if (!pastEvents.isEmpty()) {
            txtPastHeader.setVisibility(View.VISIBLE);
            listPastEvents.setVisibility(View.VISIBLE);

            pastAdapter = new EventAdapter(this, pastEvents, true, event -> {
                /*
                Intent intent = new Intent(this, RatingActivity.class);
                intent.putExtra("eventName", event.getName());
                startActivity(intent);
                */

            });

            listPastEvents.setAdapter(pastAdapter);

            listPastEvents.setOnItemClickListener((parent, view, position, id) -> {
                Event selectedEvent = (Event) pastAdapter.getItem(position);

                Intent intent = new Intent(this, EventDetailsActivity.class);
                intent.putExtra("eventName", selectedEvent.getName());
                startActivity(intent);
            });
        }
    }
}