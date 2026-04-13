package mihailo.djurdjevic.eventsapp;

import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        TextView tvProfileUsername = findViewById(R.id.tvProfileUsername);
        TextView tvProfileEmail = findViewById(R.id.tvProfileEmail);
        Bundle bundle = getIntent().getExtras();
        if(bundle != null){
            String username = bundle.getString("username");
            String email = bundle.getString("email");
            if(username != null){
                tvProfileUsername.setText("Username: "+ username);
            }
            if(email!=null){
                tvProfileEmail.setText("Email: "+ email);

            }
        }
    }
}