package mihailo.djurdjevic.eventsApp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        TextView tvProfileUsername = findViewById(R.id.tvProfileUsername);
        TextView tvProfileEmail = findViewById(R.id.tvProfileEmail);
        Button btnPassword = findViewById(R.id.btnPassword);
        Button btnEndSession = findViewById(R.id.btnEndSession);
        Bundle bundle = getIntent().getExtras();
        if(bundle != null){
            String username = bundle.getString("username");
            String email = bundle.getString("email");
            if(username != null){
                tvProfileUsername.setText(username);
            }
            if(email!=null){
                tvProfileEmail.setText(email);

            }
        }
        btnPassword.setOnClickListener(v->{
            Intent intent = new Intent(ProfileActivity.this,PasswordActivity.class);
            Bundle currentBundle = getIntent().getExtras();
            if (currentBundle != null) {
                String password = currentBundle.getString("password");

                Bundle newBundle = new Bundle();
                newBundle.putString("password", password);
                intent.putExtras(newBundle);
            }
            startActivity(intent);
        });
        btnEndSession.setOnClickListener(v->{
            Intent intent = new Intent(ProfileActivity.this,LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}