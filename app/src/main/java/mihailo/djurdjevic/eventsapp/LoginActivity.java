package mihailo.djurdjevic.eventsapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Button btnLoginStart = findViewById(R.id.btnLoginStart);
        Button btnRegisterStart = findViewById(R.id.btnRegisterStart);
        LinearLayout startButtonsLayout = findViewById(R.id.startButtonsLayout);

        btnLoginStart.setOnClickListener(v -> {
            startButtonsLayout.setVisibility(View.GONE);

            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new LoginFragment())
                    .addToBackStack(null)
                    .commit();
        });

        btnRegisterStart.setOnClickListener(v -> {
            startButtonsLayout.setVisibility(View.GONE);

            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new RegisterFragment())
                    .addToBackStack(null)
                    .commit();
        });
    }
}