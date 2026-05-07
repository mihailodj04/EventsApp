package mihailo.djurdjevic.eventsApp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class EventsFragment extends Fragment {

    private EventAdapter adapter;

    public EventsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_events, container, false);

        ListView listEvents = view.findViewById(R.id.listEvents);

        Button btnAll = view.findViewById(R.id.btnAll);
        Button btnParty = view.findViewById(R.id.btnParty);
        Button btnFestival = view.findViewById(R.id.btnFestival);
        Button btnTheater = view.findViewById(R.id.btnTheater);
        Button btnConcert = view.findViewById(R.id.btnConcert);
        Button btnAddEvent = view.findViewById(R.id.btnAddEvent);

        adapter = new EventAdapter(requireActivity(), AppData.getSortedEvents());
        listEvents.setAdapter(adapter);

        btnAll.setOnClickListener(v ->
                adapter.setEvents(AppData.getSortedEvents())
        );

        btnParty.setOnClickListener(v ->
                adapter.setEvents(AppData.getSortedEventsByCategory("Party"))
        );

        btnFestival.setOnClickListener(v ->
                adapter.setEvents(AppData.getSortedEventsByCategory("Festival"))
        );

        btnTheater.setOnClickListener(v ->
                adapter.setEvents(AppData.getSortedEventsByCategory("Stand-Up & Theater"))
        );

        btnConcert.setOnClickListener(v ->
                adapter.setEvents(AppData.getSortedEventsByCategory("Concert"))
        );

       // btnAddEvent.setOnClickListener(v -> {
       //     Intent intent = new Intent(requireActivity(), CreateEventActivity.class);
       //     startActivity(intent);
       // });

        return view;
    }
}