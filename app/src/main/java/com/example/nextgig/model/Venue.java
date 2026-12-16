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

    public Venue(String id, String name, String description, String address, String city, String governorate, Double latitude, Double longitude, int capacity, int imageResId) {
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
}
