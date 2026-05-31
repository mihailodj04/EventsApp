package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class FriendsFragment extends Fragment {

    private String serverUserId;

    private ListView listFriendsActivity;
    private TextView txtNoFriendsActivity;

    private ArrayAdapter<String> adapter;
    private ArrayList<String> activityMessages;

    public FriendsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_friends, container, false);

        Bundle args = getArguments();

        if (args != null) {
            serverUserId = args.getString("serverUserId");
        }

        listFriendsActivity = view.findViewById(R.id.listFriendsActivity);
        txtNoFriendsActivity = view.findViewById(R.id.txtNoFriendsActivity);

        activityMessages = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.item_friend_activity,
                R.id.txtFriendActivityItem,
                activityMessages
        );

        listFriendsActivity.setAdapter(adapter);

        loadFriendsActivity();

        return view;
    }

    private void loadFriendsActivity() {
        if (TextUtils.isEmpty(serverUserId)) {
            Toast.makeText(requireContext(), "Nedostaje server ID korisnika.", Toast.LENGTH_SHORT).show();
            showEmptyState();
            return;
        }

        new Thread(() -> {
            try {
                JSONArray response = ApiClient.getJsonArray("/friends-activity/" + serverUserId);

                ArrayList<String> messages = new ArrayList<>();

                for (int i = 0; i < response.length(); i++) {
                    JSONObject obj = response.getJSONObject(i);

                    String friendUsername = obj.optString("username", "Unknown");
                    String eventName = obj.optString("eventName", "Unknown");
                    String commitment = obj.optString("commitment", "");

                    String message;

                    if (DatabaseHelper.STATUS_ATTENDING.equals(commitment)) {
                        message = friendUsername + " is also attending " + eventName;
                    } else if (DatabaseHelper.STATUS_INTERESTED.equals(commitment)) {
                        message = friendUsername + " is also interested in " + eventName;
                    } else {
                        message = friendUsername + " has activity on " + eventName;
                    }

                    messages.add(message);
                }

                if (!isAdded()) {
                    return;
                }

                requireActivity().runOnUiThread(() -> {
                    activityMessages.clear();
                    activityMessages.addAll(messages);
                    adapter.notifyDataSetChanged();

                    if (activityMessages.isEmpty()) {
                        showEmptyState();
                    } else {
                        txtNoFriendsActivity.setVisibility(View.GONE);
                        listFriendsActivity.setVisibility(View.VISIBLE);
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();

                if (!isAdded()) {
                    return;
                }

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Greska pri ucitavanju friends aktivnosti.", Toast.LENGTH_SHORT).show();
                    showEmptyState();
                });
            }
        }).start();
    }

    private void showEmptyState() {
        txtNoFriendsActivity.setVisibility(View.VISIBLE);
        listFriendsActivity.setVisibility(View.GONE);
    }
}