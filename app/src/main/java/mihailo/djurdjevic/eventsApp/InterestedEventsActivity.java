package mihailo.djurdjevic.eventsApp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class InterestedEventsActivity extends AppCompatActivity {

    private EventAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interested_events);

        ListView listInterestedEvents = findViewById(R.id.listInterestedEvents);
        TextView txtNoInterestedEvents = findViewById(R.id.txtNoInterestedEvents);

        adapter = new EventAdapter(this, AppData.interestedEvents);
        listInterestedEvents.setAdapter(adapter);

        if (AppData.interestedEvents.isEmpty()) {
            txtNoInterestedEvents.setVisibility(View.VISIBLE);
            listInterestedEvents.setVisibility(View.GONE);
        } else {
            txtNoInterestedEvents.setVisibility(View.GONE);
            listInterestedEvents.setVisibility(View.VISIBLE);
        }

        listInterestedEvents.setOnItemClickListener((parent, view, position, id) -> {
            Event selectedEvent = (Event) adapter.getItem(position);

            Intent intent = new Intent(this, EventDetailsActivity.class);
            intent.putExtra("eventName", selectedEvent.getName());
            startActivity(intent);
        });
    }
}