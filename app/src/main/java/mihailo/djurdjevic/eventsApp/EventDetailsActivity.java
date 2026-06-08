package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class EventDetailsActivity extends AppCompatActivity {

    private Event event;
    private DatabaseHelper databaseHelper;

    private int userId;
    private String serverUserId;
    private String username;
    private String email;

    private TextView txtDetailsFreePlaces;
    private TextView txtExclusiveInfo;
    private Button btnAttending;

    private Handler exclusiveHandler = new Handler(Looper.getMainLooper());

    private final Runnable exclusiveRunnable = new Runnable() {
        @Override
        public void run() {
            if (event != null && event.isExclusive()) {
                setupExclusiveWindow();

                if (isExclusiveRegistrationOpen()) {
                    exclusiveHandler.postDelayed(this, 1000);
                }
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        databaseHelper = new DatabaseHelper(this);

        ImageView imgDetailsEvent = findViewById(R.id.imgDetailsEvent);
        TextView txtDetailsName = findViewById(R.id.txtDetailsName);
        TextView txtDetailsCategory = findViewById(R.id.txtDetailsCategory);
        TextView txtDetailsLocation = findViewById(R.id.txtDetailsLocation);
        TextView txtDetailsDateTime = findViewById(R.id.txtDetailsDateTime);
        TextView txtDetailsDescription = findViewById(R.id.txtDetailsDescription);
        txtDetailsFreePlaces = findViewById(R.id.txtDetailsFreePlaces);
        TextView txtDetailsRating = findViewById(R.id.txtDetailsRating);
        Button btnInterested = findViewById(R.id.btnInterested);
        btnAttending = findViewById(R.id.btnAttending);
        txtExclusiveInfo = findViewById(R.id.txtExclusiveInfo);

        int eventId = getIntent().getIntExtra("eventId", -1);
        String eventName = getIntent().getStringExtra("eventName");

        userId = getIntent().getIntExtra("userId", -1);
        serverUserId = getIntent().getStringExtra("serverUserId");
        username = getIntent().getStringExtra("username");
        email = getIntent().getStringExtra("email");

        if (eventId != -1) {
            event = databaseHelper.getEventById(eventId);
        } else {
            event = databaseHelper.getEventByName(eventName);
        }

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

        refreshFreePlaces();
        setupExclusiveWindow();
        startExclusiveCountdown();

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
            sendAttendanceToServer(
                    DatabaseHelper.STATUS_INTERESTED,
                    btnInterested,
                    btnAttending
            );
        });

        btnAttending.setOnClickListener(v -> {
            if (event.isExclusive() && !isExclusiveRegistrationOpen()) {
                Toast.makeText(
                        this,
                        "Prozor za prijavu na ekskluzivni dogadjaj je zatvoren.",
                        Toast.LENGTH_SHORT
                ).show();

                setupExclusiveWindow();
                return;
            }

            sendAttendanceToServer(
                    DatabaseHelper.STATUS_ATTENDING,
                    btnInterested,
                    btnAttending
            );
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (event != null && btnAttending != null) {
            setupExclusiveWindow();
            startExclusiveCountdown();
        }
    }

    @Override
    protected void onDestroy() {
        exclusiveHandler.removeCallbacks(exclusiveRunnable);
        super.onDestroy();
    }

    private void startExclusiveCountdown() {
        exclusiveHandler.removeCallbacks(exclusiveRunnable);

        if (event != null && event.isExclusive() && isExclusiveRegistrationOpen()) {
            exclusiveHandler.postDelayed(exclusiveRunnable, 1000);
        }
    }

    private void setupExclusiveWindow() {
        if (!event.isExclusive()) {
            if (txtExclusiveInfo != null) {
                txtExclusiveInfo.setVisibility(View.GONE);
            }

            if (btnAttending != null) {
                btnAttending.setEnabled(true);
            }

            return;
        }

        long expiresAt = event.getExclusiveUntil();

        if (expiresAt == 0 && !TextUtils.isEmpty(event.getServerId())) {
            expiresAt = ExclusiveEventPrefs.getExpiresAt(this);
        }

        long remainingMs = expiresAt - System.currentTimeMillis();

        if (remainingMs > 0) {
            long remainingSeconds = remainingMs / 1000;

            if (txtExclusiveInfo != null) {
                txtExclusiveInfo.setVisibility(View.VISIBLE);
                txtExclusiveInfo.setText(
                        "Ekskluzivni dogadjaj - prijava otvorena jos "
                                + remainingSeconds
                                + " sekundi."
                );
            }

            if (btnAttending != null) {
                btnAttending.setEnabled(true);
            }
        } else {
            if (txtExclusiveInfo != null) {
                txtExclusiveInfo.setVisibility(View.VISIBLE);
                txtExclusiveInfo.setText(
                        "Ekskluzivni dogadjaj - prozor za prijavu je zatvoren."
                );
            }

            if (btnAttending != null) {
                btnAttending.setEnabled(false);
            }
        }
    }

    private boolean isExclusiveRegistrationOpen() {
        if (!event.isExclusive()) {
            return true;
        }

        long expiresAt = event.getExclusiveUntil();

        if (expiresAt == 0 && !TextUtils.isEmpty(event.getServerId())) {
            expiresAt = ExclusiveEventPrefs.getExpiresAt(this);
        }

        return expiresAt > System.currentTimeMillis();
    }

    private void sendAttendanceToServer(String commitment, Button btnInterested, Button btnAttending) {
        if (TextUtils.isEmpty(serverUserId)) {
            Toast.makeText(this, "Nedostaje server ID korisnika.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (event == null || TextUtils.isEmpty(event.getServerId())) {
            Toast.makeText(this, "Ovaj dogadjaj nema server ID.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnInterested.setEnabled(false);
        btnAttending.setEnabled(false);

        new Thread(() -> {
            try {
                JSONObject requestBody = new JSONObject();
                requestBody.put("userId", serverUserId);
                requestBody.put("eventId", event.getServerId());
                requestBody.put("commitment", commitment);

                ApiClient.postJson("/attendance", requestBody);

                if (DatabaseHelper.STATUS_INTERESTED.equals(commitment)) {
                    boolean added = databaseHelper.markInterested(userId, event.getId());

                    runOnUiThread(() -> {
                        btnInterested.setEnabled(true);
                        setupExclusiveWindow();
                        startExclusiveCountdown();

                        if (added) {
                            Toast.makeText(this, "Dodat u zainteresovane.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(
                                    this,
                                    "Dogadjaj je vec u zainteresovanim ili prijavljenim.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });

                } else if (DatabaseHelper.STATUS_ATTENDING.equals(commitment)) {
                    int result = databaseHelper.markAttending(userId, event.getId());

                    runOnUiThread(() -> {
                        btnInterested.setEnabled(true);
                        setupExclusiveWindow();
                        startExclusiveCountdown();

                        if (result == 1) {
                            event = databaseHelper.getEventById(event.getId());
                            refreshFreePlaces();
                            setupExclusiveWindow();
                            startExclusiveCountdown();

                            Toast.makeText(this, "Prijavili ste se na dogadjaj.", Toast.LENGTH_SHORT).show();
                        } else if (result == 0) {
                            Toast.makeText(this, "Vec ste prijavljeni na ovaj dogadjaj.", Toast.LENGTH_SHORT).show();
                        } else if (result == -1) {
                            Toast.makeText(this, "Nema vise slobodnih mesta.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Greska pri prijavi na dogadjaj.", Toast.LENGTH_SHORT).show();
                        }
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();

                runOnUiThread(() -> {
                    btnInterested.setEnabled(true);
                    setupExclusiveWindow();
                    startExclusiveCountdown();

                    if (DatabaseHelper.STATUS_ATTENDING.equals(commitment)) {
                        Toast.makeText(this, "Greska pri prijavi na dogadjaj.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Greska pri dodavanju u zainteresovane.", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).start();
    }

    private void refreshFreePlaces() {
        if (event.isPromoted()) {
            txtDetailsFreePlaces.setVisibility(View.VISIBLE);
            txtDetailsFreePlaces.setText(
                    "Slobodnih mesta: " + event.getFreePlaces() + "/" + event.getCapacity()
            );
        } else {
            txtDetailsFreePlaces.setVisibility(View.GONE);
        }
    }
}