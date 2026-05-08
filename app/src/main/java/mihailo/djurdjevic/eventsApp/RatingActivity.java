package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RatingActivity extends AppCompatActivity {

    private Event event;
    private int selectedRating = 0;

    private Button btnStar1;
    private Button btnStar2;
    private Button btnStar3;
    private Button btnStar4;
    private Button btnStar5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating);

        TextView txtRatingEventName = findViewById(R.id.txtRatingEventName);

        btnStar1 = findViewById(R.id.btnStar1);
        btnStar2 = findViewById(R.id.btnStar2);
        btnStar3 = findViewById(R.id.btnStar3);
        btnStar4 = findViewById(R.id.btnStar4);
        btnStar5 = findViewById(R.id.btnStar5);

        Button btnConfirmRating = findViewById(R.id.btnConfirmRating);

        String eventName = getIntent().getStringExtra("eventName");
        event = AppData.findByName(eventName);

        if (event == null) {
            Toast.makeText(this, "Dogadjaj nije pronadjen", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtRatingEventName.setText(event.getName());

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

            event.addRating(selectedRating);

            Toast.makeText(this, "Ocena je sacuvana.", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void selectRating(int rating) {
        selectedRating = rating;

        btnStar1.setAlpha(rating >= 1 ? 1.0f : 0.3f);
        btnStar2.setAlpha(rating >= 2 ? 1.0f : 0.3f);
        btnStar3.setAlpha(rating >= 3 ? 1.0f : 0.3f);
        btnStar4.setAlpha(rating >= 4 ? 1.0f : 0.3f);
        btnStar5.setAlpha(rating >= 5 ? 1.0f : 0.3f);
    }
}