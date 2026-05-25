package com.hotel.model;

import java.time.LocalDateTime;

public class ServiceOrder {
    private String orderId;
    private String bookingId;
    private int roomNumber;
    private String guestName;
    private String itemName;
    private String category;
    private int quantity;
    private double unitPrice;
    private double totalPrice;
    private String status;
    private String orderTime;
    private String notes;

    public ServiceOrder() {}

    public ServiceOrder(String orderId, String bookingId, int roomNumber,
                        String guestName, String itemName, String category,
                        int quantity, double unitPrice, String notes) {
        this.orderId = orderId;
        this.bookingId = bookingId;
        this.roomNumber = roomNumber;
        this.guestName = guestName;
        this.itemName = itemName;
        this.category = category;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = Math.round(quantity * unitPrice * 100.0) / 100.0;
        this.status = "PENDING";
        this.orderTime = LocalDateTime.now().toString();
        this.notes = notes;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.totalPrice = Math.round(quantity * unitPrice * 100.0) / 100.0;
    }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getOrderTime() { return orderTime; }
    public void setOrderTime(String orderTime) { this.orderTime = orderTime; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}