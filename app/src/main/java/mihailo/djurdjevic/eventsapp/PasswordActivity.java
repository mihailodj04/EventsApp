package mihailo.djurdjevic.eventsapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password);
        EditText etCurrentPassword = findViewById(R.id.etCurrentPassword);
        EditText etNewPassword = findViewById(R.id.etNewPassword);
        Button btnSavePassword = findViewById(R.id.btnSavePassword);

        btnSavePassword.setOnClickListener(v->{
            String currentPassword = etCurrentPassword.getText().toString().trim();
            String newPassword = etNewPassword.getText().toString().trim();
            if(TextUtils.isEmpty(currentPassword)||TextUtils.isEmpty(newPassword)){
                Toast.makeText(PasswordActivity.this,"Popunite sva polja", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(PasswordActivity.this,getString(R.string.password_changed_success),Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}