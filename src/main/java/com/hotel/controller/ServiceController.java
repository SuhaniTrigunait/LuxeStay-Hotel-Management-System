package com.hotel.controller;

import com.hotel.model.*;
import com.hotel.service.HotelService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.util.LinkedHashMap;
import java.util.Map;

public class ServiceController {

    private final HotelService hotelService;
    private TableView<ServiceOrder> table;

    // Room service menu items with prices
    private static final Map<String, Double> FOOD_MENU = new LinkedHashMap<>() {{
        put("Club Sandwich", 350.0);
        put("Butter Chicken", 450.0);
        put("Pasta Arrabiata", 380.0);
        put("Caesar Salad", 280.0);
        put("Masala Dosa", 220.0);
        put("Veg Biryani", 320.0);
        put("Chocolate Brownie", 180.0);
        put("Fresh Fruit Platter", 250.0);
    }};

    private static final Map<String, Double> BEVERAGE_MENU = new LinkedHashMap<>() {{
        put("Fresh Lime Soda", 120.0);
        put("Mango Lassi", 150.0);
        put("Cold Coffee", 180.0);
        put("Masala Chai", 80.0);
        put("Fresh OJ", 160.0);
        put("Mineral Water", 60.0);
    }};

    private static final Map<String, Double> SERVICE_MENU = new LinkedHashMap<>() {{
        put("Laundry (per kg)", 150.0);
        put("Room Cleaning", 200.0);
        put("Extra Towels", 100.0);
        put("Ironing Service", 120.0);
        put("Wake-up Call", 0.0);
        put("Newspaper", 30.0);
        put("Extra Pillow", 80.0);
        put("Airport Transfer", 800.0);
    }};

    public ServiceController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    public VBox getView() {
        VBox view = new VBox(20);
        view.setPadding(new Insets(10));
        view.setStyle("-fx-background-color: #0f1923;");

        Label title = new Label("Room Service");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#c9a84c"));

        Label subtitle = new Label("Order food, beverages and services for rooms.");
        subtitle.setFont(Font.font("Georgia", 13));
        subtitle.setTextFill(Color.web("#8899aa"));

        VBox titleBox = new VBox(4, title, subtitle);

        HBox content = new HBox(16);
        VBox formBox  = buildOrderForm();
        VBox tableBox = buildOrderTable();
        HBox.setHgrow(tableBox, Priority.ALWAYS);
        content.getChildren().addAll(formBox, tableBox);

        view.getChildren().addAll(titleBox, content);
        return view;
    }

    private VBox buildOrderForm() {
        VBox box = new VBox(12);
        box.setPrefWidth(280);
        box.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 20;"
        );

        Label formTitle = new Label("Place Order");
        formTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        formTitle.setTextFill(Color.web("#c9a84c"));

        // Booking selection
        ComboBox<String> bookingBox = new ComboBox<>();
        bookingBox.setPromptText("Select Active Booking");
        bookingBox.setPrefWidth(Double.MAX_VALUE);
        styleComboBox(bookingBox);
        refreshBookingCombo(bookingBox);

        // Category selection
        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll("FOOD", "BEVERAGE", "SERVICE");
        categoryBox.setPromptText("Category");
        categoryBox.setPrefWidth(Double.MAX_VALUE);
        styleComboBox(categoryBox);

        // Item selection
        ComboBox<String> itemBox = new ComboBox<>();
        itemBox.setPromptText("Select Item");
        itemBox.setPrefWidth(Double.MAX_VALUE);
        styleComboBox(itemBox);

        // Price display
        Label priceLabel = new Label("Price: Rs. 0.00");
        priceLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        priceLabel.setTextFill(Color.web("#c9a84c"));

        // Quantity spinner
        Spinner<Integer> qtySpinner = new Spinner<>(1, 20, 1);
        qtySpinner.setPrefWidth(Double.MAX_VALUE);
        styleSpinner(qtySpinner);

        // Total label
        Label totalLabel = new Label("Total: Rs. 0.00");
        totalLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        totalLabel.setTextFill(Color.web("#4caf50"));

        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Special instructions...");
        notesArea.setPrefHeight(55);
        notesArea.setStyle(
            "-fx-background-color: #0d1520;" +
            "-fx-text-fill: white;" +
            "-fx-control-inner-background: #0d1520;" +
            "-fx-border-color: #c9a84c33;" +
            "-fx-border-radius: 6;"
        );

        // Update items when category changes
        categoryBox.setOnAction(e -> {
            itemBox.getItems().clear();
            String cat = categoryBox.getValue();
            if (cat == null) return;
            switch (cat) {
                case "FOOD"     -> itemBox.getItems().addAll(FOOD_MENU.keySet());
                case "BEVERAGE" -> itemBox.getItems().addAll(BEVERAGE_MENU.keySet());
                case "SERVICE"  -> itemBox.getItems().addAll(SERVICE_MENU.keySet());
            }
        });

