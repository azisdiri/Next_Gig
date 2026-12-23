package com.example.nextgig.model;

public class Venue {
    private final String id;
    private final String name;
    private final String description;
    private final String address;
    private final String city;
    private final String governorate;
    private final Double latitude;
    private final Double longitude;
    private final int capacity;
    private final int imageResId;
    private final String imageUrl;
    private final String ownerUid;
    private final String verificationStatus;

    public Venue(String id, String name, String description, String address, String city, String governorate, Double latitude, Double longitude, int capacity, int imageResId, String imageUrl, String ownerUid, String verificationStatus) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.city = city;
        this.governorate = governorate;
        this.latitude = latitude;
        this.longitude = longitude;
        this.capacity = capacity;
        this.imageResId = imageResId;
        this.imageUrl = imageUrl;
        this.ownerUid = ownerUid;
        this.verificationStatus = verificationStatus != null ? verificationStatus : "verified";
    }

    // Compatibility constructor for existing mock data
    public Venue(String id, String name, String description, String address, String city, String governorate, Double latitude, Double longitude, int capacity, int imageResId) {
        this(id, name, description, address, city, governorate, latitude, longitude, capacity, imageResId, null, null, "verified");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getGovernorate() { return governorate; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public int getCapacity() { return capacity; }
    public int getImageResId() { return imageResId; }
    public String getImageUrl() { return imageUrl; }
    public String getOwnerUid() { return ownerUid; }
    public String getVerificationStatus() { return verificationStatus; }
}
