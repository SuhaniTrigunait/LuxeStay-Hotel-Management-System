package com.hotel.controller;

import com.hotel.model.Booking;
import com.hotel.model.Room;
import com.hotel.service.HotelService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.util.List;

public class DashboardController {

    private final HotelService hotelService;

    public DashboardController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    public VBox getView() {
        VBox view = new VBox(20);
        view.setPadding(new Insets(10));
        view.setStyle("-fx-background-color: #0f1923;");

        Label title = new Label("Dashboard Overview");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#c9a84c"));

        Label subtitle = new Label("Welcome back! Here's what's happening today.");
        subtitle.setFont(Font.font("Georgia", 13));
        subtitle.setTextFill(Color.web("#8899aa"));

        VBox titleBox = new VBox(4, title, subtitle);

        HBox statsRow      = buildStatsRow();
        HBox chartsRow     = buildChartsRow();
        VBox recentBookings = buildRecentBookings();

        view.getChildren().addAll(titleBox, statsRow, chartsRow, recentBookings);
        return view;
    }

    private HBox buildStatsRow() {
    HBox row = new HBox(12);
    row.setAlignment(Pos.CENTER_LEFT);

    long total      = hotelService.getTotalRooms();
    long available  = hotelService.getAvailableRoomsCount();
    long occupied   = hotelService.getOccupiedRoomsCount();
    double todayRev = hotelService.getTodayRevenue();
    double monthRev = hotelService.getMonthRevenue();
    long checkIns   = hotelService.getTodayCheckIns();
    long checkOuts  = hotelService.getTodayCheckOuts();
    long guests     = hotelService.getAllGuests().size();

    row.getChildren().addAll(
        buildStatCard("Total Rooms",     String.valueOf(total),     "#1a2a3a", "#c9a84c"),
        buildStatCard("Available",       String.valueOf(available), "#1a2f1a", "#4caf50"),
        buildStatCard("Occupied",        String.valueOf(occupied),  "#2f1a1a", "#f44336"),
        buildStatCard("Guests",          String.valueOf(guests),    "#1a2a3a", "#64b5f6"),
        buildStatCard("Check-ins Today", String.valueOf(checkIns),  "#1a2a2f", "#26c6da"),
        buildStatCard("Checkouts Today", String.valueOf(checkOuts), "#2f1a2f", "#ab47bc"),
        buildStatCard("Today Revenue",   "Rs." + String.format("%.0f", todayRev), "#2f2a1a", "#ffa726"),
        buildStatCard("Month Revenue",   "Rs." + String.format("%.0f", monthRev), "#1a2f2a", "#66bb6a")
    );

    for (javafx.scene.Node node : row.getChildren()) {
        HBox.setHgrow(node, Priority.ALWAYS);
    }
    return row;
}

    private VBox buildStatCard(String label, String value,
                            String bgColor, String accentColor) {
    VBox card = new VBox(6);
    card.setPadding(new Insets(12));
    card.setAlignment(Pos.CENTER_LEFT);
    card.setMinWidth(100);
    card.setStyle(
        "-fx-background-color: " + bgColor + ";" +
        "-fx-background-radius: 12;" +
        "-fx-border-color: " + accentColor + "33;" +
        "-fx-border-radius: 12;" +
        "-fx-border-width: 1;"
    );

    Label valueLabel = new Label(value);
    valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
    valueLabel.setTextFill(Color.web(accentColor));
    valueLabel.setWrapText(true);
    valueLabel.setMaxWidth(Double.MAX_VALUE);

    Label nameLabel = new Label(label);
    nameLabel.setFont(Font.font("Arial", 10));
    nameLabel.setTextFill(Color.web("#8899aa"));
    nameLabel.setWrapText(true);
    nameLabel.setMaxWidth(Double.MAX_VALUE);

    card.getChildren().addAll(valueLabel, nameLabel);
    return card;
}

