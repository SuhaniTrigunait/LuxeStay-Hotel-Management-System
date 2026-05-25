package com.hotel.service;

import com.hotel.model.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class HotelService {

    private final DataService dataService;
    private List<Room> rooms;
    private List<Guest> guests;
    private List<Booking> bookings;
    private List<ServiceOrder> serviceOrders;
    private List<Invoice> invoices;

    // Week 8: HashMap
    private Map<Integer, Booking> roomBookingMap = new HashMap<>();

    public HotelService() {
        dataService = new DataService();
        loadAll();
        if (rooms.isEmpty()) seedDefaultRooms();
        rebuildRoomBookingMap();
        refreshRoomAvailability();
    }

    private void loadAll() {
        rooms         = dataService.loadRooms();
        guests        = dataService.loadGuests();
        bookings      = dataService.loadBookings();
        serviceOrders = dataService.loadServiceOrders();
        invoices      = dataService.loadInvoices();
    }

    private void rebuildRoomBookingMap() {
        roomBookingMap.clear();
        for (Booking b : bookings) {
            if (b.getStatus().equals("CONFIRMED") ||
                b.getStatus().equals("CHECKED_IN")) {
                roomBookingMap.put(b.getRoomNumber(), b);
            }
        }
    }

    // Free rooms whose checkout date has passed
    public void refreshRoomAvailability() {
        LocalDate today = LocalDate.now();
        for (Booking b : bookings) {
            if (b.getStatus().equals("CONFIRMED") ||
                b.getStatus().equals("CHECKED_IN")) {
                if (b.getCheckOutDate().isBefore(today)) {
                    getRoomByNumber(b.getRoomNumber())
                        .ifPresent(r -> r.setAvailable(true));
                }
            }
        }
        dataService.saveRooms(rooms);
    }

    private void seedDefaultRooms() {
        rooms.addAll(List.of(
            new StandardRoom(101, 1, true, true),
            new StandardRoom(102, 1, true, true),
            new StandardRoom(103, 1, false, true),
            new StandardRoom(104, 1, true, false),
            new DeluxeRoom(201, 2, true, true, true),
            new DeluxeRoom(202, 2, true, true, false),
            new DeluxeRoom(203, 2, false, true, true),
            new DeluxeRoom(204, 2, true, false, true),
            new StandardRoom(301, 3, true, true),
            new StandardRoom(302, 3, true, true)
        ));
        for (Room room : rooms) {
            System.out.println(room.getRoomDescription());
        }
        dataService.saveRooms(rooms);
    }

    // ===== ROOMS =====
    public List<Room> getAllRooms() { return rooms; }

    public List<Room> getAvailableRooms() {
        return rooms.stream()
                .filter(Room::isAvailable)
                .collect(Collectors.toList());
    }

    // Get rooms available for specific date range
    public List<Room> getAvailableRoomsForDates(LocalDate checkIn, LocalDate checkOut) {
        Set<Integer> bookedRoomNumbers = bookings.stream()
            .filter(b -> !b.getStatus().equals("CANCELLED") &&
                         !b.getStatus().equals("CHECKED_OUT"))
            .filter(b -> checkIn.isBefore(b.getCheckOutDate()) &&
                         checkOut.isAfter(b.getCheckInDate()))
            .map(Booking::getRoomNumber)
            .collect(Collectors.toSet());

        return rooms.stream()
            .filter(r -> !bookedRoomNumbers.contains(r.getRoomNumber()))
            .filter(r -> !r.getStatus().equals("MAINTENANCE"))
            .collect(Collectors.toList());
    }

    public Optional<Room> getRoomByNumber(int number) {
        return rooms.stream()
                .filter(r -> r.getRoomNumber() == number)
                .findFirst();
    }

    public void addRoom(Room room) {
        rooms.add(room);
        dataService.saveRooms(rooms);
    }

    public void updateRoom(Room room) {
        rooms.replaceAll(r ->
            r.getRoomNumber() == room.getRoomNumber() ? room : r);
        dataService.saveRooms(rooms);
    }

    public void deleteRoom(int roomNumber) {
        rooms.removeIf(r -> r.getRoomNumber() == roomNumber);
        dataService.saveRooms(rooms);
    }

    public List<Room> getRoomsSortedByPrice() {
        List<Room> sorted = new ArrayList<>(rooms);
        sorted.sort((r1, r2) -> Double.compare(
            r1.getPricePerNight(), r2.getPricePerNight()));
        return sorted;
    }

    // ===== GUESTS =====
    public List<Guest> getAllGuests() { return guests; }

    public Optional<Guest> getGuestById(String id) {
        return guests.stream()
                .filter(g -> g.getGuestId().equals(id))
                .findFirst();
    }

    public void addGuest(Guest guest) {
        guests.add(guest);
        dataService.saveGuests(guests);
    }

    public void updateGuest(Guest guest) {
        guests.replaceAll(g ->
            g.getGuestId().equals(guest.getGuestId()) ? guest : g);
        dataService.saveGuests(guests);
    }

    public String generateGuestId() {
        return "G" + String.format("%04d", guests.size() + 1);
    }

    // ===== BOOKINGS =====
    public List<Booking> getAllBookings() { return bookings; }

    public List<Booking> getActiveBookings() {
        return bookings.stream()
                .filter(b -> b.getStatus().equals("CONFIRMED") ||
                             b.getStatus().equals("CHECKED_IN"))
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByGuest(String guestId) {
        return bookings.stream()
                .filter(b -> b.getGuestId().equals(guestId))
                .collect(Collectors.toList());
    }

    public Optional<Booking> getBookingById(String bookingId) {
        return bookings.stream()
                .filter(b -> b.getBookingId().equals(bookingId))
                .findFirst();
    }

    // Week 4: Synchronized - prevents double booking
    public synchronized void addBooking(Booking booking) {
        // Check for date conflicts on same room
        boolean conflict = bookings.stream()
            .filter(b -> b.getRoomNumber() == booking.getRoomNumber())
            .filter(b -> !b.getStatus().equals("CANCELLED") &&
                         !b.getStatus().equals("CHECKED_OUT"))
            .anyMatch(b ->
                booking.getCheckInDate().isBefore(b.getCheckOutDate()) &&
                booking.getCheckOutDate().isAfter(b.getCheckInDate())
            );

        if (conflict) {
            throw new IllegalStateException(
                "Room " + booking.getRoomNumber() +
                " is already booked for the selected dates!");
        }

        // Only mark room unavailable if check-in is today or earlier
        if (!booking.getCheckInDate().isAfter(LocalDate.now())) {
            getRoomByNumber(booking.getRoomNumber()).ifPresent(r -> {
                r.setAvailable(false);
                dataService.saveRooms(rooms);
            });
        }

        bookings.add(booking);
        roomBookingMap.put(booking.getRoomNumber(), booking);
        dataService.saveBookings(bookings);
    }

    public void updateBooking(Booking booking) {
        bookings.replaceAll(b ->
            b.getBookingId().equals(booking.getBookingId()) ? booking : b);
        dataService.saveBookings(bookings);
    }

    public void checkIn(String bookingId) {
        bookings.stream()
                .filter(b -> b.getBookingId().equals(bookingId))
                .findFirst().ifPresent(b -> {
                    b.setStatus("CHECKED_IN");
                    getRoomByNumber(b.getRoomNumber()).ifPresent(r -> {
                        r.setAvailable(false);
                        dataService.saveRooms(rooms);
                    });
                    dataService.saveBookings(bookings);
                });
    }

    public Invoice checkOut(String bookingId, double discount, String paymentMode) {
        Optional<Booking> optBooking = bookings.stream()
                .filter(b -> b.getBookingId().equals(bookingId))
                .findFirst();

        if (optBooking.isEmpty()) return null;

        Booking booking = optBooking.get();
        booking.setStatus("CHECKED_OUT");
        booking.setDiscountAmount(discount);
        booking.setPaymentMode(paymentMode);
        booking.setPaymentStatus("PAID");
        booking.setActualCheckOutDate(LocalDate.now().toString());

        // Free the room unless another booking starts today
        getRoomByNumber(booking.getRoomNumber()).ifPresent(r -> {
            boolean hasBookingStartingToday = bookings.stream()
                .filter(b -> b.getRoomNumber() == booking.getRoomNumber())
                .filter(b -> !b.getBookingId().equals(bookingId))
                .anyMatch(b ->
                    b.getStatus().equals("CONFIRMED") &&
                    !b.getCheckInDate().isAfter(LocalDate.now())
                );
            r.setAvailable(!hasBookingStartingToday);
            dataService.saveRooms(rooms);
        });

        roomBookingMap.remove(booking.getRoomNumber());

        List<ServiceOrder> orders = getServiceOrdersByBooking(bookingId);
        double serviceTotal = orders.stream()
                .mapToDouble(ServiceOrder::getTotalPrice).sum();

        Optional<Guest> optGuest = getGuestById(booking.getGuestId());
        Guest guest = optGuest.orElse(new Guest());

        String invoiceId = "INV" + String.format("%04d", invoices.size() + 1);
        Invoice invoice  = new Invoice(
            invoiceId, booking, guest, orders, serviceTotal);
        invoices.add(invoice);

        dataService.saveBookings(bookings);
        dataService.saveInvoices(invoices);

        return invoice;
    }

    public void cancelBooking(String bookingId) {
        bookings.stream()
                .filter(b -> b.getBookingId().equals(bookingId))
                .findFirst().ifPresent(b -> {
                    b.setStatus("CANCELLED");
                    getRoomByNumber(b.getRoomNumber()).ifPresent(r -> {
                        r.setAvailable(true);
                        dataService.saveRooms(rooms);
                    });
                    roomBookingMap.remove(b.getRoomNumber());
                    dataService.saveBookings(bookings);
                });
    }

    public String generateBookingId() {
        return "BK" + String.format("%04d", bookings.size() + 1);
    }

    // ===== SERVICE ORDERS =====
    public List<ServiceOrder> getAllServiceOrders() { return serviceOrders; }

    public List<ServiceOrder> getServiceOrdersByBooking(String bookingId) {
        return serviceOrders.stream()
                .filter(o -> o.getBookingId().equals(bookingId))
                .collect(Collectors.toList());
    }

    public void addServiceOrder(ServiceOrder order) {
        serviceOrders.add(order);
        dataService.saveServiceOrders(serviceOrders);
    }

    public void updateServiceOrderStatus(String orderId, String status) {
        serviceOrders.stream()
                .filter(o -> o.getOrderId().equals(orderId))
                .findFirst().ifPresent(o -> {
                    o.setStatus(status);
                    dataService.saveServiceOrders(serviceOrders);
                });
    }

    public String generateOrderId() {
        return "ORD" + String.format("%04d", serviceOrders.size() + 1);
    }

    // ===== INVOICES =====
    public List<Invoice> getAllInvoices() { return invoices; }

    // Week 7: Generic Pair
    public Pair<Integer, String> getRoomGuestPair(int roomNumber) {
        Booking b = roomBookingMap.get(roomNumber);
        if (b != null) return new Pair<>(roomNumber, b.getGuestName());
        return new Pair<>(roomNumber, "Vacant");
    }

    // ===== DASHBOARD STATS =====
    public long getTotalRooms() { return rooms.size(); }

    public long getAvailableRoomsCount() {
        return rooms.stream().filter(Room::isAvailable).count();
    }

    public long getOccupiedRoomsCount() {
        return rooms.stream().filter(r -> !r.isAvailable()).count();
    }

    public double getTodayRevenue() {
        String today = LocalDate.now().toString();
        return invoices.stream()
                .filter(i -> i.getInvoiceDate().equals(today))
                .mapToDouble(Invoice::getFinalAmount).sum();
    }

    public double getMonthRevenue() {
        String month = LocalDate.now().toString().substring(0, 7);
        return invoices.stream()
                .filter(i -> i.getInvoiceDate().startsWith(month))
                .mapToDouble(Invoice::getFinalAmount).sum();
    }

    public long getTodayCheckIns() {
        String today = LocalDate.now().toString();
        return bookings.stream()
                .filter(b -> b.getCheckInDate().toString().equals(today))
                .count();
    }

    public long getTodayCheckOuts() {
        String today = LocalDate.now().toString();
        return bookings.stream()
                .filter(b -> b.getStatus().equals("CHECKED_OUT") &&
                             today.equals(b.getActualCheckOutDate()))
                .count();
    }

    public Map<Integer, Booking> getRoomBookingMap() {
        return roomBookingMap;
    }
}