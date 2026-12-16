package com.example.nextgig.model;

public class Artist {
    private final String id;
    private final String name;
    private final String description;
    private final String genres;
    private final String city;
    private final int imageResId;

    public Artist(String id, String name, String description, String genres, String city, int imageResId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.genres = genres;
        this.city = city;
        this.imageResId = imageResId;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getGenres() { return genres; }
    public String getCity() { return city; }
    public int getImageResId() { return imageResId; }
}
