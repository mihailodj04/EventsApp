package mihailo.djurdjevic.eventsapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class EventsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);
        TextView tvWelcome = findViewById(R.id.tvWelcome);
        TextView tvUsername = findViewById(R.id.tvUsername);
        Button btnEvents = findViewById(R.id.btnEvents);
        Button btnMyEvents = findViewById(R.id.btnMyEvents);

        Bundle bundle = getIntent().getExtras();
        if(bundle != null){
            String username = bundle.getString("username");
            String email = bundle.getString("email");

            if(username != null){
                tvUsername.setText(username);
            }

        }
        getSupportFragmentManager().beginTransaction().replace(R.id.eventsFragmentContainer,new EventsFragment()).commit();
        btnEvents.setOnClickListener(v->getSupportFragmentManager().beginTransaction().replace(R.id.eventsFragmentContainer,new EventsFragment()).commit());
        btnMyEvents.setOnClickListener(v->getSupportFragmentManager().beginTransaction().replace(R.id.eventsFragmentContainer,new MyEventsFragment()).commit());

    }
}