package mihailo.djurdjevic.eventsapp;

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
                    startActivity(intent);
        } );

        return view;
    }
}