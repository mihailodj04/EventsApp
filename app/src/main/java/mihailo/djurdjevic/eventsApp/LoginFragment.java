package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.content.Intent;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import org.json.JSONObject;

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

            btnLogin.setEnabled(false);

            new Thread(() -> {
                try {
                    JSONObject requestBody = new JSONObject();
                    requestBody.put("username", username);
                    requestBody.put("password", password);

                    JSONObject response = ApiClient.postJson("/login", requestBody);

                    String serverId = response.getString("_id");
                    String responseUsername = response.getString("username");
                    String responseEmail = response.getString("email");
                    boolean responseIsAdmin = response.optBoolean("isAdmin", false);

                    boolean localSaveSuccess = databaseHelper.saveUserFromServer(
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
                        btnLogin.setEnabled(true);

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
                        btnLogin.setEnabled(true);
                        Toast.makeText(getActivity(), "Invalid username or password", Toast.LENGTH_SHORT).show();
                    });
                }
            }).start();
        });

        return view;
    }
}