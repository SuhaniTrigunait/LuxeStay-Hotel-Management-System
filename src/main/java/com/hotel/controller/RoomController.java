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

public class RoomController {

    private final HotelService hotelService;
    private TableView<Room> table;

    public RoomController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    public VBox getView() {
        VBox view = new VBox(20);
        view.setPadding(new Insets(10));
        view.setStyle("-fx-background-color: #0f1923;");

        // Title
        Label title = new Label("Room Management");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#c9a84c"));

        Label subtitle = new Label("Add, view and manage all hotel rooms.");
        subtitle.setFont(Font.font("Georgia", 13));
        subtitle.setTextFill(Color.web("#8899aa"));

        VBox titleBox = new VBox(4, title, subtitle);

        // Main content
        HBox content = new HBox(16);
        VBox formBox = buildForm();
        VBox tableBox = buildTable();
        HBox.setHgrow(tableBox, Priority.ALWAYS);
        content.getChildren().addAll(formBox, tableBox);

        view.getChildren().addAll(titleBox, content);
        return view;
    }

    @SuppressWarnings("unchecked")
    private VBox buildTable() {
        VBox box = new VBox(10);
        box.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 16;"
        );

        // Filter row
        HBox filterRow = new HBox(10);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> filterType = new ComboBox<>();
        filterType.getItems().addAll("ALL", "SINGLE", "DOUBLE", "DELUXE", "SUITE");
        filterType.setValue("ALL");
        filterType.setStyle(
            "-fx-background-color: #0d1520;" +
            "-fx-text-fill: white;" +
            "-fx-border-color: #c9a84c33;" +
            "-fx-border-radius: 6;"
        );

        ComboBox<String> filterStatus = new ComboBox<>();
        filterStatus.getItems().addAll("ALL", "AVAILABLE", "OCCUPIED", "MAINTENANCE");
        filterStatus.setValue("ALL");
        filterStatus.setStyle(
            "-fx-background-color: #0d1520;" +
            "-fx-text-fill: white;" +
            "-fx-border-color: #c9a84c33;" +
            "-fx-border-radius: 6;"
        );

        Button filterBtn = createButton("Filter", "#c9a84c", "#0d1520");
        Button sortBtn   = createButton("Sort by Price", "#64b5f6", "#0d1520");
        Button refreshBtn = createButton("Refresh", "#4caf50", "#0d1520");

        filterRow.getChildren().addAll(
            new Label("Type:") {{ setTextFill(Color.web("#8899aa")); }},
            filterType,
            new Label("Status:") {{ setTextFill(Color.web("#8899aa")); }},
            filterStatus,
            filterBtn, sortBtn, refreshBtn
        );

