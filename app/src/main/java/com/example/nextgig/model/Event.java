package com.example.nextgig.model;

public class Event {
    private final String id;
    private final String title;
    private final String description;
    private final String artistId;
    private final String venueId;
    private final String genre;
    private final long startTimeMillis;
    private final double priceTnd;
    private final int imageResId;

    public Event(String id, String title, String description, String artistId, String venueId, String genre, long startTimeMillis, double priceTnd, int imageResId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.artistId = artistId;
        this.venueId = venueId;
        this.genre = genre;
        this.startTimeMillis = startTimeMillis;
        this.priceTnd = priceTnd;
        this.imageResId = imageResId;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getArtistId() { return artistId; }
    public String getVenueId() { return venueId; }
    public String getGenre() { return genre; }
    public long getStartTimeMillis() { return startTimeMillis; }
    public double getPriceTnd() { return priceTnd; }
    public int getImageResId() { return imageResId; }
}
