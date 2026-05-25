package com.hotel.model;

// Week 1: Inheritance - StandardRoom extends Room
public class StandardRoom extends Room {

    private boolean hasAC;
    private boolean hasTV;

    public StandardRoom() {
        super();
    }

    public StandardRoom(int roomNumber, int floor, boolean hasAC, boolean hasTV) {
        // Week 1: super keyword
        super(roomNumber,
              RoomType.SINGLE.name(),
              RoomType.SINGLE.getPricePerNight(),
              RoomType.SINGLE.getDefaultAmenities(),
              floor);
        this.hasAC = hasAC;
        this.hasTV = hasTV;
    }

    // Week 1: Method overriding
    @Override
    public double calculateTariff(int nights) {
        double base = RoomType.SINGLE.calculateCost(nights);
        double acCharge = hasAC ? nights * 200 : 0;
        return base + acCharge;
    }

    // Week 1: Method overriding
    @Override
    public String getRoomDescription() {
        return "Standard Room — AC: " + (hasAC ? "Yes" : "No") +
               ", TV: " + (hasTV ? "Yes" : "No");
    }

    public boolean isHasAC() { return hasAC; }
    public void setHasAC(boolean hasAC) { this.hasAC = hasAC; }

    public boolean isHasTV() { return hasTV; }
    public void setHasTV(boolean hasTV) { this.hasTV = hasTV; }
}