        // Update price when item changes
        itemBox.setOnAction(e -> {
            String item = itemBox.getValue();
            String cat  = categoryBox.getValue();
            if (item == null || cat == null) return;
            double price = getPrice(cat, item);
            priceLabel.setText("Price: Rs. " + String.format("%.2f", price));
            updateTotal(priceLabel, totalLabel, qtySpinner, cat, item);
        });

        qtySpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            String item = itemBox.getValue();
            String cat  = categoryBox.getValue();
            if (item != null && cat != null) {
                updateTotal(priceLabel, totalLabel, qtySpinner, cat, item);
            }
        });

        Label msgLabel = new Label();
        msgLabel.setWrapText(true);

        Button orderBtn = createButton("🍽  Place Order", "#c9a84c", "#0d1520");
        orderBtn.setPrefWidth(Double.MAX_VALUE);

        Button refreshBtn = createButton("🔄 Refresh Bookings", "#64b5f6", "#0d1520");
        refreshBtn.setPrefWidth(Double.MAX_VALUE);
        refreshBtn.setOnAction(e -> refreshBookingCombo(bookingBox));

        orderBtn.setOnAction(e -> {
            try {
                String bookingVal = bookingBox.getValue();
                String category   = categoryBox.getValue();
                String item       = itemBox.getValue();
                int qty           = qtySpinner.getValue();
                String notes      = notesArea.getText();

                if (bookingVal == null || category == null || item == null) {
                    showMsg(msgLabel, "Please fill all fields!", "#f44336");
                    return;
                }

                String bookingId = bookingVal.split(" ")[0];
                var optBooking   = hotelService.getBookingById(bookingId);
                if (optBooking.isEmpty()) {
                    showMsg(msgLabel, "Booking not found!", "#f44336");
                    return;
                }

                Booking booking   = optBooking.get();
                double unitPrice  = getPrice(category, item);
                String orderId    = hotelService.generateOrderId();

                ServiceOrder order = new ServiceOrder(
                    orderId, bookingId, booking.getRoomNumber(),
                    booking.getGuestName(), item, category,
                    qty, unitPrice, notes
                );

                hotelService.addServiceOrder(order);
                refreshOrderTable();
                notesArea.clear();
                qtySpinner.getValueFactory().setValue(1);
                showMsg(msgLabel,
                    "✅ Order placed! " + qty + "x " + item +
                    " = Rs." + String.format("%.2f", qty * unitPrice),
                    "#4caf50");

            } catch (Exception ex) {
                showMsg(msgLabel, "❌ " + ex.getMessage(), "#f44336");
            }
        });

        box.getChildren().addAll(
            formTitle,
            label("Active Booking"),   bookingBox,
            label("Category"),         categoryBox,
            label("Item"),             itemBox,
            priceLabel,
            label("Quantity"),         qtySpinner,
            totalLabel,
            label("Notes"),            notesArea,
            orderBtn, refreshBtn, msgLabel
        );
        return box;
    }

    @SuppressWarnings("unchecked")
    private VBox buildOrderTable() {
        VBox box = new VBox(10);
        box.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 16;"
        );

        Label tableTitle = new Label("Order History");
        tableTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        tableTitle.setTextFill(Color.web("#c9a84c"));

        HBox filterRow = new HBox(10);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("ALL", "PENDING", "PREPARING", "DELIVERED", "CANCELLED");
        statusFilter.setValue("ALL");
        styleComboBox(statusFilter);

        Button filterBtn  = createButton("Filter", "#c9a84c", "#0d1520");
        Button refreshBtn = createButton("Refresh", "#4caf50", "#0d1520");

        filterRow.getChildren().addAll(
            new Label("Status:") {{ setTextFill(Color.web("#8899aa")); }},
            statusFilter, filterBtn, refreshBtn
        );

        table = new TableView<>();
        table.setStyle("-fx-background-color: transparent;");
        table.setPrefHeight(420);
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        TableColumn<ServiceOrder, String>  orderIdCol  = new TableColumn<>("Order ID");
        orderIdCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));

        TableColumn<ServiceOrder, String>  bookingCol  = new TableColumn<>("Booking");
        bookingCol.setCellValueFactory(new PropertyValueFactory<>("bookingId"));

        TableColumn<ServiceOrder, Integer> roomCol     = new TableColumn<>("Room");
        roomCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));

        TableColumn<ServiceOrder, String>  guestCol    = new TableColumn<>("Guest");
        guestCol.setCellValueFactory(new PropertyValueFactory<>("guestName"));

        TableColumn<ServiceOrder, String>  catCol      = new TableColumn<>("Category");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<ServiceOrder, String>  itemCol     = new TableColumn<>("Item");
        itemCol.setCellValueFactory(new PropertyValueFactory<>("itemName"));

        TableColumn<ServiceOrder, Integer> qtyCol      = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<ServiceOrder, Double>  totalCol    = new TableColumn<>("Total");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));

        TableColumn<ServiceOrder, String>  statusCol   = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(item);
                setStyle(switch (item) {
                    case "PENDING"   -> "-fx-text-fill: #ffa726; -fx-font-weight: bold;";
                    case "PREPARING" -> "-fx-text-fill: #64b5f6; -fx-font-weight: bold;";
                    case "DELIVERED" -> "-fx-text-fill: #4caf50; -fx-font-weight: bold;";
                    case "CANCELLED" -> "-fx-text-fill: #f44336; -fx-font-weight: bold;";
                    default          -> "-fx-text-fill: white;";
                });
            }
        });

        TableColumn<ServiceOrder, Void> actionCol = new TableColumn<>("Update");
        actionCol.setCellFactory(col -> new TableCell<>() {
            final ComboBox<String> statusBox = new ComboBox<>();
            final Button updateBtn = createButton("Update", "#c9a84c", "#0d1520");
            final HBox hbox = new HBox(6, statusBox, updateBtn);

            {
                statusBox.getItems().addAll("PENDING", "PREPARING", "DELIVERED", "CANCELLED");
                styleComboBox(statusBox);
                updateBtn.setOnAction(e -> {
                    ServiceOrder order = getTableView().getItems().get(getIndex());
                    String newStatus = statusBox.getValue();
                    if (newStatus != null) {
                        hotelService.updateServiceOrderStatus(order.getOrderId(), newStatus);
                        refreshOrderTable();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        });

        table.getColumns().addAll(
            orderIdCol, bookingCol, roomCol, guestCol,
            catCol, itemCol, qtyCol, totalCol, statusCol, actionCol
        );
        refreshOrderTable();

        filterBtn.setOnAction(e -> {
            String status = statusFilter.getValue();
            table.getItems().clear();
            hotelService.getAllServiceOrders().stream()
                .filter(o -> status.equals("ALL") || o.getStatus().equals(status))
                .forEach(table.getItems()::add);
        });

        refreshBtn.setOnAction(e -> refreshOrderTable());

        box.getChildren().addAll(tableTitle, filterRow, table);
        return box;
    }

    private void refreshOrderTable() {
        table.getItems().clear();
        table.getItems().addAll(hotelService.getAllServiceOrders());
    }

    private void refreshBookingCombo(ComboBox<String> box) {
        box.getItems().clear();
        hotelService.getActiveBookings().forEach(b ->
            box.getItems().add(b.getBookingId() + " - Room " +
                b.getRoomNumber() + " (" + b.getGuestName() + ")"));
    }

    private double getPrice(String category, String item) {
        return switch (category) {
            case "FOOD"     -> FOOD_MENU.getOrDefault(item, 0.0);
            case "BEVERAGE" -> BEVERAGE_MENU.getOrDefault(item, 0.0);
            case "SERVICE"  -> SERVICE_MENU.getOrDefault(item, 0.0);
            default         -> 0.0;
        };
    }

    private void updateTotal(Label priceLabel, Label totalLabel,
                              Spinner<Integer> qty, String cat, String item) {
        double price = getPrice(cat, item);
        double total = price * qty.getValue();
        totalLabel.setText("Total: Rs. " + String.format("%.2f", total));
    }

    private void styleComboBox(ComboBox<?> cb) {
        cb.setStyle(
            "-fx-background-color: #0d1520;" +
            "-fx-text-fill: white;" +
            "-fx-border-color: #c9a84c33;" +
            "-fx-border-radius: 6;"
        );
    }

    private void styleSpinner(Spinner<?> sp) {
        sp.setStyle(
            "-fx-background-color: #0d1520;" +
            "-fx-text-fill: white;" +
            "-fx-border-color: #c9a84c33;" +
            "-fx-border-radius: 6;"
        );
    }

    private Button createButton(String text, String color, String bg) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: " + bg + ";" +
            "-fx-text-fill: " + color + ";" +
            "-fx-border-color: " + color + ";" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 6 12;"
        );
        return btn;
    }

    private Label label(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Arial", 11));
        l.setTextFill(Color.web("#8899aa"));
        return l;
    }

    private void showMsg(Label lbl, String msg, String color) {
        lbl.setText(msg);
        lbl.setTextFill(Color.web(color));
    }
}