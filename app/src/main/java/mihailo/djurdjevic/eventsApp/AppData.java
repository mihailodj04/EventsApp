package mihailo.djurdjevic.eventsApp;

import java.util.ArrayList;
import java.util.Collections;

public class AppData {

    public static ArrayList<Event> allEvents = new ArrayList<>();
    public static ArrayList<Event> interestedEvents = new ArrayList<>();
    public static ArrayList<Event> attendingEvents = new ArrayList<>();

    static {

        Event e1 = EventFactory.createPromotedEvent(
                "EXIT Festival",
                "Najveci muzicki festival u regionu sa brojnim domacim i stranim izvodjacima.",
                "Petrovaradin, Novi Sad",
                "15.07.2026 18:00",
                "Festival",
                R.drawable.exit,
                50000
        );
        e1.setAttendingCount(0);

        Event e2 = EventFactory.createPromotedEvent(
                "Neon Party",
                "Velika nocna zurka sa DJ programom i specijalnim svetlosnim efektima.",
                "Stark Arena, Beograd",
                "10.06.2026 22:00",
                "Party",
                R.drawable.musiclogo,
                200
        );
        e2.setAttendingCount(0);

        Event e3 = EventFactory.createPromotedEvent(
                "Balkan Music Fest",
                "Specijalni festival popularne muzike sa vise bina.",
                "Usce, Beograd",
                "21.08.2026 17:00",
                "Festival",
                R.drawable.musiclogo,
                10000
        );
        e3.setAttendingCount(0);

        Event e4 = EventFactory.createRegularEvent(
                "Beer Fest",
                "Festival piva, muzike i dobre atmosfere.",
                "Usce, Beograd",
                "12.08.2026 16:00",
                "Festival",
                R.drawable.beer
        );

        Event e5 = EventFactory.createRegularEvent(
                "Hamlet",
                "Pozorisna predstava po cuvenom Sekspirovom delu.",
                "JDP, Beograd",
                "01.03.2025 19:30",
                "Stand-Up & Theater",
                R.drawable.party
        );

        Event e6 = EventFactory.createRegularEvent(
                "Filharmonija",
                "Koncert klasicne muzike u izvodjenju Beogradske filharmonije.",
                "Kolarac, Beograd",
                "11.06.2026 19:00",
                "Concert",
                R.drawable.party
        );

        Event e7 = EventFactory.createRegularEvent(
                "Stand Up Night",
                "Vece stand-up komedije sa poznatim komicarima.",
                "Dom omladine, Beograd",
                "20.05.2026 20:00",
                "Stand-Up & Theater",
                R.drawable.standup
        );

        Event e8 = EventFactory.createRegularEvent(
                "Art Expo",
                "Izlozba savremene umetnosti i fotografije.",
                "Galerija Matice srpske, Novi Sad",
                "05.09.2026 12:00",
                "Exhibition",
                R.drawable.party
        );

        Event e9 = EventFactory.createRegularEvent(
                "Rock Concert",
                "Koncert domacih rock bendova.",
                "Hala sportova, Pancevo",
                "25.06.2026 21:00",
                "Concert",
                R.drawable.party
        );

        Event e10 = EventFactory.createRegularEvent(
                "Retro Party",
                "Zurke sa hitovima osamdesetih i devedesetih.",
                "Klub Fest, Zemun",
                "18.05.2026 22:00",
                "Party",
                R.drawable.musiclogo
        );

        Event e11 = EventFactory.createRegularEvent(
                "Museum Night",
                "Noc muzeja sa specijalnim vodjenim turama.",
                "Narodni muzej, Beograd",
                "02.02.2025 18:00",
                "Exhibition",
                R.drawable.party
        );

        Event e12 = EventFactory.createRegularEvent(
                "Jazz Evening",
                "Vece jazz muzike u intimnoj atmosferi.",
                "Jazz Basta, Beograd",
                "30.04.2025 20:30",
                "Concert",
                R.drawable.party
        );

        Event e13 = EventFactory.createRegularEvent(
                "Food Festival",
                "Festival hrane sa domacim i internacionalnim specijalitetima.",
                "Kej, Novi Sad",
                "19.07.2026 13:00",
                "Festival",
                R.drawable.party
        );

        Event e14 = EventFactory.createRegularEvent(
                "Comedy Show",
                "Pozorisno-komicni program za sve generacije.",
                "Pozoriste na Terazijama, Beograd",
                "28.03.2025 20:00",
                "Stand-Up & Theater",
                R.drawable.standup
        );

        Event e15 = EventFactory.createRegularEvent(
                "Tech Exhibition",
                "Izlozba novih tehnologija i uredjaja.",
                "Sajam, Beograd",
                "22.09.2026 10:00",
                "Exhibition",
                R.drawable.party
        );

        Event e16 = EventFactory.createRegularEvent(
                "Summer Party",
                "Letnja zurka na otvorenom.",
                "Ada Ciganlija, Beograd",
                "01.07.2026 21:00",
                "Party",
                R.drawable.party
        );

        Event e17 = EventFactory.createRegularEvent(
                "Acoustic Night",
                "Akusticni koncert mladih izvodjaca.",
                "KC Grad, Beograd",
                "17.10.2026 20:00",
                "Concert",
                R.drawable.party
        );

        Event e18 = EventFactory.createRegularEvent(
                "Street Art Expo",
                "Izlozba ulicne umetnosti i grafita.",
                "Dorcol Platz, Beograd",
                "14.01.2025 14:00",
                "Exhibition",
                R.drawable.party
        );

        allEvents.add(e1);
        allEvents.add(e2);
        allEvents.add(e3);
        allEvents.add(e4);
        allEvents.add(e5);
        allEvents.add(e6);
        allEvents.add(e7);
        allEvents.add(e8);
        allEvents.add(e9);
        allEvents.add(e10);
        allEvents.add(e11);
        allEvents.add(e12);
        allEvents.add(e13);
        allEvents.add(e14);
        allEvents.add(e15);
        allEvents.add(e16);
        allEvents.add(e17);
        allEvents.add(e18);

        interestedEvents.add(e1);
        interestedEvents.add(e4);
        interestedEvents.add(e8);
        interestedEvents.add(e10);
        interestedEvents.add(e15);

        addDefaultAttendingEvent(e2);
        addDefaultAttendingEvent(e5);
        addDefaultAttendingEvent(e6);
        addDefaultAttendingEvent(e11);
        addDefaultAttendingEvent(e12);
        addDefaultAttendingEvent(e14);
        addDefaultAttendingEvent(e16);
        addDefaultAttendingEvent(e18);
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
    private static void addDefaultAttendingEvent(Event event) {
        if (!attendingEvents.contains(event)) {
            attendingEvents.add(event);

            if (event.isPromoted()) {
                event.setAttendingCount(event.getAttendingCount() + 1);
            }
        }
    }
}