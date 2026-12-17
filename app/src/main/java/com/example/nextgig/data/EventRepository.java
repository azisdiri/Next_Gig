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
        // Artists (Demo with restored PNG image assets)
        artists.add(new Artist("art_1", "Trio Andalou", "Traditional and modern Andalusian fusion music.", "Jazz / Fusion", "Tunis", R.drawable.artist_trio_andalou));
        artists.add(new Artist("art_2", "The Monoliths", "Alternative rock band from the Tunisian underground scene.", "Rock", "Tunis", R.drawable.artist_monoliths));
        artists.add(new Artist("art_3", "Malouf El Medina", "Classical Tunisian Malouf orchestra.", "Malouf", "Sousse", R.drawable.artist_malouf_el_medina));
        artists.add(new Artist("art_4", "Carthage Electronic", "Electronic live set mixing oriental scales and techno beats.", "Electro", "Hammamet", R.drawable.artist_carthage_electronic));

        // Venues (Demo with integrated PNG venue images)
        venues.add(new Venue("venue_1", "Le Café Métropole", "Cozy café hosting live jazz and acoustic nights.", "Avenue Habib Bourguiba", "Tunis", "Tunis", 36.8065, 10.1815, 150, R.drawable.venue_cafe_metropole));
        venues.add(new Venue("venue_2", "Dar El Marsa", "Cultural seaside venue known for alternative rock and indie acts.", "Corniche de La Marsa", "La Marsa", "Tunis", 36.8782, 10.3263, 200, R.drawable.venue_dar_el_marsa));
        venues.add(new Venue("venue_3", "Sousse Cultural Space", "A vibrant hub for traditional and contemporary Tunisian arts.", "Boulevard 14 Janvier", "Sousse", "Sousse", 35.8256, 10.6369, 300, R.drawable.venue_sousse_cultural_space));
        venues.add(new Venue("venue_4", "Hammamet Open Air Theatre", "Scenic open-air stage by the Mediterranean.", "Zone Touristique", "Hammamet", "Nabeul", 36.4000, 10.6167, 500, R.drawable.venue_hammamet_open_air));
        venues.add(new Venue("venue_5", "Bizerte Kasbah Stage", "Historic venue overlooking the old port of Bizerte.", "Old Port", "Bizerte", "Bizerte", 37.2744, 9.8739, 250, R.drawable.venue_bizerte_kasbah_stage));

        // Events (Demo with restored PNG poster assets)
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
                25.0,
                R.drawable.poster_jazz_night
        ));

        events.add(new Event(
                "evt_2",
                "Rock Underground Live (Demo)",
                "Loud guitars and energetic performance by The Monoliths. Demo event.",
                "art_2",
                "venue_2",
                "Rock",
                now + (4 * dayMillis),
                20.0,
                R.drawable.poster_rock_underground
        ));

        events.add(new Event(
                "evt_3",
                "Malouf Heritage Concert (Demo)",
                "Experience the rich classical heritage of Tunisian Malouf. Demo event.",
                "art_3",
                "venue_3",
                "Malouf",
                now + (7 * dayMillis),
                15.0,
                R.drawable.poster_malouf_heritage
        ));

        events.add(new Event(
                "evt_4",
                "Electronic Sunset Session (Demo)",
                "Electro beats overlooking the Mediterranean sea in Hammamet. Demo event.",
                "art_4",
                "venue_4",
                "Electro",
                now + (10 * dayMillis),
                30.0,
                R.drawable.poster_electronic_sunset
        ));

        events.add(new Event(
                "evt_5",
                "Bizerte Seaside Acoustics (Demo)",
                "Acoustic sessions by the old port of Bizerte. Demo event.",
                "art_1",
                "venue_5",
                "Acoustic",
                now + (14 * dayMillis),
                10.0,
                R.drawable.poster_bizerte_acoustics
        ));
    }

    public void addArtists(List<Artist> newArtists) {
        if (newArtists == null) return;
        for (Artist artist : newArtists) {
            addArtist(artist);
        }
    }

    public void addVenues(List<Venue> newVenues) {
        if (newVenues == null) return;
        for (Venue venue : newVenues) {
            addVenue(venue);
        }
    }

    public void addEvents(List<Event> newEvents) {
        if (newEvents == null) return;
        for (Event event : newEvents) {
            addEvent(event);
        }
    }

    public void addArtist(Artist artist) {
        if (artist == null) return;
        boolean exists = false;
        for (Artist existing : artists) {
            if (existing.getId().equals(artist.getId())) {
                exists = true;
                break;
            }
        }
        if (!exists) {
            artists.add(artist);
        }
    }

    public void addVenue(Venue venue) {
        if (venue == null) return;
        boolean exists = false;
        for (Venue existing : venues) {
            if (existing.getId().equals(venue.getId())) {
                exists = true;
                break;
            }
        }
        if (!exists) {
            venues.add(venue);
        }
    }

    public void addEvent(Event event) {
        if (event == null) return;
        boolean exists = false;
        for (Event existing : events) {
            if (existing.getId().equals(event.getId())) {
                exists = true;
                break;
            }
        }
        if (!exists) {
            events.add(event);
        }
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

    public void updateArtistImage(String artistId, String imageUrl) {
        for (int i = 0; i < artists.size(); i++) {
            Artist artist = artists.get(i);
            if (artist.getId().equals(artistId)) {
                artists.set(i, new Artist(artist.getId(), artist.getName(), artist.getDescription(),
                        artist.getGenres(), artist.getCity(), artist.getImageResId(), imageUrl,
                        artist.getOwnerUid(), artist.getVerificationStatus()));
                return;
            }
        }
    }

    public void updateVenueImage(String venueId, String imageUrl) {
        for (int i = 0; i < venues.size(); i++) {
            Venue venue = venues.get(i);
            if (venue.getId().equals(venueId)) {
                venues.set(i, new Venue(venue.getId(), venue.getName(), venue.getDescription(),
                        venue.getAddress(), venue.getCity(), venue.getGovernorate(), venue.getLatitude(),
                        venue.getLongitude(), venue.getCapacity(), venue.getImageResId(), imageUrl,
                        venue.getOwnerUid(), venue.getVerificationStatus()));
                return;
            }
        }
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
