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

import java.time.LocalDate;
import java.util.List;

public class BookingController {

    private final HotelService hotelService;
    private TableView<Booking> table;

    public BookingController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    public VBox getView() {
        VBox view = new VBox(20);
        view.setPadding(new Insets(10));
        view.setStyle("-fx-background-color: #0f1923;");

        Label title = new Label("Booking Management");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#c9a84c"));

        Label subtitle = new Label("Create, manage and checkout bookings.");
        subtitle.setFont(Font.font("Georgia", 13));
        subtitle.setTextFill(Color.web("#8899aa"));

        VBox titleBox = new VBox(4, title, subtitle);

        // Form on top, table below
        VBox formBox  = buildForm();
        VBox tableBox = buildTable();

        view.getChildren().addAll(titleBox, formBox, tableBox);
        return view;
    }

    private VBox buildForm() {
        VBox box = new VBox(12);
        box.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 20;"
        );

        Label formTitle = new Label("New Booking");
        formTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        formTitle.setTextFill(Color.web("#c9a84c"));

        // Fields
        TextField guestIdField = createField("Guest ID (e.g. G0001)");

        DatePicker checkInPicker  = new DatePicker(LocalDate.now());
        DatePicker checkOutPicker = new DatePicker(LocalDate.now().plusDays(1));
        checkInPicker.setPrefWidth(Double.MAX_VALUE);
        checkOutPicker.setPrefWidth(Double.MAX_VALUE);
        styleDatePicker(checkInPicker);
        styleDatePicker(checkOutPicker);

        ComboBox<String> roomBox = new ComboBox<>();
        roomBox.setPromptText("Select Available Room");
        roomBox.setPrefWidth(Double.MAX_VALUE);
        styleComboBox(roomBox);
        refreshRoomComboForDates(roomBox,
            checkInPicker.getValue(), checkOutPicker.getValue());

        Spinner<Integer> adultsSpinner   = new Spinner<>(1, 10, 1);
        Spinner<Integer> childrenSpinner = new Spinner<>(0, 10, 0);
        adultsSpinner.setPrefWidth(Double.MAX_VALUE);
        childrenSpinner.setPrefWidth(Double.MAX_VALUE);
        styleSpinner(adultsSpinner);
        styleSpinner(childrenSpinner);

        TextArea requestsArea = new TextArea();
        requestsArea.setPromptText("Special requests (optional)...");
        requestsArea.setPrefHeight(60);
        requestsArea.setStyle(
            "-fx-background-color: #0d1520;" +
            "-fx-text-fill: white;" +
            "-fx-border-color: #c9a84c33;" +
            "-fx-border-radius: 6;" +
            "-fx-control-inner-background: #0d1520;"
        );

        Label billPreview = new Label("Select room and dates to see estimate");
        billPreview.setWrapText(true);
        billPreview.setFont(Font.font("Courier New", 12));
        billPreview.setTextFill(Color.web("#c9a84c"));
        billPreview.setMaxWidth(Double.MAX_VALUE);
        billPreview.setStyle(
            "-fx-background-color: #0d1520;" +
            "-fx-padding: 10;" +
            "-fx-background-radius: 6;"
        );

        // ── Row 1: Guest ID | Check-In | Check-Out ──────────────
        GridPane row1 = new GridPane();
        row1.setHgap(14);
        row1.setVgap(6);
        ColumnConstraints c33a = new ColumnConstraints();
        c33a.setPercentWidth(33);
        ColumnConstraints c33b = new ColumnConstraints();
        c33b.setPercentWidth(33);
        ColumnConstraints c33c = new ColumnConstraints();
        c33c.setPercentWidth(34);
        row1.getColumnConstraints().addAll(c33a, c33b, c33c);

        row1.add(label("Guest ID"),       0, 0);
        row1.add(label("Check-In Date"),  1, 0);
        row1.add(label("Check-Out Date"), 2, 0);
        row1.add(guestIdField,            0, 1);
        row1.add(checkInPicker,           1, 1);
        row1.add(checkOutPicker,          2, 1);

