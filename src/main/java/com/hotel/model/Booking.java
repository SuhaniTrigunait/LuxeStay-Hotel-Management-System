package com.hotel.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking {
    private String bookingId;
    private String guestId;
    private String guestName;
    private int roomNumber;
    private String roomType;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private double pricePerNight;
    private double totalAmount;
    private double taxAmount;
    private double discountAmount;
    private double finalAmount;
    private String status;
    private String paymentStatus;
    private String paymentMode;
    private String specialRequests;
    private int adults;
    private int children;
    private String bookingDate;
    private String actualCheckOutDate;

    public Booking() {}

    public Booking(String bookingId, String guestId, String guestName, int roomNumber,
                   String roomType, LocalDate checkIn, LocalDate checkOut,
                   double pricePerNight, int adults, int children) {
        this.bookingId = bookingId;
        this.guestId = guestId;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.checkInDate = checkIn;
        this.checkOutDate = checkOut;
        this.pricePerNight = pricePerNight;
        this.adults = adults;
        this.children = children;
        this.status = "CONFIRMED";
        this.paymentStatus = "PENDING";
        this.bookingDate = LocalDate.now().toString();
        calculateBill();
    }

    public void calculateBill() {
        long nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        if (nights <= 0) nights = 1;
        this.totalAmount = nights * pricePerNight;
        this.taxAmount = Math.round(totalAmount * 0.18 * 100.0) / 100.0;
        this.finalAmount = Math.round((totalAmount + taxAmount - discountAmount) * 100.0) / 100.0;
    }

    public long getNights() {
        return Math.max(1, ChronoUnit.DAYS.between(checkInDate, checkOutDate));
    }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getGuestId() { return guestId; }
    public void setGuestId(String guestId) { this.guestId = guestId; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }

    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }

    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }

    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
        this.finalAmount = Math.round((this.totalAmount + this.taxAmount - discountAmount) * 100.0) / 100.0;
    }

    public double getFinalAmount() { return finalAmount; }
    public void setFinalAmount(double finalAmount) { this.finalAmount = finalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }

    public int getAdults() { return adults; }
    public void setAdults(int adults) { this.adults = adults; }

    public int getChildren() { return children; }
    public void setChildren(int children) { this.children = children; }

    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }

    public String getActualCheckOutDate() { return actualCheckOutDate; }
    public void setActualCheckOutDate(String actualCheckOutDate) {
        this.actualCheckOutDate = actualCheckOutDate;
    }
}