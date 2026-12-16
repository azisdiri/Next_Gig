package com.example.nextgig.data;

import com.example.nextgig.R;
import com.example.nextgig.model.Artist;
import com.example.nextgig.model.Event;
import com.example.nextgig.model.Venue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EventRepository {
    private static EventRepository instance;

    private final List<Artist> artists = new ArrayList<>();
    private final List<Venue> venues = new ArrayList<>();
    private final List<Event> events = new ArrayList<>();

    private EventRepository() {
        loadMockData();
    }

    public static synchronized EventRepository getInstance() {
        if (instance == null) {
            instance = new EventRepository();
        }
        return instance;
    }

    private void loadMockData() {
        // Artists (Demo)
        artists.add(new Artist("art_1", "Trio Andalou", "Traditional and modern Andalusian fusion music.", "Jazz / Fusion", "Tunis", R.drawable.ic_launcher_background));
        artists.add(new Artist("art_2", "The Monoliths", "Alternative rock band from the Tunisian underground scene.", "Rock", "Tunis", R.drawable.ic_launcher_background));
        artists.add(new Artist("art_3", "Malouf El Medina", "Classical Tunisian Malouf orchestra.", "Malouf", "Sousse", R.drawable.ic_launcher_background));
        artists.add(new Artist("art_4", "Carthage Electronic", "Electronic live set mixing oriental scales and techno beats.", "Electro", "Hammamet", R.drawable.ic_launcher_background));

        // Venues (Demo)
        venues.add(new Venue("venue_1", "Le Café Métropole", "Cozy café hosting live jazz and acoustic nights.", "Avenue Habib Bourguiba", "Tunis", "Tunis", 36.8065, 10.1815, 150, R.drawable.ic_launcher_background));
        venues.add(new Venue("venue_2", "Dar El Marsa", "Cultural seaside venue known for alternative rock and indie acts.", "Corniche de La Marsa", "La Marsa", "Tunis", 36.8782, 10.3263, 200, R.drawable.ic_launcher_background));
        venues.add(new Venue("venue_3", "Sousse Cultural Space", "A vibrant hub for traditional and contemporary Tunisian arts.", "Boulevard 14 Janvier", "Sousse", "Sousse", 35.8256, 10.6369, 300, R.drawable.ic_launcher_background));
        venues.add(new Venue("venue_4", "Hammamet Open Air Theatre", "Scenic open-air stage by the Mediterranean.", "Zone Touristique", "Hammamet", "Nabeul", 36.4000, 10.6167, 500, R.drawable.ic_launcher_background));
        venues.add(new Venue("venue_5", "Bizerte Kasbah Stage", "Historic venue overlooking the old port of Bizerte.", "Old Port", "Bizerte", "Bizerte", 37.2744, 9.8739, 250, R.drawable.ic_launcher_background));

        // Events (Demo with dynamic future dates)
        long now = System.currentTimeMillis();
        long dayMillis = 86400000L;

        events.add(new Event(
                "evt_1",
                "Jazz Night (Demo)",
                "An unforgettable evening of Andalusian jazz fusion in the heart of Tunis. Demo event.",
                "art_1",
                "venue_1",
                "Jazz",
                now + (2 * dayMillis),
                25.0
        ));

        events.add(new Event(
                "evt_2",
                "Rock Underground Live (Demo)",
                "Loud guitars and energetic performance by The Monoliths. Demo event.",
                "art_2",
                "venue_2",
                "Rock",
                now + (4 * dayMillis),
                20.0
        ));

        events.add(new Event(
                "evt_3",
                "Malouf Heritage Concert (Demo)",
                "Experience the rich classical heritage of Tunisian Malouf. Demo event.",
                "art_3",
                "venue_3",
                "Malouf",
                now + (7 * dayMillis),
                15.0
        ));

        events.add(new Event(
                "evt_4",
                "Electronic Sunset Session (Demo)",
                "Electro beats overlooking the Mediterranean sea in Hammamet. Demo event.",
                "art_4",
                "venue_4",
                "Electro",
                now + (10 * dayMillis),
                30.0
        ));

        events.add(new Event(
                "evt_5",
                "Bizerte Seaside Acoustics (Demo)",
                "Acoustic sessions by the old port of Bizerte. Demo event.",
                "art_1",
                "venue_5",
                "Acoustic",
                now + (14 * dayMillis),
                10.0
        ));
    }

    public List<Event> getAllEvents() {
        return new ArrayList<>(events);
    }

    public List<Event> getUpcomingEvents() {
        long now = System.currentTimeMillis();
        List<Event> upcoming = new ArrayList<>();
        for (Event event : events) {
            if (event.getStartTimeMillis() >= now) {
                upcoming.add(event);
            }
        }
        return upcoming;
    }

    public Event getEventById(String id) {
        if (id == null) return null;
        for (Event event : events) {
            if (event.getId().equals(id)) {
                return event;
            }
        }
        return null;
    }

    public Artist getArtistById(String artistId) {
        if (artistId == null) return null;
        for (Artist artist : artists) {
            if (artist.getId().equals(artistId)) {
                return artist;
            }
        }
        return null;
    }

    public Venue getVenueById(String venueId) {
        if (venueId == null) return null;
        for (Venue venue : venues) {
            if (venue.getId().equals(venueId)) {
                return venue;
            }
        }
        return null;
    }

    public List<String> getAvailableGenres() {
        List<String> genres = new ArrayList<>();
        for (Event event : events) {
            if (event.getGenre() != null && !genres.contains(event.getGenre())) {
                genres.add(event.getGenre());
            }
        }
        return genres;
    }

    public List<String> getAvailableCities() {
        List<String> cities = new ArrayList<>();
        for (Venue venue : venues) {
            if (venue.getCity() != null && !cities.contains(venue.getCity())) {
                cities.add(venue.getCity());
            }
        }
        return cities;
    }

    public List<Event> searchAndFilter(String query, String genre, String city) {
        List<Event> result = new ArrayList<>();
        String lowerQuery = (query != null) ? query.trim().toLowerCase(Locale.ROOT) : "";

        for (Event event : events) {
            boolean matchesQuery = true;
            if (!lowerQuery.isEmpty()) {
                boolean titleMatch = event.getTitle().toLowerCase(Locale.ROOT).contains(lowerQuery);
                Artist artist = getArtistById(event.getArtistId());
                boolean artistMatch = artist != null && artist.getName().toLowerCase(Locale.ROOT).contains(lowerQuery);
                matchesQuery = titleMatch || artistMatch;
            }

            boolean matchesGenre = true;
            if (genre != null && !genre.isEmpty()) {
                matchesGenre = event.getGenre().equalsIgnoreCase(genre);
            }

            boolean matchesCity = true;
            if (city != null && !city.isEmpty()) {
                Venue venue = getVenueById(event.getVenueId());
                matchesCity = venue != null && venue.getCity().equalsIgnoreCase(city);
            }

            if (matchesQuery && matchesGenre && matchesCity) {
                result.add(event);
            }
        }
        return result;
    }
}