        // ── Row 2: Room (wide) | Adults | Children ──────────────
        GridPane row2 = new GridPane();
        row2.setHgap(14);
        row2.setVgap(6);
        ColumnConstraints c50 = new ColumnConstraints();
        c50.setPercentWidth(50);
        ColumnConstraints c25a = new ColumnConstraints();
        c25a.setPercentWidth(25);
        ColumnConstraints c25b = new ColumnConstraints();
        c25b.setPercentWidth(25);
        row2.getColumnConstraints().addAll(c50, c25a, c25b);

        row2.add(label("Available Room"), 0, 0);
        row2.add(label("Adults"),         1, 0);
        row2.add(label("Children"),       2, 0);
        row2.add(roomBox,                 0, 1);
        row2.add(adultsSpinner,           1, 1);
        row2.add(childrenSpinner,         2, 1);

        // ── Row 3: Special Requests | Bill Preview ───────────────
        GridPane row3 = new GridPane();
        row3.setHgap(14);
        row3.setVgap(6);
        ColumnConstraints c50a = new ColumnConstraints();
        c50a.setPercentWidth(50);
        ColumnConstraints c50b = new ColumnConstraints();
        c50b.setPercentWidth(50);
        row3.getColumnConstraints().addAll(c50a, c50b);

        row3.add(label("Special Requests"), 0, 0);
        row3.add(label("Bill Estimate"),    1, 0);
        row3.add(requestsArea,              0, 1);
        row3.add(billPreview,               1, 1);

        // ── Bill preview logic ───────────────────────────────────
        Runnable updatePreview = () -> {
            String roomVal = roomBox.getValue();
            LocalDate in   = checkInPicker.getValue();
            LocalDate out  = checkOutPicker.getValue();
            if (roomVal != null && in != null &&
                out != null && out.isAfter(in)) {
                try {
                    int roomNum = Integer.parseInt(roomVal.split(" ")[1]);
                    hotelService.getRoomByNumber(roomNum).ifPresent(room -> {
                        long nights  = java.time.temporal.ChronoUnit.DAYS
                                        .between(in, out);
                        double base  = nights * room.getPricePerNight();
                        double tax   = base * 0.18;
                        double total = base + tax;
                        billPreview.setText(
                            "Nights     : " + nights + "\n" +
                            "Rate       : Rs." + room.getPricePerNight() + "/night\n" +
                            "Base       : Rs." + String.format("%.2f", base) + "\n" +
                            "GST (18%)  : Rs." + String.format("%.2f", tax) + "\n" +
                            "Est. Total : Rs." + String.format("%.2f", total)
                        );
                    });
                } catch (Exception ignored) {}
            }
        };

        checkInPicker.setOnAction(e -> {
            refreshRoomComboForDates(roomBox,
                checkInPicker.getValue(), checkOutPicker.getValue());
            updatePreview.run();
        });
        checkOutPicker.setOnAction(e -> {
            refreshRoomComboForDates(roomBox,
                checkInPicker.getValue(), checkOutPicker.getValue());
            updatePreview.run();
        });
        roomBox.setOnAction(e -> updatePreview.run());

        // ── Button row ───────────────────────────────────────────
        Label msgLabel = new Label();
        msgLabel.setWrapText(true);
        msgLabel.setFont(Font.font("Arial", 12));

        Button bookBtn = createButton("📋  Create Booking", "#c9a84c", "#0d1520");
        bookBtn.setPrefWidth(200);

        bookBtn.setOnAction(e -> {
            try {
                String guestId  = guestIdField.getText().trim();
                String roomVal  = roomBox.getValue();
                LocalDate in    = checkInPicker.getValue();
                LocalDate out   = checkOutPicker.getValue();
                int adults      = adultsSpinner.getValue();
                int children    = childrenSpinner.getValue();
                String requests = requestsArea.getText();

                if (guestId.isEmpty() || roomVal == null ||
                    in == null || out == null) {
                    showMsg(msgLabel,
                        "Please fill all required fields!", "#f44336");
                    return;
                }
                if (!out.isAfter(in)) {
                    showMsg(msgLabel,
                        "Check-out must be after check-in!", "#f44336");
                    return;
                }

                var optGuest = hotelService.getGuestById(guestId);
                if (optGuest.isEmpty()) {
                    showMsg(msgLabel,
                        "Guest ID not found! Register guest first.",
                        "#f44336");
                    return;
                }

                int roomNum = Integer.parseInt(roomVal.split(" ")[1]);
                var optRoom = hotelService.getRoomByNumber(roomNum);
                if (optRoom.isEmpty()) {
                    showMsg(msgLabel, "Room not found!", "#f44336");
                    return;
                }

                Room room   = optRoom.get();
                Guest guest = optGuest.get();
                String bookingId = hotelService.generateBookingId();

                Booking booking = new Booking(
                    bookingId, guestId, guest.getName(),
                    roomNum, room.getType(), in, out,
                    room.getPricePerNight(), adults, children
                );
                booking.setSpecialRequests(requests);
                hotelService.addBooking(booking);

                refreshTable();
                refreshRoomComboForDates(roomBox, in, out);
                guestIdField.clear();
                requestsArea.clear();
                billPreview.setText("Select room and dates to see estimate");
                showMsg(msgLabel,
                    "✅ Booking created! ID: " + bookingId, "#4caf50");

            } catch (IllegalStateException ex) {
                showMsg(msgLabel, "❌ " + ex.getMessage(), "#f44336");
            } catch (Exception ex) {
                showMsg(msgLabel,
                    "❌ Error: " + ex.getMessage(), "#f44336");
            }
        });