        // Table
        table = new TableView<>();
        table.setStyle("-fx-background-color: transparent;");
        table.setPrefHeight(450);
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        TableColumn<Room, Integer> numCol    = new TableColumn<>("Room No.");
        numCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));

        TableColumn<Room, String> typeCol   = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<Room, Integer> floorCol  = new TableColumn<>("Floor");
        floorCol.setCellValueFactory(new PropertyValueFactory<>("floor"));

        TableColumn<Room, Double> priceCol  = new TableColumn<>("Price/Night");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("pricePerNight"));

        TableColumn<Room, String> amenCol   = new TableColumn<>("Amenities");
        amenCol.setCellValueFactory(new PropertyValueFactory<>("amenities"));

        TableColumn<Room, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "AVAILABLE"   -> "-fx-text-fill: #4caf50; -fx-font-weight: bold;";
                    case "OCCUPIED"    -> "-fx-text-fill: #f44336; -fx-font-weight: bold;";
                    case "MAINTENANCE" -> "-fx-text-fill: #ffa726; -fx-font-weight: bold;";
                    default            -> "-fx-text-fill: white;";
                });
            }
        });

        // Actions column
        TableColumn<Room, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button maintBtn   = createButton("Maintenance", "#ffa726", "#0d1520");
            final Button deleteBtn  = createButton("Delete", "#f44336", "#0d1520");
            final HBox   hbox       = new HBox(6, maintBtn, deleteBtn);

            {
                maintBtn.setOnAction(e -> {
                    Room room = getTableView().getItems().get(getIndex());
                    room.setStatus(room.getStatus().equals("MAINTENANCE")
                            ? "AVAILABLE" : "MAINTENANCE");
                    hotelService.updateRoom(room);
                    refreshTable();
                });
                deleteBtn.setOnAction(e -> {
                    Room room = getTableView().getItems().get(getIndex());
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Delete Room " + room.getRoomNumber() + "?",
                            ButtonType.YES, ButtonType.NO);
                    confirm.showAndWait().ifPresent(btn -> {
                        if (btn == ButtonType.YES) {
                            hotelService.deleteRoom(room.getRoomNumber());
                            refreshTable();
                        }
                    });
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        });

        table.getColumns().addAll(
                numCol, typeCol, floorCol, priceCol, amenCol, statusCol, actionCol);
        refreshTable();

        // Filter actions
        filterBtn.setOnAction(e -> {
            String type   = filterType.getValue();
            String status = filterStatus.getValue();
            table.getItems().clear();
            hotelService.getAllRooms().stream()
                .filter(r -> type.equals("ALL")   || r.getType().equals(type))
                .filter(r -> status.equals("ALL") || r.getStatus().equals(status))
                .forEach(table.getItems()::add);
        });

        sortBtn.setOnAction(e -> {
            table.getItems().clear();
            table.getItems().addAll(hotelService.getRoomsSortedByPrice());
        });

        refreshBtn.setOnAction(e -> refreshTable());

        box.getChildren().addAll(filterRow, table);
        return box;
    }

    private VBox buildForm() {
        VBox box = new VBox(12);
        box.setPrefWidth(260);
        box.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 20;"
        );

        Label formTitle = new Label("Add New Room");
        formTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        formTitle.setTextFill(Color.web("#c9a84c"));

        TextField roomNumField = createField("Room Number");
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("SINGLE", "DOUBLE", "DELUXE", "SUITE");
        typeBox.setPromptText("Room Type");
        typeBox.setPrefWidth(Double.MAX_VALUE);
        styleComboBox(typeBox);

        TextField priceField    = createField("Price Per Night");
        TextField floorField    = createField("Floor Number");
        TextField amenField     = createField("Amenities");

        // Week 2: Enum usage - auto-fill price from RoomType enum
        typeBox.setOnAction(e -> {
            if (typeBox.getValue() != null) {
                try {
                    RoomType rt = RoomType.valueOf(typeBox.getValue());
                    priceField.setText(String.valueOf(rt.getPricePerNight()));
                    amenField.setText(rt.getDefaultAmenities());
                } catch (Exception ignored) {}
            }
        });

        Label msgLabel = new Label();
        msgLabel.setWrapText(true);
        msgLabel.setFont(Font.font("Arial", 12));

        Button addBtn = createButton("➕  Add Room", "#c9a84c", "#0d1520");
        addBtn.setPrefWidth(Double.MAX_VALUE);

        addBtn.setOnAction(e -> {
            try {
                int roomNum     = Integer.parseInt(roomNumField.getText().trim());
                String type     = typeBox.getValue();
                double price    = Double.parseDouble(priceField.getText().trim());
                int floor       = Integer.parseInt(floorField.getText().trim());
                String amenities = amenField.getText().trim();

                if (type == null || amenities.isEmpty()) {
                    showMsg(msgLabel, "Please fill all fields!", "#f44336");
                    return;
                }

                // Week 1: Polymorphism - create correct subclass
                Room room;
                if (type.equals("DELUXE") || type.equals("SUITE")) {
                    room = new DeluxeRoom(roomNum, floor, true, true, false);
                } else {
                    room = new StandardRoom(roomNum, floor, true, true);
                }
                room.setPricePerNight(price);
                room.setAmenities(amenities);

                hotelService.addRoom(room);
                refreshTable();
                clearFields(roomNumField, priceField, floorField, amenField);
                typeBox.setValue(null);
                showMsg(msgLabel, "✅ Room added successfully!", "#4caf50");

            } catch (NumberFormatException ex) {
                showMsg(msgLabel, "❌ Invalid number format!", "#f44336");
            } catch (Exception ex) {
                showMsg(msgLabel, "❌ " + ex.getMessage(), "#f44336");
            }
        });

        box.getChildren().addAll(
            formTitle,
            label("Room Number"), roomNumField,
            label("Room Type"),   typeBox,
            label("Price/Night"), priceField,
            label("Floor"),       floorField,
            label("Amenities"),   amenField,
            addBtn, msgLabel
        );
        return box;
    }

    private void refreshTable() {
        table.getItems().clear();
        table.getItems().addAll(hotelService.getAllRooms());
    }

    private TextField createField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(
            "-fx-background-color: #0d1520;" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #445566;" +
            "-fx-border-color: #c9a84c33;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 8;"
        );
        return tf;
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

    private void styleComboBox(ComboBox<?> cb) {
        cb.setStyle(
            "-fx-background-color: #0d1520;" +
            "-fx-text-fill: white;" +
            "-fx-border-color: #c9a84c33;" +
            "-fx-border-radius: 6;"
        );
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

    private void clearFields(TextField... fields) {
        for (TextField f : fields) f.clear();
    }
}