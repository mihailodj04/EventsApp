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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);

        databaseHelper = new DatabaseHelper(this);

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

        btnCreateEvent.setOnClickListener(v -> createEvent());
    }

    private void createEvent() {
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

        Event newEvent;

        if (cbPromoted.isChecked()) {
            String capacityText = etCapacity.getText().toString().trim();

            if (TextUtils.isEmpty(capacityText)) {
                Toast.makeText(this, "Unesite ispravan kapacitet.", Toast.LENGTH_SHORT).show();
                return;
            }

            int capacity;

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

            newEvent = EventFactory.createPromotedEvent(
                    name,
                    description,
                    location,
                    dateTime,
                    category,
                    R.drawable.ic_launcher_foreground,
                    capacity
            );

        } else {
            newEvent = EventFactory.createRegularEvent(
                    name,
                    description,
                    location,
                    dateTime,
                    category,
                    R.drawable.ic_launcher_foreground
            );
        }

        long result = databaseHelper.insertEvent(newEvent);

        if (result != -1) {
            Toast.makeText(this, "Dogadjaj uspesno kreiran.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Greska pri kreiranju dogadjaja.", Toast.LENGTH_SHORT).show();
        }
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