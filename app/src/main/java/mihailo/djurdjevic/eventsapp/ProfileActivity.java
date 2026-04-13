package mihailo.djurdjevic.eventsapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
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
        Button btnPassword = findViewById(R.id.btnPassword);
        Button btnEndSessin = findViewById(R.id.btnEndSession);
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
        btnPassword.setOnClickListener(v->{
            Intent intent = new Intent(ProfileActivity.this,PasswordActivity.class);
            startActivity(intent);
        });
        btnEndSessin.setOnClickListener(v->{
            Intent intent = new Intent(ProfileActivity.this,LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}