    private HBox buildChartsRow() {
        HBox row = new HBox(16);

        // Bar chart - rooms by type
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis   = new NumberAxis();
        xAxis.setLabel("Room Type");
        yAxis.setLabel("Count");
        xAxis.setTickLabelFill(Color.web("#8899aa"));
        yAxis.setTickLabelFill(Color.web("#8899aa"));

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Rooms by Type");
        barChart.setStyle("-fx-background-color: #1a2332;");
        barChart.setPrefHeight(220);
        barChart.setLegendVisible(false);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        List<Room> rooms = hotelService.getAllRooms();

        long singles = rooms.stream().filter(r -> r.getType().equals("SINGLE")).count();
        long doubles = rooms.stream().filter(r -> r.getType().equals("DOUBLE")).count();
        long deluxe  = rooms.stream().filter(r -> r.getType().equals("DELUXE")).count();
        long suites  = rooms.stream().filter(r -> r.getType().equals("SUITE")).count();

        series.getData().add(new XYChart.Data<>("Single", singles));
        series.getData().add(new XYChart.Data<>("Double", doubles));
        series.getData().add(new XYChart.Data<>("Deluxe", deluxe));
        series.getData().add(new XYChart.Data<>("Suite",  suites));
        barChart.getData().add(series);

        // Pie chart - availability
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Room Availability");
        pieChart.setStyle("-fx-background-color: #1a2332;");
        pieChart.setPrefHeight(220);

        long avail = hotelService.getAvailableRoomsCount();
        long occup = hotelService.getOccupiedRoomsCount();

        PieChart.Data avSlice = new PieChart.Data("Available (" + avail + ")", avail == 0 ? 0.001 : avail);
        PieChart.Data ocSlice = new PieChart.Data("Occupied ("  + occup + ")", occup == 0 ? 0.001 : occup);
        pieChart.getData().addAll(avSlice, ocSlice);

        VBox barBox = new VBox(barChart);
        barBox.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 12;"
        );
        barBox.setPadding(new Insets(10));
        HBox.setHgrow(barBox, Priority.ALWAYS);

        VBox pieBox = new VBox(pieChart);
        pieBox.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 12;"
        );
        pieBox.setPadding(new Insets(10));
        HBox.setHgrow(pieBox, Priority.ALWAYS);

        row.getChildren().addAll(barBox, pieBox);
        return row;
    }

    @SuppressWarnings("unchecked")
    private VBox buildRecentBookings() {
        VBox box = new VBox(10);
        box.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 16;"
        );

        Label title = new Label("Recent Bookings");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        title.setTextFill(Color.web("#c9a84c"));

        TableView<Booking> table = new TableView<>();
        table.setStyle("-fx-background-color: transparent;");
        table.setPrefHeight(200);
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        TableColumn<Booking, String> idCol = new TableColumn<>("Booking ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("bookingId"));

        TableColumn<Booking, String> guestCol = new TableColumn<>("Guest");
        guestCol.setCellValueFactory(new PropertyValueFactory<>("guestName"));

        TableColumn<Booking, Integer> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));

        TableColumn<Booking, String> checkInCol = new TableColumn<>("Check In");
        checkInCol.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));

        TableColumn<Booking, String> checkOutCol = new TableColumn<>("Check Out");
        checkOutCol.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));

        TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(item);
                setStyle(switch (item) {
                    case "CONFIRMED"   -> "-fx-text-fill: #64b5f6; -fx-font-weight: bold;";
                    case "CHECKED_IN"  -> "-fx-text-fill: #4caf50; -fx-font-weight: bold;";
                    case "CHECKED_OUT" -> "-fx-text-fill: #8899aa; -fx-font-weight: bold;";
                    case "CANCELLED"   -> "-fx-text-fill: #f44336; -fx-font-weight: bold;";
                    default            -> "-fx-text-fill: white;";
                });
            }
        });

        TableColumn<Booking, Double> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("finalAmount"));
        amountCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText("Rs. " + String.format("%.2f", item));
                setStyle("-fx-text-fill: #c9a84c;");
            }
        });

        table.getColumns().addAll(
            idCol, guestCol, roomCol, checkInCol, checkOutCol, statusCol, amountCol);

        // Show last 10 bookings
        List<Booking> all = hotelService.getAllBookings();
        int from = Math.max(0, all.size() - 10);
        table.getItems().addAll(all.subList(from, all.size()));

        box.getChildren().addAll(title, table);
        return box;
    }
}