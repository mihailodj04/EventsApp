package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class EventsActivity extends AppCompatActivity {

    private String username;
    private String email;
    private String password;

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
            username = bundle.getString("username");
            email = bundle.getString("email");
            password = bundle.getString("password");

            if(username != null){
                tvUsername.setText(username);
            }

        }
        getSupportFragmentManager().beginTransaction().replace(R.id.eventsFragmentContainer,new EventsFragment()).commit();
        btnEvents.setOnClickListener(v->getSupportFragmentManager().beginTransaction().replace(R.id.eventsFragmentContainer,new EventsFragment()).commit());
        btnMyEvents.setOnClickListener(v->{
            MyEventsFragment myEventsFragment = new MyEventsFragment();
            Bundle fragmentBundle = new Bundle();
            fragmentBundle.putString("username",username);
            fragmentBundle.putString("email",email);
            fragmentBundle.putString("password",password);
            myEventsFragment.setArguments(fragmentBundle);
            getSupportFragmentManager().beginTransaction().replace(R.id.eventsFragmentContainer,myEventsFragment).commit();

        });

    }
}