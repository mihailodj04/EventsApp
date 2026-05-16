package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.content.Intent;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class LoginFragment extends Fragment {

    public LoginFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_login, container, false);

        EditText etLoginUsername = view.findViewById(R.id.etLoginUsername);
        EditText etLoginPassword = view.findViewById(R.id.etLoginPassword);
        Button btnLogin = view.findViewById(R.id.btnLogin);

        DatabaseHelper databaseHelper = new DatabaseHelper(requireContext());

        btnLogin.setOnClickListener(v -> {
            String username = etLoginUsername.getText().toString().trim();
            String password = etLoginPassword.getText().toString().trim();

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                Toast.makeText(getActivity(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean loginSuccess = databaseHelper.loginUser(username, password);

            if (loginSuccess) {
                String email = databaseHelper.getUserEmail(username);
                int userId = databaseHelper.getUserId(username);

                Intent intent = new Intent(getActivity(), EventsActivity.class);
                Bundle bundle = new Bundle();
                bundle.putInt("userId", userId);
                bundle.putString("username", username);
                bundle.putString("email", email);
                intent.putExtras(bundle);
                startActivity(intent);
            } else {
                Toast.makeText(getActivity(), "Invalid username or password", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
}