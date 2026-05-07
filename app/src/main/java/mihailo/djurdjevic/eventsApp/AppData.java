package mihailo.djurdjevic.eventsApp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class AppData {

    public static ArrayList<Event> allEvents = new ArrayList<>();
    public static ArrayList<Event> interestedEvents = new ArrayList<>();
    public static ArrayList<Event> attendingEvents = new ArrayList<>();

    static {

        Event e1 = EventFactory.createPromotedEvent(
                "EXIT Festival",
                "Najveci muzicki festival",
                "Petrovaradin, Novi Sad",
                "15.07.2026 18:00",
                "Festival",
                R.drawable.ic_launcher_foreground,
                50000
        );

        e1.setAttendingCount(1200);

        Event e2 = EventFactory.createPromotedEvent(
                "Neon Party",
                "Najveca zurka leta",
                "Stark Arena, Beograd",
                "10.05.2026 22:00",
                "Party",
                R.drawable.ic_launcher_foreground,
                200
        );

        e2.setAttendingCount(50);

        Event e3 = EventFactory.createRegularEvent(
                "Beer Fest",
                "Festival piva",
                "Usce, Beograd",
                "12.08.2026 16:00",
                "Festival",
                R.drawable.ic_launcher_foreground
        );

        Event e4 = EventFactory.createRegularEvent(
                "Hamlet",
                "Pozorisna predstava",
                "JDP, Beograd",
                "01.03.2025 19:30",
                "Stand-Up & Theater",
                R.drawable.ic_launcher_foreground
        );

        Event e5 = EventFactory.createRegularEvent(
                "Filharmonija",
                "Koncert klasicne muzike",
                "Kolarac, Beograd",
                "11.05.2026 19:00",
                "Concert",
                R.drawable.ic_launcher_foreground
        );

        allEvents.add(e1);
        allEvents.add(e2);
        allEvents.add(e3);
        allEvents.add(e4);
        allEvents.add(e5);

        //interestedEvents.add(e1);
        //interestedEvents.add(e3);

        attendingEvents.add(e2);
        attendingEvents.add(e4);
        attendingEvents.add(e5);
    }

    public static ArrayList<Event> getSortedEvents() {

        ArrayList<Event> sorted = new ArrayList<>(allEvents);

        Collections.sort(sorted, (e1, e2) -> {
            if (e1.isPromoted() && !e2.isPromoted()) {
                return -1;
            }

            if (!e1.isPromoted() && e2.isPromoted()) {
                return 1;
            }

            return 0;
        });

        return sorted;
    }

    public static ArrayList<Event> getSortedEventsByCategory(String category) {

        ArrayList<Event> filtered = new ArrayList<>();

        for (Event event : allEvents) {

            if (event.getCategory().equals(category)) {
                filtered.add(event);
            }
        }

        Collections.sort(filtered, (e1, e2) -> {
            if (e1.isPromoted() && !e2.isPromoted()) {
                return -1;
            }

            if (!e1.isPromoted() && e2.isPromoted()) {
                return 1;
            }

            return 0;
        });

        return filtered;
    }

    public static Event findByName(String name) {

        for (Event event : allEvents) {

            if (event.getName().equals(name)) {
                return event;
            }
        }

        return null;
    }
}