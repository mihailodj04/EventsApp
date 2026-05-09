package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EventDetailsActivity extends AppCompatActivity {

    private Event event;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        ImageView imgDetailsEvent = findViewById(R.id.imgDetailsEvent);
        TextView txtDetailsName = findViewById(R.id.txtDetailsName);
        TextView txtDetailsCategory = findViewById(R.id.txtDetailsCategory);
        TextView txtDetailsLocation = findViewById(R.id.txtDetailsLocation);
        TextView txtDetailsDateTime = findViewById(R.id.txtDetailsDateTime);
        TextView txtDetailsDescription = findViewById(R.id.txtDetailsDescription);
        TextView txtDetailsFreePlaces = findViewById(R.id.txtDetailsFreePlaces);
        TextView txtDetailsRating = findViewById(R.id.txtDetailsRating);
        Button btnInterested = findViewById(R.id.btnInterested);
        Button btnAttending = findViewById(R.id.btnAttending);

        String eventName = getIntent().getStringExtra("eventName");
        event = AppData.findByName(eventName);

        if (event == null) {
            Toast.makeText(this, "Event nije pronadjen", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        imgDetailsEvent.setImageResource(event.getImageResId());
        txtDetailsName.setText(event.getName());
        txtDetailsCategory.setText(event.getCategory());
        txtDetailsLocation.setText(event.getLocation());
        txtDetailsDateTime.setText(event.getDateTime());
        txtDetailsDescription.setText(event.getDescription());

        if (event.isPromoted()) {
            txtDetailsFreePlaces.setVisibility(View.VISIBLE);
            txtDetailsFreePlaces.setText(
                    "Slobodnih mesta: " + event.getFreePlaces() + "/" + event.getCapacity()
            );
        } else {
            txtDetailsFreePlaces.setVisibility(View.GONE);
        }

        if (event.getRatingCount() == 0) {
            txtDetailsRating.setText("Jos uvek nema ocena");
        } else {
            txtDetailsRating.setText(
                    "Prosecna ocena: "
                            + String.format("%.1f", event.getAverageRating())
                            + " ("
                            + event.getRatingCount()
                            + " ocena)"
            );
        }

        btnInterested.setOnClickListener(v -> {
            if (AppData.interestedEvents.contains(event)) {
                Toast.makeText(this, "Dogadjaj je vec u zainteresovanim.", Toast.LENGTH_SHORT).show();
                return;
            }

            AppData.interestedEvents.add(event);
            Toast.makeText(this, "Dodat u zainteresovane.", Toast.LENGTH_SHORT).show();
        });

        btnAttending.setOnClickListener(v -> {
            if (AppData.attendingEvents.contains(event)) {
                Toast.makeText(this, "Vec ste prijavljeni na ovaj dogadjaj.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (event.isPromoted() && event.getFreePlaces() <= 0) {
                Toast.makeText(this, "Nema vise slobodnih mesta.", Toast.LENGTH_SHORT).show();
                return;
            }

            AppData.attendingEvents.add(event);

            if (event.isPromoted()) {
                event.setAttendingCount(event.getAttendingCount() + 1);
            }

            Toast.makeText(this, "Prijavili ste se na dogadjaj.", Toast.LENGTH_SHORT).show();
        });
    }
}