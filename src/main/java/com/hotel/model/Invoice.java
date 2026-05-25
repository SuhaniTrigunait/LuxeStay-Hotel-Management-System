package com.hotel.model;
import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

public class Invoice implements Serializable {
    private String invoiceId;
    private String bookingId;
    private String guestId;
    private String guestName;
    private String guestEmail;
    private String guestPhone;
    private int roomNumber;
    private String roomType;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private long nights;
    private double pricePerNight;
    private double roomCharges;
    private double serviceCharges;
    private double taxAmount;
    private double discountAmount;
    private double finalAmount;
    private String paymentMode;
    private String paymentStatus;
    private String invoiceDate;
    private List<ServiceOrder> serviceOrders;

    public Invoice() {}

    public Invoice(String invoiceId, Booking booking, Guest guest,
                   List<ServiceOrder> serviceOrders, double serviceCharges) {
        this.invoiceId = invoiceId;
        this.bookingId = booking.getBookingId();
        this.guestId = guest.getGuestId();
        this.guestName = guest.getName();
        this.guestEmail = guest.getEmail();
        this.guestPhone = guest.getPhone();
        this.roomNumber = booking.getRoomNumber();
        this.roomType = booking.getRoomType();
        this.checkInDate = booking.getCheckInDate();
        this.checkOutDate = booking.getCheckOutDate();
        this.nights = booking.getNights();
        this.pricePerNight = booking.getPricePerNight();
        this.roomCharges = booking.getTotalAmount();
        this.serviceCharges = serviceCharges;
        this.discountAmount = booking.getDiscountAmount();
        this.taxAmount = Math.round((roomCharges + serviceCharges) * 0.18 * 100.0) / 100.0;
        this.finalAmount = Math.round((roomCharges + serviceCharges + taxAmount - discountAmount) * 100.0) / 100.0;
        this.paymentMode = booking.getPaymentMode();
        this.paymentStatus = booking.getPaymentStatus();
        this.invoiceDate = LocalDate.now().toString();
        this.serviceOrders = serviceOrders;
    }

    public String getInvoiceId() { return invoiceId; }
    public void setInvoiceId(String invoiceId) { this.invoiceId = invoiceId; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getGuestId() { return guestId; }
    public void setGuestId(String guestId) { this.guestId = guestId; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public String getGuestEmail() { return guestEmail; }
    public void setGuestEmail(String guestEmail) { this.guestEmail = guestEmail; }

    public String getGuestPhone() { return guestPhone; }
    public void setGuestPhone(String guestPhone) { this.guestPhone = guestPhone; }

    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }

    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }

    public long getNights() { return nights; }
    public void setNights(long nights) { this.nights = nights; }

    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }

    public double getRoomCharges() { return roomCharges; }
    public void setRoomCharges(double roomCharges) { this.roomCharges = roomCharges; }

    public double getServiceCharges() { return serviceCharges; }
    public void setServiceCharges(double serviceCharges) { this.serviceCharges = serviceCharges; }

    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }

    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }

    public double getFinalAmount() { return finalAmount; }
    public void setFinalAmount(double finalAmount) { this.finalAmount = finalAmount; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(String invoiceDate) { this.invoiceDate = invoiceDate; }

    public List<ServiceOrder> getServiceOrders() { return serviceOrders; }
    public void setServiceOrders(List<ServiceOrder> serviceOrders) { this.serviceOrders = serviceOrders; }
}
