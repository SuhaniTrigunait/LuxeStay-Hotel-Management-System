package com.hotel.model;

// Week 2: Enum with constructor and methods
public enum RoomType {
    SINGLE(1500, "Single bed, WiFi, TV, AC"),
    DOUBLE(2500, "Double bed, WiFi, TV, AC, Mini Bar"),
    DELUXE(4000, "King bed, WiFi, TV, AC, Mini Bar, Jacuzzi"),
    SUITE(8000, "King bed, WiFi, TV, AC, Mini Bar, Jacuzzi, Living Room");

    private final double pricePerNight;
    private final String defaultAmenities;

    // Enum constructor (Week 2)
    RoomType(double pricePerNight, String defaultAmenities) {
        this.pricePerNight = pricePerNight;
        this.defaultAmenities = defaultAmenities;
    }

    public double getPricePerNight() { return pricePerNight; }
    public String getDefaultAmenities() { return defaultAmenities; }

    // Enum method (Week 2)
    public double calculateCost(int nights) {
        return pricePerNight * nights;
    }

    // Wrapper class usage (Week 2 — autoboxing)
    public Double getPriceAsWrapper() {
        return Double.valueOf(pricePerNight); // autoboxing
    }

    @Override
    public String toString() { return name(); }
}