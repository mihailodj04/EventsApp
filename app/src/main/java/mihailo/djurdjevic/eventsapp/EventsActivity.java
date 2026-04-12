package mihailo.djurdjevic.eventsapp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class EventsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);
        TextView tvWelcome = findViewById(R.id.tvWelcome);
        Bundle bundle = getIntent().getExtras();
        if(bundle != null){
            String username = bundle.getString("username");
            String email = bundle.getString("email");

            if(username != null){
                tvWelcome.setText(getString(R.string.welcome_message,username));
            }

        }
    }
}