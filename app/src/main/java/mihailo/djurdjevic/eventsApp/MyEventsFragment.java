package mihailo.djurdjevic.eventsApp;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Intent;
import android.widget.Button;


public class MyEventsFragment extends Fragment {

    public MyEventsFragment() {
        // Required empty public constructor
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_events,container,false);
        Button btnInterested = view.findViewById(R.id.btnInterestedEvents);
        Button btnAttending = view.findViewById(R.id.btnAttendingEvents);
        Button btnProfile = view.findViewById(R.id.btnMyProfile);
        btnInterested.setOnClickListener(v->{
            Intent intent = new Intent(getActivity(), InterestedEventsActivity.class);
            startActivity(intent);
        });
        btnAttending.setOnClickListener(v->{
            Intent intent = new Intent(getActivity(),AttendingEventsActivity.class);
            startActivity(intent);
        });
        btnProfile.setOnClickListener(v-> {
            Intent intent = new Intent(getActivity(),ProfileActivity.class);
                    Bundle args = getArguments();
                    if(args != null){
                        String username = args.getString("username");
                        String email = args.getString("email");
                        String password = args.getString("password");
                        Bundle bundle = new Bundle();
                        bundle.putString("username",username);
                        bundle.putString("email",email);
                        bundle.putString("password",password);
                        intent.putExtras(bundle);
                    }
                    startActivity(intent);

        } );

        return view;
    }
}