        HBox btnRow = new HBox(16, bookBtn, msgLabel);
        btnRow.setAlignment(Pos.CENTER_LEFT);

        box.getChildren().addAll(
            formTitle, row1, row2, row3, btnRow);
        return box;
    }

    @SuppressWarnings("unchecked")
    private VBox buildTable() {
        VBox box = new VBox(10);
        box.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 16;"
        );

        HBox filterRow = new HBox(10);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> filterStatus = new ComboBox<>();
        filterStatus.getItems().addAll(
            "ALL", "CONFIRMED", "CHECKED_IN",
            "CHECKED_OUT", "CANCELLED");
        filterStatus.setValue("ALL");
        styleComboBox(filterStatus);

        Button filterBtn  = createButton("Filter",  "#c9a84c", "#0d1520");
        Button refreshBtn = createButton("Refresh", "#4caf50", "#0d1520");

        filterRow.getChildren().addAll(
            new Label("Status:") {{
                setTextFill(Color.web("#8899aa")); }},
            filterStatus, filterBtn, refreshBtn
        );

        table = new TableView<>();
        table.setStyle("-fx-background-color: transparent;");
        table.setPrefHeight(350);
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        TableColumn<Booking, String> idCol = new TableColumn<>("Booking ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        idCol.setPrefWidth(110);

        TableColumn<Booking, String> guestCol = new TableColumn<>("Guest");
        guestCol.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        guestCol.setPrefWidth(140);

        TableColumn<Booking, Integer> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        roomCol.setPrefWidth(70);

        TableColumn<Booking, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        typeCol.setPrefWidth(90);

        TableColumn<Booking, String> inCol = new TableColumn<>("Check In");
        inCol.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        inCol.setPrefWidth(110);

        TableColumn<Booking, String> outCol = new TableColumn<>("Check Out");
        outCol.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        outCol.setPrefWidth(110);

        TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(110);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(item);
                setStyle(switch (item) {
                    case "CONFIRMED"   ->
                        "-fx-text-fill: #64b5f6; -fx-font-weight: bold;";
                    case "CHECKED_IN"  ->
                        "-fx-text-fill: #4caf50; -fx-font-weight: bold;";
                    case "CHECKED_OUT" ->
                        "-fx-text-fill: #8899aa; -fx-font-weight: bold;";
                    case "CANCELLED"   ->
                        "-fx-text-fill: #f44336; -fx-font-weight: bold;";
                    default -> "-fx-text-fill: white;";
                });
            }
        });

        TableColumn<Booking, Double> amtCol = new TableColumn<>("Amount");
        amtCol.setCellValueFactory(new PropertyValueFactory<>("finalAmount"));
        amtCol.setPrefWidth(120);
        amtCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText("Rs. " + String.format("%.2f", item));
                setStyle("-fx-text-fill: #c9a84c;");
            }
        });

        TableColumn<Booking, String> payCol = new TableColumn<>("Payment");
        payCol.setCellValueFactory(new PropertyValueFactory<>("paymentMode"));
        payCol.setPrefWidth(90);

        TableColumn<Booking, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(260);
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button checkInBtn  =
                createButton("Check In",  "#4caf50", "#0d1520");
            final Button checkOutBtn =
                createButton("Check Out", "#c9a84c", "#0d1520");
            final Button cancelBtn   =
                createButton("Cancel",    "#f44336", "#0d1520");
            final HBox hbox =
                new HBox(6, checkInBtn, checkOutBtn, cancelBtn);

            {
                checkInBtn.setOnAction(e -> {
                    Booking b = getTableView().getItems().get(getIndex());
                    if (!b.getStatus().equals("CONFIRMED")) {
                        showAlert("Can only check-in CONFIRMED bookings.");
                        return;
                    }
                    hotelService.checkIn(b.getBookingId());
                    refreshTable();
                });

                checkOutBtn.setOnAction(e -> {
                    Booking b = getTableView().getItems().get(getIndex());
                    if (!b.getStatus().equals("CHECKED_IN")) {
                        showAlert("Can only check-out CHECKED_IN bookings.");
                        return;
                    }
                    showCheckoutDialog(b);
                });

                cancelBtn.setOnAction(e -> {
                    Booking b = getTableView().getItems().get(getIndex());
                    if (b.getStatus().equals("CHECKED_OUT") ||
                        b.getStatus().equals("CANCELLED")) {
                        showAlert("Cannot cancel this booking.");
                        return;
                    }
                    Alert confirm = new Alert(
                        Alert.AlertType.CONFIRMATION,
                        "Cancel booking " + b.getBookingId() + "?",
                        ButtonType.YES, ButtonType.NO);
                    confirm.showAndWait().ifPresent(btn -> {
                        if (btn == ButtonType.YES) {
                            hotelService.cancelBooking(b.getBookingId());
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
            idCol, guestCol, roomCol, typeCol,
            inCol, outCol, statusCol, amtCol,
            payCol, actionCol
        );
        refreshTable();

        filterBtn.setOnAction(e -> {
            String status = filterStatus.getValue();
            table.getItems().clear();
            hotelService.getAllBookings().stream()
                .filter(b -> status.equals("ALL") ||
                             b.getStatus().equals(status))
                .forEach(table.getItems()::add);
        });

        refreshBtn.setOnAction(e -> refreshTable());

        box.getChildren().addAll(filterRow, table);
        return box;
    }

    private void showCheckoutDialog(Booking booking) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Checkout — " + booking.getBookingId());
        dialog.setHeaderText(
            "Complete checkout for " + booking.getGuestName());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField discountField = new TextField("0");
        discountField.setStyle(
            "-fx-background-color: #0d1520; -fx-text-fill: white;");

        ComboBox<String> paymentMode = new ComboBox<>();
        paymentMode.getItems().addAll("CASH", "CARD", "UPI");
        paymentMode.setValue("CASH");

        grid.add(new Label("Discount (Rs.):"), 0, 0);
        grid.add(discountField,                1, 0);
        grid.add(new Label("Payment Mode:"),   0, 1);
        grid.add(paymentMode,                  1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes()
            .addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                try {
                    double discount = Double.parseDouble(
                        discountField.getText().trim());
                    String mode = paymentMode.getValue();
                    hotelService.checkOut(
                        booking.getBookingId(), discount, mode);
                    refreshTable();
                    showAlert("✅ Checkout successful! Invoice generated.");
                } catch (Exception e) {
                    showAlert("Error during checkout: " + e.getMessage());
                }
            }
        });
    }

    private void refreshTable() {
        table.getItems().clear();
        table.getItems().addAll(hotelService.getAllBookings());
    }

    private void refreshRoomComboForDates(ComboBox<String> roomBox,
                                           LocalDate checkIn,
                                           LocalDate checkOut) {
        roomBox.getItems().clear();
        List<Room> available;
        if (checkIn != null && checkOut != null &&
            checkOut.isAfter(checkIn)) {
            available = hotelService
                .getAvailableRoomsForDates(checkIn, checkOut);
        } else {
            available = hotelService.getAvailableRooms();
        }
        available.forEach(r ->
            roomBox.getItems().add(
                "Room " + r.getRoomNumber() +
                " (" + r.getType() + ")" +
                " - Rs." + r.getPricePerNight()
            )
        );
    }

    private void showAlert(String msg) {
        Alert a = new Alert(
            Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.showAndWait();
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

    private void styleDatePicker(DatePicker dp) {
        dp.setStyle(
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