package mihailo.djurdjevic.eventsApp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private String username;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TextView tvProfileUsername = findViewById(R.id.tvProfileUsername);
        TextView tvProfileEmail = findViewById(R.id.tvProfileEmail);
        Button btnPassword = findViewById(R.id.btnPassword);
        Button btnEndSession = findViewById(R.id.btnEndSession);

        Bundle bundle = getIntent().getExtras();

        if (bundle != null) {
            username = bundle.getString("username");
            email = bundle.getString("email");

            if (username != null) {
                tvProfileUsername.setText(username);
            }

            if (email != null) {
                tvProfileEmail.setText(email);
            }
        }

        btnPassword.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, PasswordActivity.class);
            intent.putExtra("username", username);
            startActivity(intent);
        });

        btnEndSession.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}