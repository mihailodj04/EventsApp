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

public class RegisterFragment extends Fragment {

    public RegisterFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_register, container, false);

        EditText etRegisterUsername = view.findViewById(R.id.etRegisterUsername);
        EditText etRegisterEmail = view.findViewById(R.id.etRegisterEmail);
        EditText etRegisterPassword = view.findViewById(R.id.etRegisterPassword);
        Button btnRegister = view.findViewById(R.id.btnRegister);

        DatabaseHelper databaseHelper = new DatabaseHelper(requireContext());

        btnRegister.setOnClickListener(v -> {
            String username = etRegisterUsername.getText().toString().trim();
            String email = etRegisterEmail.getText().toString().trim();
            String password = etRegisterPassword.getText().toString().trim();

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(getActivity(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean registerSuccess = databaseHelper.registerUser(username, email, password);

            if (registerSuccess) {
                int userId = databaseHelper.getUserId(username);

                Intent intent = new Intent(getActivity(), EventsActivity.class);
                Bundle bundle = new Bundle();
                bundle.putInt("userId", userId);
                bundle.putString("username", username);
                bundle.putString("email", email);
                intent.putExtras(bundle);
                startActivity(intent);
            } else {
                Toast.makeText(getActivity(), "Username or email already exists", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
}