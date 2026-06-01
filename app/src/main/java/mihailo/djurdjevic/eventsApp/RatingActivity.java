package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class RatingActivity extends AppCompatActivity {

    private Event event;
    private DatabaseHelper databaseHelper;

    private int selectedRating = 0;
    private int userId;
    private int eventId;
    private String serverUserId;

    private TextView btnStar1;
    private TextView btnStar2;
    private TextView btnStar3;
    private TextView btnStar4;
    private TextView btnStar5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating);

        databaseHelper = new DatabaseHelper(this);

        TextView txtRatingEventName = findViewById(R.id.txtRatingEventName);

        btnStar1 = findViewById(R.id.btnStar1);
        btnStar2 = findViewById(R.id.btnStar2);
        btnStar3 = findViewById(R.id.btnStar3);
        btnStar4 = findViewById(R.id.btnStar4);
        btnStar5 = findViewById(R.id.btnStar5);

        Button btnConfirmRating = findViewById(R.id.btnConfirmRating);

        userId = getIntent().getIntExtra("userId", -1);
        serverUserId = getIntent().getStringExtra("serverUserId");
        eventId = getIntent().getIntExtra("eventId", -1);
        String eventName = getIntent().getStringExtra("eventName");

        if (eventId != -1) {
            event = databaseHelper.getEventById(eventId);
        } else {
            event = databaseHelper.getEventByName(eventName);
            if (event != null) {
                eventId = event.getId();
            }
        }

        if (event == null) {
            Toast.makeText(this, "Dogadjaj nije pronadjen", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtRatingEventName.setText(event.getName());
        int existingRating = databaseHelper.getUserRatingForEvent(userId, eventId);

        if (existingRating > 0) {
            selectedRating = existingRating;
            selectRating(existingRating);

            btnConfirmRating.setEnabled(false);
            btnConfirmRating.setText("Vec ste ocenili");
        }

        btnStar1.setOnClickListener(v -> selectRating(1));
        btnStar2.setOnClickListener(v -> selectRating(2));
        btnStar3.setOnClickListener(v -> selectRating(3));
        btnStar4.setOnClickListener(v -> selectRating(4));
        btnStar5.setOnClickListener(v -> selectRating(5));

        btnConfirmRating.setOnClickListener(v -> {
            if (selectedRating == 0) {
                Toast.makeText(this, "Odaberite ocenu pre potvrde.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (TextUtils.isEmpty(serverUserId)) {
                Toast.makeText(this, "Nedostaje server ID korisnika.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (TextUtils.isEmpty(event.getServerId())) {
                Toast.makeText(this, "Ovaj dogadjaj nema server ID.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (databaseHelper.hasUserRatedEvent(userId, eventId)) {
                Toast.makeText(this, "Vec ste ocenili ovaj dogadjaj.", Toast.LENGTH_SHORT).show();
                return;
            }

            btnConfirmRating.setEnabled(false);

            new Thread(() -> {
                try {
                    JSONObject requestBody = new JSONObject();
                    requestBody.put("userId", serverUserId);
                    requestBody.put("eventId", event.getServerId());
                    requestBody.put("rating", selectedRating);

                    JSONObject response = ApiClient.postJson("/ratings", requestBody);

                    Event updatedEvent = new Event(
                            event.getId(),
                            response.getString("_id"),
                            response.getString("name"),
                            response.optString("description", ""),
                            response.getString("location"),
                            response.getString("eventTime"),
                            response.getString("category"),
                            event.getImageResId(),
                            response.optBoolean("promoted", false),
                            response.optInt("capacity", 0),
                            response.optInt("numberOfAttendees", 0),
                            response.optDouble("avgRating", 0),
                            response.optInt("numberOfRatings", 0)
                    );

                    databaseHelper.saveEventFromServer(updatedEvent);
                    databaseHelper.saveRatingFromServer(userId, eventId, selectedRating);

                    runOnUiThread(() -> {
                        btnConfirmRating.setEnabled(true);
                        Toast.makeText(this, "Ocena je sacuvana.", Toast.LENGTH_SHORT).show();
                        finish();
                    });

                } catch (Exception e) {
                    e.printStackTrace();

                    runOnUiThread(() -> {
                        btnConfirmRating.setEnabled(true);

                        String message = e.getMessage();

                        if (message != null && message.contains("already rated")) {
                            Toast.makeText(this, "Vec ste ocenili ovaj dogadjaj.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Greska pri cuvanju ocene.", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }).start();
        });
    }

    private void selectRating(int rating) {
        selectedRating = rating;

        btnStar1.setTextColor(getColor(rating >= 1 ? R.color.star_active : R.color.star_inactive));
        btnStar2.setTextColor(getColor(rating >= 2 ? R.color.star_active : R.color.star_inactive));
        btnStar3.setTextColor(getColor(rating >= 3 ? R.color.star_active : R.color.star_inactive));
        btnStar4.setTextColor(getColor(rating >= 4 ? R.color.star_active : R.color.star_inactive));
        btnStar5.setTextColor(getColor(rating >= 5 ? R.color.star_active : R.color.star_inactive));
    }
}