package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.content.Intent;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import org.json.JSONObject;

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
        CheckBox cbRegisterAdmin = view.findViewById(R.id.cbRegisterAdmin);
        Button btnRegister = view.findViewById(R.id.btnRegister);

        DatabaseHelper databaseHelper = new DatabaseHelper(requireContext());

        btnRegister.setOnClickListener(v -> {
            String username = etRegisterUsername.getText().toString().trim();
            String email = etRegisterEmail.getText().toString().trim();
            String password = etRegisterPassword.getText().toString().trim();
            boolean isAdmin = cbRegisterAdmin.isChecked();

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(getActivity(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            btnRegister.setEnabled(false);

            new Thread(() -> {
                try {
                    JSONObject requestBody = new JSONObject();
                    requestBody.put("username", username);
                    requestBody.put("password", password);
                    requestBody.put("email", email);
                    requestBody.put("isAdmin", isAdmin);

                    JSONObject response = ApiClient.postJson("/users", requestBody);

                    String serverId = response.getString("_id");
                    String responseUsername = response.getString("username");
                    String responseEmail = response.getString("email");
                    boolean responseIsAdmin = response.optBoolean("isAdmin", false);

                    boolean localSaveSuccess = databaseHelper.registerUserFromServer(
                            serverId,
                            responseUsername,
                            responseEmail,
                            password,
                            responseIsAdmin
                    );

                    if (!localSaveSuccess) {
                        throw new Exception("Local database save failed.");
                    }

                    int userId = databaseHelper.getUserId(responseUsername);

                    if (!isAdded()) {
                        return;
                    }

                    requireActivity().runOnUiThread(() -> {
                        btnRegister.setEnabled(true);

                        Intent intent = new Intent(getActivity(), EventsActivity.class);
                        Bundle bundle = new Bundle();

                        bundle.putInt("userId", userId);
                        bundle.putString("serverUserId", serverId);
                        bundle.putString("username", responseUsername);
                        bundle.putString("email", responseEmail);
                        bundle.putBoolean("isAdmin", responseIsAdmin);

                        intent.putExtras(bundle);
                        startActivity(intent);
                    });

                } catch (Exception e) {
                    e.printStackTrace();

                    if (!isAdded()) {
                        return;
                    }

                    requireActivity().runOnUiThread(() -> {
                        btnRegister.setEnabled(true);
                        Toast.makeText(getActivity(), "Registration failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            }).start();
        });

        return view;
    }
}