package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PasswordActivity extends AppCompatActivity {

    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password);

        EditText etCurrentPassword = findViewById(R.id.etCurrentPassword);
        EditText etNewPassword = findViewById(R.id.etNewPassword);
        Button btnSavePassword = findViewById(R.id.btnSavePassword);

        Bundle bundle = getIntent().getExtras();

        if (bundle != null) {
            username = bundle.getString("username");
        }

        DatabaseHelper databaseHelper = new DatabaseHelper(this);

        btnSavePassword.setOnClickListener(v -> {
            String currentPassword = etCurrentPassword.getText().toString().trim();
            String newPassword = etNewPassword.getText().toString().trim();

            if (TextUtils.isEmpty(currentPassword) || TextUtils.isEmpty(newPassword)) {
                Toast.makeText(PasswordActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (TextUtils.isEmpty(username)) {
                Toast.makeText(PasswordActivity.this, "User data missing", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean changed = databaseHelper.changePassword(username, currentPassword, newPassword);

            if (changed) {
                Toast.makeText(PasswordActivity.this, getString(R.string.password_changed_success), Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(PasswordActivity.this, "Incorrect current password", Toast.LENGTH_SHORT).show();
            }
        });
    }
}