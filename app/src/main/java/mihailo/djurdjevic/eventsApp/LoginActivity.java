package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

public class LoginActivity extends AppCompatActivity {

    private LinearLayout startButtonsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Button btnLoginStart = findViewById(R.id.btnLoginStart);
        Button btnRegisterStart = findViewById(R.id.btnRegisterStart);
        startButtonsLayout = findViewById(R.id.startButtonsLayout);

        btnLoginStart.setOnClickListener(v -> {
            startButtonsLayout.setVisibility(View.GONE);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new LoginFragment())
                    .commit();
        });

        btnRegisterStart.setOnClickListener(v -> {
            startButtonsLayout.setVisibility(View.GONE);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new RegisterFragment())
                    .commit();
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (startButtonsLayout.getVisibility() == View.GONE) {
                    Fragment fragment = getSupportFragmentManager()
                            .findFragmentById(R.id.fragmentContainer);

                    if (fragment != null) {
                        getSupportFragmentManager()
                                .beginTransaction()
                                .remove(fragment)
                                .commit();
                    }

                    startButtonsLayout.setVisibility(View.VISIBLE);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }
}