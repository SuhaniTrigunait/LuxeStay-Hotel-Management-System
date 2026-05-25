package com.hotel.controller;

import com.hotel.model.Booking;
import com.hotel.model.Guest;
import com.hotel.service.HotelService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.util.List;

public class GuestController {

    private final HotelService hotelService;
    private TableView<Guest> table;

    public GuestController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    public VBox getView() {
        VBox view = new VBox(20);
        view.setPadding(new Insets(10));
        view.setStyle("-fx-background-color: #0f1923;");

        Label title = new Label("Guest Management");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#c9a84c"));

        Label subtitle = new Label("Register and manage hotel guests.");
        subtitle.setFont(Font.font("Georgia", 13));
        subtitle.setTextFill(Color.web("#8899aa"));

        VBox titleBox = new VBox(4, title, subtitle);

        HBox content = new HBox(16);
        VBox formBox  = buildForm();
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

        // Search bar
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = createField("Search by name or ID...");
        searchField.setPrefWidth(250);
        Button searchBtn = createButton("🔍 Search", "#64b5f6", "#0d1520");
        Button refreshBtn = createButton("Refresh", "#4caf50", "#0d1520");

        searchRow.getChildren().addAll(searchField, searchBtn, refreshBtn);

        table = new TableView<>();
        table.setStyle("-fx-background-color: transparent;");
        table.setPrefHeight(300);
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        TableColumn<Guest, String> idCol       = new TableColumn<>("Guest ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("guestId"));

        TableColumn<Guest, String> nameCol     = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Guest, String> emailCol    = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Guest, String> phoneCol    = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Guest, String> idTypeCol   = new TableColumn<>("ID Type");
        idTypeCol.setCellValueFactory(new PropertyValueFactory<>("idType"));

        TableColumn<Guest, String> idProofCol  = new TableColumn<>("ID Number");
        idProofCol.setCellValueFactory(new PropertyValueFactory<>("idProof"));

        TableColumn<Guest, String> natCol      = new TableColumn<>("Nationality");
        natCol.setCellValueFactory(new PropertyValueFactory<>("nationality"));

        TableColumn<Guest, Void> historyCol    = new TableColumn<>("History");
        historyCol.setCellFactory(col -> new TableCell<>() {
            final Button histBtn = createButton("View", "#c9a84c", "#0d1520");
            {
                histBtn.setOnAction(e -> {
                    Guest g = getTableView().getItems().get(getIndex());
                    showBookingHistory(g);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : histBtn);
            }
        });

        table.getColumns().addAll(
                idCol, nameCol, emailCol, phoneCol, idTypeCol, idProofCol, natCol, historyCol);
        refreshTable();

        searchBtn.setOnAction(e -> {
            String query = searchField.getText().trim().toLowerCase();
            table.getItems().clear();
            // Week 8: Iterator usage
            java.util.Iterator<Guest> it = hotelService.getAllGuests().iterator();
            while (it.hasNext()) {
                Guest g = it.next();
                if (g.getName().toLowerCase().contains(query) ||
                    g.getGuestId().toLowerCase().contains(query)) {
                    table.getItems().add(g);
                }
            }
        });

        refreshBtn.setOnAction(e -> refreshTable());

        box.getChildren().addAll(searchRow, table);
        return box;
    }

    private void showBookingHistory(Guest guest) {
    List<Booking> history = hotelService.getBookingsByGuest(guest.getGuestId());

    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("Booking History — " + guest.getName());
    alert.setHeaderText("Total Bookings: " + history.size());

    StringBuilder sb = new StringBuilder();
    if (history.isEmpty()) {
        sb.append("No bookings found for this guest.");
    } else {
        for (Booking b : history) {
            sb.append("Booking ID : ").append(b.getBookingId()).append("\n");
            sb.append("Room       : ").append(b.getRoomNumber()).append("\n");
            sb.append("Check In   : ").append(b.getCheckInDate()).append("\n");
            sb.append("Check Out  : ").append(b.getCheckOutDate()).append("\n");
            sb.append("Status     : ").append(b.getStatus()).append("\n");
            sb.append("Amount     : Rs.").append(b.getFinalAmount()).append("\n");
            sb.append("─────────────────────────────\n");
        }
    }

    TextArea ta = new TextArea(sb.toString());
    ta.setEditable(false);
    ta.setPrefSize(420, 300);
    ta.setStyle(
        "-fx-background-color: white;" +
        "-fx-text-fill: #222222;" +
        "-fx-font-family: 'Courier New';" +
        "-fx-font-size: 13px;" +
        "-fx-control-inner-background: white;" +
        "-fx-border-color: #cccccc;" +
        "-fx-border-radius: 6;"
    );

    alert.getDialogPane().setContent(ta);
    alert.getDialogPane().setStyle("-fx-background-color: white;");
    alert.showAndWait();
}

    private VBox buildForm() {
        VBox box = new VBox(12);
        box.setPrefWidth(270);
        box.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 20;"
        );

        Label formTitle = new Label("Register Guest");
        formTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        formTitle.setTextFill(Color.web("#c9a84c"));

        TextField nameField    = createField("Full Name");
        TextField emailField   = createField("Email Address");
        TextField phoneField   = createField("Phone Number");
        TextField addressField = createField("Address");
        TextField natField     = createField("Nationality");

        ComboBox<String> idTypeBox = new ComboBox<>();
        idTypeBox.getItems().addAll("Aadhaar", "Passport", "Driving License", "Voter ID");
        idTypeBox.setPromptText("ID Type");
        idTypeBox.setPrefWidth(Double.MAX_VALUE);
        styleComboBox(idTypeBox);

        TextField idProofField = createField("ID Number");

        Label msgLabel = new Label();
        msgLabel.setWrapText(true);
        msgLabel.setFont(Font.font("Arial", 12));

        Button addBtn = createButton("➕  Register Guest", "#c9a84c", "#0d1520");
        addBtn.setPrefWidth(Double.MAX_VALUE);

        addBtn.setOnAction(e -> {
            try {
                String name    = nameField.getText().trim();
                String email   = emailField.getText().trim();
                String phone   = phoneField.getText().trim();
                String address = addressField.getText().trim();
                String nat     = natField.getText().trim();
                String idType  = idTypeBox.getValue();
                String idProof = idProofField.getText().trim();

                if (name.isEmpty() || email.isEmpty() || phone.isEmpty() ||
                    idType == null || idProof.isEmpty()) {
                    showMsg(msgLabel, "Please fill all required fields!", "#f44336");
                    return;
                }

                String guestId = hotelService.generateGuestId();
                Guest guest = new Guest(guestId, name, email, phone,
                                        idType, idProof, address, nat);
                hotelService.addGuest(guest);
                refreshTable();
                clearFields(nameField, emailField, phoneField,
                            addressField, natField, idProofField);
                idTypeBox.setValue(null);
                showMsg(msgLabel, "✅ Guest registered! ID: " + guestId, "#4caf50");

            } catch (Exception ex) {
                showMsg(msgLabel, "❌ " + ex.getMessage(), "#f44336");
            }
        });

        box.getChildren().addAll(
            formTitle,
            label("Full Name"),    nameField,
            label("Email"),        emailField,
            label("Phone"),        phoneField,
            label("Address"),      addressField,
            label("Nationality"),  natField,
            label("ID Type"),      idTypeBox,
            label("ID Number"),    idProofField,
            addBtn, msgLabel
        );
        return box;
    }

    private void refreshTable() {
        table.getItems().clear();
        table.getItems().addAll(hotelService.getAllGuests());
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