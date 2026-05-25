package com.hotel.model;

// Week 1: Inheritance - DeluxeRoom extends Room
public class DeluxeRoom extends Room {

    private boolean hasJacuzzi;
    private boolean hasMinBar;
    private boolean hasBreakfast;

    public DeluxeRoom() {
        super();
    }

    public DeluxeRoom(int roomNumber, int floor,
                      boolean hasJacuzzi, boolean hasMiniBar, boolean hasBreakfast) {
        // Week 1: super keyword
        super(roomNumber,
              RoomType.DELUXE.name(),
              RoomType.DELUXE.getPricePerNight(),
              RoomType.DELUXE.getDefaultAmenities(),
              floor);
        this.hasJacuzzi = hasJacuzzi;
        this.hasMinBar = hasMiniBar;
        this.hasBreakfast = hasBreakfast;
    }

    // Week 1: Method overriding - polymorphism
    @Override
    public double calculateTariff(int nights) {
        double base = RoomType.DELUXE.calculateCost(nights);
        double jacuzziCharge = hasJacuzzi ? nights * 500 : 0;
        double breakfastCharge = hasBreakfast ? nights * 300 : 0;
        return base + jacuzziCharge + breakfastCharge;
    }

    // Week 1: Method overriding
    @Override
    public String getRoomDescription() {
        return "Deluxe Room — Jacuzzi: " + (hasJacuzzi ? "Yes" : "No") +
               ", Mini Bar: " + (hasMinBar ? "Yes" : "No") +
               ", Breakfast: " + (hasBreakfast ? "Yes" : "No");
    }

    public boolean isHasJacuzzi() { return hasJacuzzi; }
    public void setHasJacuzzi(boolean hasJacuzzi) { this.hasJacuzzi = hasJacuzzi; }

    public boolean isHasMinBar() { return hasMinBar; }
    public void setHasMinBar(boolean hasMinBar) { this.hasMinBar = hasMinBar; }

    public boolean isHasBreakfast() { return hasBreakfast; }
    public void setHasBreakfast(boolean hasBreakfast) { this.hasBreakfast = hasBreakfast; }
}