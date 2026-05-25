package com.hotel.model;

// Week 1: Abstract base class
public abstract class Room {
    private int roomNumber;
    private String type;
    private double pricePerNight;
    private boolean available;
    private String amenities;
    private int floor;
    private String status;

    public Room() {}

    public Room(int roomNumber, String type, double pricePerNight,
                String amenities, int floor) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.amenities = amenities;
        this.floor = floor;
        this.available = true;
        this.status = "AVAILABLE";
    }

    // Week 1: Abstract methods - must be overridden by subclasses
    public abstract double calculateTariff(int nights);
    public abstract String getRoomDescription();

    // Week 1: Concrete method
    public void displayRoomDetails() {
        System.out.println("Room: " + roomNumber + " | Type: " + type +
                           " | Price: " + pricePerNight + " | Status: " + status);
    }

    // Week 2: Wrapper class usage - autoboxing/unboxing
    public Double getPriceAsWrapper() {
        return Double.valueOf(pricePerNight); // autoboxing
    }

    public void setPriceFromWrapper(Double price) {
        this.pricePerNight = price; // unboxing
    }

    // Getters & Setters
    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) {
        this.available = available;
        this.status = available ? "AVAILABLE" : "OCCUPIED";
    }

    public String getAmenities() { return amenities; }
    public void setAmenities(String amenities) { this.amenities = amenities; }

    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        this.status = status;
        this.available = status.equals("AVAILABLE");
    }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + type + ") - Rs." + pricePerNight + "/night";
    }
}