package com.example.nextgig.model;

import java.util.ArrayList;
import java.util.List;

public class Artist {
    private final String id;
    private final String name;
    private final String description;
    private final List<String> genres;
    private final String city;
    private final int imageResId;
    private final String imageUrl;
    private final String ownerUid;
    private final String verificationStatus;

    public Artist(String id, String name, String description, List<String> genres, String city, int imageResId, String imageUrl, String ownerUid, String verificationStatus) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.genres = genres != null ? new ArrayList<>(genres) : new ArrayList<>();
        this.city = city;
        this.imageResId = imageResId;
        this.imageUrl = imageUrl;
        this.ownerUid = ownerUid;
        this.verificationStatus = verificationStatus != null ? verificationStatus : "verified";
    }

    // Compatibility constructor for mock data with String genres
    public Artist(String id, String name, String description, String genresStr, String city, int imageResId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.genres = new ArrayList<>();
        if (genresStr != null && !genresStr.isEmpty()) {
            String[] split = genresStr.split("[,/]");
            for (String s : split) {
                this.genres.add(s.trim());
            }
        }
        this.city = city;
        this.imageResId = imageResId;
        this.imageUrl = null;
        this.ownerUid = null;
        this.verificationStatus = "verified";
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public List<String> getGenres() { return new ArrayList<>(genres); }
    public String getGenresString() { return String.join(", ", genres); }
    public String getCity() { return city; }
    public int getImageResId() { return imageResId; }
    public String getImageUrl() { return imageUrl; }
    public String getOwnerUid() { return ownerUid; }
    public String getVerificationStatus() { return verificationStatus; }
}
