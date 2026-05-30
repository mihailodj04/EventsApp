package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

import androidx.appcompat.app.AppCompatActivity;

public class CreateEventActivity extends AppCompatActivity {

    private EditText etEventName;
    private EditText etEventDescription;
    private EditText etEventLocation;
    private EditText etEventDateTime;
    private EditText etCapacity;
    private Spinner spinnerCategory;
    private CheckBox cbPromoted;

    private DatabaseHelper databaseHelper;

    private boolean isAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);

        databaseHelper = new DatabaseHelper(this);

        isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        if (!isAdmin) {
            Toast.makeText(this, "Samo admin korisnik moze da kreira dogadjaj.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etEventName = findViewById(R.id.etEventName);
        etEventDescription = findViewById(R.id.etEventDescription);
        etEventLocation = findViewById(R.id.etEventLocation);
        etEventDateTime = findViewById(R.id.etEventDateTime);
        etCapacity = findViewById(R.id.etCapacity);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        cbPromoted = findViewById(R.id.cbPromoted);
        Button btnCreateEvent = findViewById(R.id.btnCreateEvent);

        ArrayList<String> categories = databaseHelper.getAllCategories();

        if (categories.isEmpty()) {
            categories.add("Party");
            categories.add("Festival");
            categories.add("Stand-Up & Theater");
            categories.add("Concert");
            categories.add("Exhibition");
        }

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        cbPromoted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                etCapacity.setVisibility(View.VISIBLE);
            } else {
                etCapacity.setVisibility(View.GONE);
                etCapacity.setText("");
            }
        });

        btnCreateEvent.setOnClickListener(v -> createEvent(btnCreateEvent));
    }

    private void createEvent(Button btnCreateEvent) {
        String name = etEventName.getText().toString().trim();
        String description = etEventDescription.getText().toString().trim();
        String location = etEventLocation.getText().toString().trim();
        String dateTime = etEventDateTime.getText().toString().trim();

        if (spinnerCategory.getSelectedItem() == null) {
            Toast.makeText(this, "Nema dostupnih kategorija.", Toast.LENGTH_SHORT).show();
            return;
        }

        String category = spinnerCategory.getSelectedItem().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(location) || TextUtils.isEmpty(dateTime)) {
            Toast.makeText(this, "Popunite sva obavezna polja.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidDateTimeFormat(dateTime)) {
            Toast.makeText(this, "Datum i vreme moraju biti u formatu dd.MM.yyyy HH:mm", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean promoted = cbPromoted.isChecked();
        int capacity = 0;

        if (promoted) {
            String capacityText = etCapacity.getText().toString().trim();

            if (TextUtils.isEmpty(capacityText)) {
                Toast.makeText(this, "Unesite ispravan kapacitet.", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                capacity = Integer.parseInt(capacityText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Unesite ispravan kapacitet.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (capacity <= 0) {
                Toast.makeText(this, "Unesite ispravan kapacitet.", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        btnCreateEvent.setEnabled(false);

        int finalCapacity = capacity;

        new Thread(() -> {
            try {
                JSONObject requestBody = new JSONObject();
                requestBody.put("name", name);
                requestBody.put("description", description);
                requestBody.put("location", location);
                requestBody.put("eventTime", dateTime);
                requestBody.put("category", category);
                requestBody.put("promoted", promoted);
                requestBody.put("capacity", finalCapacity);

                JSONObject response = ApiClient.postJson("/events", requestBody);

                Event serverEvent = new Event(
                        -1,
                        response.getString("_id"),
                        response.getString("name"),
                        response.optString("description", ""),
                        response.getString("location"),
                        response.getString("eventTime"),
                        response.getString("category"),
                        R.drawable.ic_launcher_foreground,
                        response.optBoolean("promoted", false),
                        response.optInt("capacity", 0),
                        response.optInt("numberOfAttendees", 0),
                        response.optDouble("avgRating", 0),
                        response.optInt("numberOfRatings", 0)
                );

                long result = databaseHelper.saveEventFromServer(serverEvent);

                if (result == -1) {
                    throw new Exception("Local database save failed.");
                }

                runOnUiThread(() -> {
                    btnCreateEvent.setEnabled(true);
                    Toast.makeText(this, "Dogadjaj uspesno kreiran.", Toast.LENGTH_SHORT).show();
                    finish();
                });

            } catch (Exception e) {
                e.printStackTrace();

                runOnUiThread(() -> {
                    btnCreateEvent.setEnabled(true);
                    Toast.makeText(this, "Greska pri kreiranju dogadjaja.", Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private boolean isValidDateTimeFormat(String dateTime) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        sdf.setLenient(false);

        try {
            sdf.parse(dateTime);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }
}