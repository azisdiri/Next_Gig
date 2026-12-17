package com.example.nextgig.model;

import java.util.ArrayList;
import java.util.List;

public class Event {
    private final String id;
    private final String title;
    private final String description;
    private final String artistId;
    private final String venueId;
    private final List<String> genres;
    private final long startTimeMillis;
    private final double priceTnd;
    private final int imageResId;
    private final String imageUrl;
    private final int capacity;
    private final int bookedCount;
    private final boolean published;
    private final String creatorUid;

    public Event(String id, String title, String description, String artistId, String venueId, List<String> genres, long startTimeMillis, double priceTnd, int imageResId, String imageUrl, int capacity, int bookedCount, boolean published, String creatorUid) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.artistId = artistId;
        this.venueId = venueId;
        this.genres = genres != null ? new ArrayList<>(genres) : new ArrayList<>();
        this.startTimeMillis = startTimeMillis;
        this.priceTnd = priceTnd;
        this.imageResId = imageResId;
        this.imageUrl = imageUrl;
        this.capacity = capacity;
        this.bookedCount = bookedCount;
        this.published = published;
        this.creatorUid = creatorUid;
    }

    // Compatibility constructor with single String genre and default capacity/published state
    public Event(String id, String title, String description, String artistId, String venueId, String genreStr, long startTimeMillis, double priceTnd, int imageResId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.artistId = artistId;
        this.venueId = venueId;
        this.genres = new ArrayList<>();
        if (genreStr != null && !genreStr.isEmpty()) {
            this.genres.add(genreStr);
        }
        this.startTimeMillis = startTimeMillis;
        this.priceTnd = priceTnd;
        this.imageResId = imageResId;
        this.imageUrl = null;
        this.capacity = 150; // default venue capacity fallback
        this.bookedCount = 0;
        this.published = true;
        this.creatorUid = null;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getArtistId() { return artistId; }
    public String getVenueId() { return venueId; }
    public List<String> getGenres() { return new ArrayList<>(genres); }
    public String getGenre() { return genres.isEmpty() ? "" : genres.get(0); }
    public long getStartTimeMillis() { return startTimeMillis; }
    public double getPriceTnd() { return priceTnd; }
    public int getImageResId() { return imageResId; }
    public String getImageUrl() { return imageUrl; }
    public int getCapacity() { return capacity; }
    public int getBookedCount() { return bookedCount; }
    public boolean isPublished() { return published; }
    public String getCreatorUid() { return creatorUid; }
}
