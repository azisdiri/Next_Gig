package com.example.nextgig.data;

import android.util.Log;

import com.example.nextgig.model.Artist;
import com.example.nextgig.model.Event;
import com.example.nextgig.model.Venue;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirestoreEventRepository {
    private static final String TAG = "NextGigFirestore";
    private static FirestoreEventRepository instance;
    private final FirebaseFirestore firestore;

    public interface ArtistsCallback {
        void onSuccess(List<Artist> artists, int skippedCount);
        void onError(String errorMessage);
    }

    public interface VenuesCallback {
        void onSuccess(List<Venue> venues, int skippedCount);
        void onError(String errorMessage);
    }

    public interface EventsCallback {
        void onSuccess(List<Event> events, int skippedCount);
        void onError(String errorMessage);
    }

    public interface ArtistCallback {
        void onSuccess(Artist artist);
        void onNotFound();
        void onError(String errorMessage);
    }

    public interface VenueCallback {
        void onSuccess(Venue venue);
        void onNotFound();
        void onError(String errorMessage);
    }

    public interface EventCallback {
        void onSuccess(Event event);
        void onNotFound();
        void onError(String errorMessage);
    }

    public interface ProfileSubmissionCallback {
        void onSuccess(String profileId);
        void onAlreadyExists();
        void onError(String errorMessage);
    }

    public interface EventSubmissionCallback {
        void onSuccess(String eventId);
        void onError(String errorMessage);
    }

    public interface ImageUpdateCallback {
        void onSuccess();
        void onError(String errorMessage);
    }

    private FirestoreEventRepository() {
        firestore = FirebaseFirestore.getInstance();
    }

    public static synchronized FirestoreEventRepository getInstance() {
        if (instance == null) {
            instance = new FirestoreEventRepository();
        }
        return instance;
    }

    public void getVerifiedArtistByOwner(String ownerUid, ArtistCallback callback) {
        getArtistsByOwner(ownerUid, new ArtistsCallback() {
            @Override
            public void onSuccess(List<Artist> artists, int skippedCount) {
                for (Artist artist : artists) {
                    if ("verified".equals(artist.getVerificationStatus())) {
                        callback.onSuccess(artist);
                        return;
                    }
                }
                callback.onNotFound();
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void createEvent(String title, String description, long startTimeMillis, String genre,
                           Artist artist, Venue venue, String imageUrl, EventSubmissionCallback callback) {
        FirebaseUser user = AuthRepository.getInstance().getCurrentUser();
        if (user == null) {
            callback.onError("You must be signed in to create an event.");
            return;
        }
        if (title == null || title.trim().isEmpty() || description == null || description.trim().isEmpty()
                || genre == null || genre.trim().isEmpty() || startTimeMillis <= System.currentTimeMillis()
                || artist == null || venue == null
                || !user.getUid().equals(artist.getOwnerUid())
                || !"verified".equals(artist.getVerificationStatus())
                || !"verified".equals(venue.getVerificationStatus())) {
            callback.onError("Provide valid event details and select your verified artist and venue profiles.");
            return;
        }

        Map<String, Object> event = new HashMap<>();
        event.put("title", title.trim());
        event.put("description", description.trim());
        event.put("artistId", artist.getId());
        event.put("venueId", venue.getId());
        event.put("genres", java.util.Collections.singletonList(genre.trim()));
        event.put("startTime", new Timestamp(new Date(startTimeMillis)));
        event.put("priceTnd", 0.0);
        event.put("capacity", venue.getCapacity());
        event.put("bookedCount", 0);
        event.put("published", true);
        event.put("creatorUid", user.getUid());
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            event.put("imageUrl", imageUrl.trim());
        }

        firestore.collection("events").add(event)
                .addOnSuccessListener(document -> callback.onSuccess(document.getId()))
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to create event: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to create event.");
                });
    }

    public void createArtistProfile(String name, String description, List<String> genres, String city,
                                    String imageUrl,
                                    ProfileSubmissionCallback callback) {
        FirebaseUser user = AuthRepository.getInstance().getCurrentUser();
        if (user == null) {
            callback.onError("You must be signed in to submit a profile.");
            return;
        }
        if (name == null || name.trim().isEmpty()) {
            callback.onError("Artist name is required.");
            return;
        }

        getArtistsByOwner(user.getUid(), new ArtistsCallback() {
            @Override
            public void onSuccess(List<Artist> artists, int skippedCount) {
                if (!artists.isEmpty()) {
                    callback.onAlreadyExists();
                    return;
                }

                Map<String, Object> profile = new HashMap<>();
                profile.put("name", name.trim());
                profile.put("description", description != null ? description.trim() : "");
                profile.put("genres", genres != null ? genres : new ArrayList<>());
                profile.put("city", city != null ? city.trim() : "");
                profile.put("ownerUid", user.getUid());
                profile.put("verificationStatus", "pending");
                if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                    profile.put("imageUrl", imageUrl.trim());
                }
                firestore.collection("artists").add(profile)
                        .addOnSuccessListener(document -> callback.onSuccess(document.getId()))
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Failed to create artist profile: " + e.getMessage(), e);
                            callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to submit artist profile.");
                        });
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void createVenueProfile(String name, String description, String address, String city,
                                   String governorate, int capacity, String imageUrl,
                                   ProfileSubmissionCallback callback) {
        FirebaseUser user = AuthRepository.getInstance().getCurrentUser();
        if (user == null) {
            callback.onError("You must be signed in to submit a profile.");
            return;
        }
        if (name == null || name.trim().isEmpty() || address == null || address.trim().isEmpty()
                || city == null || city.trim().isEmpty() || governorate == null || governorate.trim().isEmpty()
                || capacity < 1) {
            callback.onError("Complete all required venue fields with a positive capacity.");
            return;
        }

        getVenuesByOwner(user.getUid(), new VenuesCallback() {
            @Override
            public void onSuccess(List<Venue> venues, int skippedCount) {
                if (!venues.isEmpty()) {
                    callback.onAlreadyExists();
                    return;
                }

                Map<String, Object> profile = new HashMap<>();
                profile.put("name", name.trim());
                profile.put("description", description != null ? description.trim() : "");
                profile.put("address", address.trim());
                profile.put("city", city.trim());
                profile.put("governorate", governorate.trim());
                profile.put("capacity", capacity);
                profile.put("ownerUid", user.getUid());
                profile.put("verificationStatus", "pending");
                if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                    profile.put("imageUrl", imageUrl.trim());
                }
                firestore.collection("venues").add(profile)
                        .addOnSuccessListener(document -> callback.onSuccess(document.getId()))
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Failed to create venue profile: " + e.getMessage(), e);
                            callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to submit venue profile.");
                        });
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void updateArtistImage(String artistId, String ownerUid, String imageUrl,
                                  ImageUpdateCallback callback) {
        updateOwnedProfileImage("artists", artistId, ownerUid, imageUrl, callback);
    }

    public void updateVenueImage(String venueId, String ownerUid, String imageUrl,
                                 ImageUpdateCallback callback) {
        updateOwnedProfileImage("venues", venueId, ownerUid, imageUrl, callback);
    }

    private void updateOwnedProfileImage(String collection, String documentId, String ownerUid,
                                         String imageUrl, ImageUpdateCallback callback) {
        FirebaseUser user = AuthRepository.getInstance().getCurrentUser();
        if (user == null || documentId == null || ownerUid == null || imageUrl == null
                || imageUrl.trim().isEmpty() || !user.getUid().equals(ownerUid)) {
            callback.onError("Only the signed-in profile owner can update its image.");
            return;
        }
        firestore.collection(collection).document(documentId)
                .update("imageUrl", imageUrl.trim())
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(error -> {
                    Log.e(TAG, "Failed to update " + collection + " image: " + error.getMessage(), error);
                    callback.onError(error.getMessage() != null
                            ? error.getMessage() : "Failed to update the profile image.");
                });
    }

    // Public browsing query: filters for verificationStatus == "verified" to comply with security rules
    public void getArtists(ArtistsCallback callback) {
        firestore.collection("artists")
                .whereEqualTo("verificationStatus", "verified")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Artist> artists = new ArrayList<>();
                    int skippedCount = 0;
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Artist artist = parseArtist(doc);
                        if (artist != null) {
                            artists.add(artist);
                        } else {
                            skippedCount++;
                            Log.w(TAG, "Skipping malformed artist document in collection: " + doc.getId());
                        }
                    }
                    callback.onSuccess(artists, skippedCount);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch artists: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to fetch artists");
                });
    }

    // Owner query to retrieve pending/rejected profiles
    public void getArtistsByOwner(String ownerUid, ArtistsCallback callback) {
        if (ownerUid == null) {
            callback.onSuccess(new ArrayList<>(), 0);
            return;
        }
        firestore.collection("artists")
                .whereEqualTo("ownerUid", ownerUid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Artist> artists = new ArrayList<>();
                    int skippedCount = 0;
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Artist artist = parseArtist(doc);
                        if (artist != null) {
                            artists.add(artist);
                        } else {
                            skippedCount++;
                            Log.w(TAG, "Skipping malformed owner artist document: " + doc.getId());
                        }
                    }
                    callback.onSuccess(artists, skippedCount);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch owner artists: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to fetch owner artists");
                });
    }

    // Public browsing query: filters for verificationStatus == "verified" to comply with security rules
    public void getVenues(VenuesCallback callback) {
        firestore.collection("venues")
                .whereEqualTo("verificationStatus", "verified")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Venue> venues = new ArrayList<>();
                    int skippedCount = 0;
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Venue venue = parseVenue(doc);
                        if (venue != null) {
                            venues.add(venue);
                        } else {
                            skippedCount++;
                            Log.w(TAG, "Skipping malformed venue document in collection: " + doc.getId());
                        }
                    }
                    callback.onSuccess(venues, skippedCount);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch venues: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to fetch venues");
                });
    }

    // Owner query to retrieve pending/rejected venues
    public void getVenuesByOwner(String ownerUid, VenuesCallback callback) {
        if (ownerUid == null) {
            callback.onSuccess(new ArrayList<>(), 0);
            return;
        }
        firestore.collection("venues")
                .whereEqualTo("ownerUid", ownerUid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Venue> venues = new ArrayList<>();
                    int skippedCount = 0;
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Venue venue = parseVenue(doc);
                        if (venue != null) {
                            venues.add(venue);
                        } else {
                            skippedCount++;
                            Log.w(TAG, "Skipping malformed owner venue document: " + doc.getId());
                        }
                    }
                    callback.onSuccess(venues, skippedCount);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch owner venues: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to fetch owner venues");
                });
    }

    // Note: getPublishedEvents filters on published == true. It does not require a startTime composite index
    // unless ordering or range filtering on startTime is explicitly added to the query.
    public void getPublishedEvents(EventsCallback callback) {
        firestore.collection("events")
                .whereEqualTo("published", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Event> events = new ArrayList<>();
                    int skippedCount = 0;
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Event event = parseEvent(doc);
                        if (event != null) {
                            events.add(event);
                        } else {
                            skippedCount++;
                            Log.w(TAG, "Skipping malformed event document in collection: " + doc.getId());
                        }
                    }
                    callback.onSuccess(events, skippedCount);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch published events: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to fetch published events");
                });
    }

    public void getUpcomingPublishedEvents(int limit, EventsCallback callback) {
        Timestamp now = Timestamp.now();
        firestore.collection("events")
                .whereEqualTo("published", true)
                .whereGreaterThanOrEqualTo("startTime", now)
                .orderBy("startTime", Query.Direction.ASCENDING)
                .limit(limit)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Event> events = new ArrayList<>();
                    int skippedCount = 0;
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Event event = parseEvent(doc);
                        if (event != null) {
                            events.add(event);
                        } else {
                            skippedCount++;
                            Log.w(TAG, "Skipping malformed upcoming event document: " + doc.getId());
                        }
                    }
                    callback.onSuccess(events, skippedCount);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch upcoming published events: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to fetch upcoming events");
                });
    }

    public void getArtistById(String artistId, ArtistCallback callback) {
        if (artistId == null) {
            callback.onNotFound();
            return;
        }
        firestore.collection("artists").document(artistId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Artist artist = parseArtist(doc);
                        if (artist != null) {
                            callback.onSuccess(artist);
                        } else {
                            callback.onError("Malformed artist document: " + artistId);
                        }
                    } else {
                        callback.onNotFound();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch artist by ID: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to fetch artist");
                });
    }

    public void getVenueById(String venueId, VenueCallback callback) {
        if (venueId == null) {
            callback.onNotFound();
            return;
        }
        firestore.collection("venues").document(venueId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Venue venue = parseVenue(doc);
                        if (venue != null) {
                            callback.onSuccess(venue);
                        } else {
                            callback.onError("Malformed venue document: " + venueId);
                        }
                    } else {
                        callback.onNotFound();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch venue by ID: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to fetch venue");
                });
    }

    public void getEventById(String eventId, EventCallback callback) {
        if (eventId == null) {
            callback.onNotFound();
            return;
        }
        firestore.collection("events").document(eventId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Event event = parseEvent(doc);
                        if (event != null) {
                            callback.onSuccess(event);
                        } else {
                            callback.onError("Malformed event document: " + eventId);
                        }
                    } else {
                        callback.onNotFound();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch event by ID: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to fetch event");
                });
    }

    /**
     * Validates and parses genres list.
     * If allowEmpty is true, an empty list is valid and returns an empty list.
     * If allowEmpty is false, an empty list returns null (invalid/malformed).
     * Rejects lists containing any non-string or empty-string elements.
     */
    private List<String> parseGenres(Object genresObj, boolean allowEmpty) {
        if (!(genresObj instanceof List<?>)) {
            return null;
        }
        List<?> rawList = (List<?>) genresObj;
        if (rawList.isEmpty()) {
            return allowEmpty ? new ArrayList<>() : null;
        }
        List<String> genres = new ArrayList<>();
        for (Object item : rawList) {
            if (!(item instanceof String) || ((String) item).trim().isEmpty()) {
                return null;
            }
            genres.add(((String) item).trim());
        }
        return genres;
    }

    private Artist parseArtist(DocumentSnapshot doc) {
        try {
            String id = doc.getId();
            String name = doc.getString("name");
            if (name == null || name.trim().isEmpty()) {
                Log.w(TAG, "Rejected malformed artist document " + id + ": missing or empty 'name'");
                return null;
            }

            String ownerUid = doc.getString("ownerUid");
            if (ownerUid == null || ownerUid.trim().isEmpty()) {
                Log.w(TAG, "Rejected malformed artist document " + id + ": missing or empty 'ownerUid'");
                return null;
            }

            String verificationStatus = doc.getString("verificationStatus");
            if (verificationStatus == null || (!verificationStatus.equals("verified") && !verificationStatus.equals("pending") && !verificationStatus.equals("rejected"))) {
                Log.w(TAG, "Rejected malformed artist document " + id + ": missing or invalid 'verificationStatus'");
                return null;
            }

            // Canonical field: description. Backward-compatibility fallback: biography.
            String description = doc.getString("description");
            if (description == null) {
                description = doc.getString("biography");
            }

            // Artists are allowed to have an empty genres list
            List<String> genres = parseGenres(doc.get("genres"), true);
            if (genres == null) {
                Log.w(TAG, "Rejected malformed artist document " + id + ": invalid 'genres' format");
                return null;
            }

            String city = doc.getString("city");
            String imageUrl = doc.getString("imageUrl");

            return new Artist(
                    id,
                    name,
                    description != null ? description : "",
                    genres,
                    city != null ? city : "",
                    0, // imageResId = 0 for Firestore records
                    imageUrl,
                    ownerUid,
                    verificationStatus
            );
        } catch (Exception e) {
            Log.e(TAG, "Error parsing artist document " + doc.getId() + ": " + e.getMessage(), e);
            return null;
        }
    }

    private Venue parseVenue(DocumentSnapshot doc) {
        try {
            String id = doc.getId();
            String name = doc.getString("name");
            if (name == null || name.trim().isEmpty()) {
                Log.w(TAG, "Rejected malformed venue document " + id + ": missing or empty 'name'");
                return null;
            }

            String address = doc.getString("address");
            if (address == null || address.trim().isEmpty()) {
                Log.w(TAG, "Rejected malformed venue document " + id + ": missing or empty 'address'");
                return null;
            }

            String city = doc.getString("city");
            if (city == null || city.trim().isEmpty()) {
                Log.w(TAG, "Rejected malformed venue document " + id + ": missing or empty 'city'");
                return null;
            }

            String governorate = doc.getString("governorate");
            if (governorate == null || governorate.trim().isEmpty()) {
                Log.w(TAG, "Rejected malformed venue document " + id + ": missing or empty 'governorate'");
                return null;
            }

            Long capacityLong = doc.getLong("capacity");
            if (capacityLong == null || capacityLong < 1 || capacityLong > Integer.MAX_VALUE) {
                Log.w(TAG, "Rejected malformed venue document " + id + ": missing or invalid positive 'capacity'");
                return null;
            }
            int capacity = capacityLong.intValue();

            String ownerUid = doc.getString("ownerUid");
            if (ownerUid == null || ownerUid.trim().isEmpty()) {
                Log.w(TAG, "Rejected malformed venue document " + id + ": missing or empty 'ownerUid'");
                return null;
            }

            String verificationStatus = doc.getString("verificationStatus");
            if (verificationStatus == null || (!verificationStatus.equals("verified") && !verificationStatus.equals("pending") && !verificationStatus.equals("rejected"))) {
                Log.w(TAG, "Rejected malformed venue document " + id + ": missing or invalid 'verificationStatus'");
                return null;
            }

            String description = doc.getString("description");
            Double latitude = doc.getDouble("latitude");
            Double longitude = doc.getDouble("longitude");
            String imageUrl = doc.getString("imageUrl");

            return new Venue(
                    id,
                    name,
                    description != null ? description : "",
                    address,
                    city,
                    governorate,
                    latitude,
                    longitude,
                    capacity,
                    0, // imageResId = 0 for Firestore records
                    imageUrl,
                    ownerUid,
                    verificationStatus
            );
        } catch (Exception e) {
            Log.e(TAG, "Error parsing venue document " + doc.getId() + ": " + e.getMessage(), e);
            return null;
        }
    }

    private Event parseEvent(DocumentSnapshot doc) {
        try {
            String id = doc.getId();
            String title = doc.getString("title");
            if (title == null || title.trim().isEmpty()) {
                Log.w(TAG, "Rejected malformed event document " + id + ": missing or empty 'title'");
                return null;
            }

            String artistId = doc.getString("artistId");
            if (artistId == null || artistId.trim().isEmpty()) {
                Log.w(TAG, "Rejected malformed event document " + id + ": missing or empty 'artistId'");
                return null;
            }

            String venueId = doc.getString("venueId");
            if (venueId == null || venueId.trim().isEmpty()) {
                Log.w(TAG, "Rejected malformed event document " + id + ": missing or empty 'venueId'");
                return null;
            }

            List<String> genres = parseGenres(doc.get("genres"), false);
            if (genres == null) {
                Log.w(TAG, "Rejected malformed event document " + id + ": missing or invalid non-empty 'genres'");
                return null;
            }

            Timestamp startTimeTimestamp = doc.getTimestamp("startTime");
            if (startTimeTimestamp == null) {
                Log.w(TAG, "Rejected malformed event document " + id + ": missing 'startTime' timestamp");
                return null;
            }
            long startTimeMillis = startTimeTimestamp.toDate().getTime();

            Double priceDouble = doc.getDouble("priceTnd");
            if (priceDouble == null || priceDouble < 0.0 || !Double.isFinite(priceDouble)) {
                Log.w(TAG, "Rejected malformed event document " + id + ": missing, negative, or non-finite 'priceTnd'");
                return null;
            }
            double priceTnd = priceDouble;

            Long capacityLong = doc.getLong("capacity");
            if (capacityLong == null || capacityLong < 1 || capacityLong > Integer.MAX_VALUE) {
                Log.w(TAG, "Rejected malformed event document " + id + ": missing or invalid positive 'capacity'");
                return null;
            }
            int capacity = capacityLong.intValue();

            Long bookedCountLong = doc.getLong("bookedCount");
            if (bookedCountLong == null || bookedCountLong < 0 || bookedCountLong > capacity) {
                Log.w(TAG, "Rejected malformed event document " + id + ": missing or invalid 'bookedCount' (must be between 0 and capacity)");
                return null;
            }
            int bookedCount = bookedCountLong.intValue();

            Boolean publishedBool = doc.getBoolean("published");
            if (publishedBool == null) {
                Log.w(TAG, "Rejected malformed event document " + id + ": missing 'published' boolean");
                return null;
            }
            boolean published = publishedBool;

            String creatorUid = doc.getString("creatorUid");
            if (creatorUid == null || creatorUid.trim().isEmpty()) {
                Log.w(TAG, "Rejected malformed event document " + id + ": missing or empty 'creatorUid'");
                return null;
            }

            String description = doc.getString("description");
            String imageUrl = doc.getString("imageUrl");

            return new Event(
                    id,
                    title,
                    description != null ? description : "",
                    artistId,
                    venueId,
                    genres,
                    startTimeMillis,
                    priceTnd,
                    0, // imageResId = 0 for Firestore records
                    imageUrl,
                    capacity,
                    bookedCount,
                    published,
                    creatorUid
            );
        } catch (Exception e) {
            Log.e(TAG, "Error parsing event document " + doc.getId() + ": " + e.getMessage(), e);
            return null;
        }
    }
}
