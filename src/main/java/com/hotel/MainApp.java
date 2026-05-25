package com.hotel;

import com.hotel.service.HotelService;
import com.hotel.controller.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

public class MainApp extends Application {

    private HotelService hotelService;
    private BorderPane mainLayout;
    private VBox sidebar;
    private StackPane contentArea;

    private DashboardController dashboardController;
    private RoomController roomController;
    private GuestController guestController;
    private BookingController bookingController;
    private ServiceController serviceController;
    private BillingController billingController;

    @Override
    public void start(Stage primaryStage) {
        hotelService = new HotelService();

        dashboardController = new DashboardController(hotelService);
        roomController      = new RoomController(hotelService);
        guestController     = new GuestController(hotelService);
        bookingController   = new BookingController(hotelService);
        serviceController   = new ServiceController(hotelService);
        billingController   = new BillingController(hotelService);

        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #0f1923;");

        buildTopBar();
        buildSidebar();

        contentArea = new StackPane();
        contentArea.setPadding(new Insets(20));

        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle(
            "-fx-background-color: #0f1923;" +
            "-fx-background: #0f1923;"
        );

        mainLayout.setCenter(scrollPane);
        showSection("DASHBOARD");

        Scene scene = new Scene(mainLayout, 1280, 780);
        scene.getStylesheets().add(
            getClass().getResource("/com/hotel/css/styles.css").toExternalForm()
        );

        primaryStage.setTitle("LuxeStay — Hotel Management System");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }

    private void buildTopBar() {
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(14, 24, 14, 24));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle(
            "-fx-background-color: #0d1520;" +
            "-fx-border-color: #c9a84c44;" +
            "-fx-border-width: 0 0 1 0;"
        );

        Label logo = new Label("✦ LUXESTAY");
        logo.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        logo.setTextFill(Color.web("#c9a84c"));

        Label tagline = new Label("  |  Hotel Management System");
        tagline.setFont(Font.font("Georgia", 13));
        tagline.setTextFill(Color.web("#8899aa"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        String dateStr = java.time.LocalDate.now().format(
            java.time.format.DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")
        );
        Label dateLabel = new Label("📅  " + dateStr);
        dateLabel.setFont(Font.font("Georgia", 12));
        dateLabel.setTextFill(Color.web("#8899aa"));

        topBar.getChildren().addAll(logo, tagline, spacer, dateLabel);
        mainLayout.setTop(topBar);
    }

    private void buildSidebar() {
        sidebar = new VBox(4);
        sidebar.setPrefWidth(210);
        sidebar.setPadding(new Insets(20, 10, 20, 10));
        sidebar.setStyle("-fx-background-color: #0d1520;");

        Label menuLabel = new Label("MAIN MENU");
        menuLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        menuLabel.setTextFill(Color.web("#445566"));
        menuLabel.setPadding(new Insets(0, 10, 10, 10));
        sidebar.getChildren().add(menuLabel);

        String[][] navItems = {
            {"🏠", "DASHBOARD"},
            {"🛏", "ROOMS"},
            {"👤", "GUESTS"},
            {"📋", "BOOKINGS"},
            {"🍽", "ROOM SERVICE"},
            {"💰", "BILLING"}
        };

        for (String[] item : navItems) {
            Button btn = createNavButton(item[0], item[1]);
            sidebar.getChildren().add(btn);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Bottom info box
        VBox infoBox = new VBox(4);
        infoBox.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10;"
        );

        Label appName = new Label("LuxeStay HMS");
        appName.setFont(Font.font("Georgia", FontWeight.BOLD, 12));
        appName.setTextFill(Color.web("#c9a84c"));

        Label version = new Label("Version 1.0.0");
        version.setFont(Font.font("Arial", 10));
        version.setTextFill(Color.web("#445566"));

        Label built = new Label("Built with JavaFX + Maven");
        built.setFont(Font.font("Arial", 10));
        built.setTextFill(Color.web("#445566"));
        built.setWrapText(true);

        infoBox.getChildren().addAll(appName, version, built);
        sidebar.getChildren().addAll(spacer, infoBox);
        mainLayout.setLeft(sidebar);
    }

    private Button createNavButton(String icon, String label) {
        Button btn = new Button(icon + "   " + label);
        btn.setPrefWidth(190);
        btn.setPrefHeight(44);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(0, 0, 0, 14));
        btn.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        btn.setStyle(navStyle(false));

        btn.setOnMouseEntered(e -> {
            if (!btn.getStyle().contains("#c9a84c44")) {
                btn.setStyle(navHoverStyle());
            }
        });
        btn.setOnMouseExited(e -> {
            if (!btn.getStyle().contains("#c9a84c44")) {
                btn.setStyle(navStyle(false));
            }
        });

        btn.setOnAction(e -> showSection(label));
        return btn;
    }

    private String navStyle(boolean active) {
        if (active) {
            return "-fx-background-color: #1a2a3a;" +
                   "-fx-text-fill: #c9a84c;" +
                   "-fx-background-radius: 8;" +
                   "-fx-cursor: hand;" +
                   "-fx-border-color: #c9a84c44;" +
                   "-fx-border-width: 0 0 0 3;" +
                   "-fx-border-radius: 0 8 8 0;";
        }
        return "-fx-background-color: transparent;" +
               "-fx-text-fill: #8899aa;" +
               "-fx-background-radius: 8;" +
               "-fx-cursor: hand;";
    }

    private String navHoverStyle() {
        return "-fx-background-color: #1a2a3a;" +
               "-fx-text-fill: #c9a84c;" +
               "-fx-background-radius: 8;" +
               "-fx-cursor: hand;";
    }

    private void showSection(String section) {
        // Update sidebar active state
        sidebar.getChildren().forEach(node -> {
            if (node instanceof Button btn) {
                boolean isActive = btn.getText().contains(section);
                btn.setStyle(navStyle(isActive));
            }
        });

        contentArea.getChildren().clear();

        switch (section) {
            case "DASHBOARD"    -> contentArea.getChildren().add(
                    dashboardController.getView());
            case "ROOMS"        -> contentArea.getChildren().add(
                    roomController.getView());
            case "GUESTS"       -> contentArea.getChildren().add(
                    guestController.getView());
            case "BOOKINGS"     -> contentArea.getChildren().add(
                    bookingController.getView());
            case "ROOM SERVICE" -> contentArea.getChildren().add(
                    serviceController.getView());
            case "BILLING"      -> contentArea.getChildren().add(
                    billingController.getView());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}