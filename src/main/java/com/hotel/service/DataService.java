package com.hotel.service;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.hotel.model.*;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DataService {

    private static final String DATA_DIR = System.getProperty("user.home") +
            File.separator + "LuxeStayData";
    private static final String ROOMS_FILE     = DATA_DIR + File.separator + "rooms.json";
    private static final String GUESTS_FILE    = DATA_DIR + File.separator + "guests.json";
    private static final String BOOKINGS_FILE  = DATA_DIR + File.separator + "bookings.json";
    private static final String ORDERS_FILE    = DATA_DIR + File.separator + "service_orders.json";
    private static final String INVOICES_FILE  = DATA_DIR + File.separator + "invoices.json";

    private final Gson gson;

    public DataService() {
        // Custom Room deserializer to handle abstract class
        JsonDeserializer<Room> roomDeserializer = (json, typeOfT, context) -> {
            JsonObject obj = json.getAsJsonObject();
            String type = obj.has("type") ? obj.get("type").getAsString() : "SINGLE";
            if (type.equals("DELUXE") || type.equals("SUITE")) {
                return context.deserialize(json, DeluxeRoom.class);
            } else {
                return context.deserialize(json, StandardRoom.class);
            }
        };

        gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(Room.class, roomDeserializer)
                .registerTypeAdapter(LocalDate.class,
                        (JsonSerializer<LocalDate>) (src, t, ctx) ->
                                new JsonPrimitive(src.toString()))
                .registerTypeAdapter(LocalDate.class,
                        (JsonDeserializer<LocalDate>) (json, t, ctx) ->
                                LocalDate.parse(json.getAsString()))
                .registerTypeAdapter(LocalDateTime.class,
                        (JsonSerializer<LocalDateTime>) (src, t, ctx) ->
                                new JsonPrimitive(src.toString()))
                .registerTypeAdapter(LocalDateTime.class,
                        (JsonDeserializer<LocalDateTime>) (json, t, ctx) ->
                                LocalDateTime.parse(json.getAsString()))
                .create();

        initDataDirectory();
    }

    private void initDataDirectory() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Could not create data directory: " + e.getMessage());
        }
    }

    // ROOMS
    public List<Room> loadRooms() {
        return loadFromFile(ROOMS_FILE, new TypeToken<List<Room>>(){}.getType());
    }
    public void saveRooms(List<Room> rooms) {
        saveToFile(ROOMS_FILE, rooms);
    }

    // GUESTS
    public List<Guest> loadGuests() {
        return loadFromFile(GUESTS_FILE, new TypeToken<List<Guest>>(){}.getType());
    }
    public void saveGuests(List<Guest> guests) {
        saveToFile(GUESTS_FILE, guests);
    }

    // BOOKINGS
    public List<Booking> loadBookings() {
        return loadFromFile(BOOKINGS_FILE, new TypeToken<List<Booking>>(){}.getType());
    }
    public void saveBookings(List<Booking> bookings) {
        saveToFile(BOOKINGS_FILE, bookings);
    }

    // SERVICE ORDERS
    public List<ServiceOrder> loadServiceOrders() {
        return loadFromFile(ORDERS_FILE, new TypeToken<List<ServiceOrder>>(){}.getType());
    }
    public void saveServiceOrders(List<ServiceOrder> orders) {
        saveToFile(ORDERS_FILE, orders);
    }

    // INVOICES
    public List<Invoice> loadInvoices() {
        return loadFromFile(INVOICES_FILE, new TypeToken<List<Invoice>>(){}.getType());
    }
    public void saveInvoices(List<Invoice> invoices) {
        saveToFile(INVOICES_FILE, invoices);
    }

    // GENERIC
    private <T> List<T> loadFromFile(String filePath, Type type) {
        File file = new File(filePath);
        if (!file.exists()) return new ArrayList<>();
        try (Reader reader = new FileReader(file)) {
            List<T> list = gson.fromJson(reader, type);
            return list != null ? list : new ArrayList<>();
        } catch (IOException e) {
            System.err.println("Error loading " + filePath + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void saveToFile(String filePath, Object data) {
        try (Writer writer = new FileWriter(filePath)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            System.err.println("Error saving " + filePath + ": " + e.getMessage());
        }
    }

    public String getDataDirectory() { return DATA_DIR; }
}