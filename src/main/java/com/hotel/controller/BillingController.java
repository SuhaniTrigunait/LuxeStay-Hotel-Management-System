package com.hotel.controller;

import com.hotel.model.*;
import com.hotel.service.HotelService;
import com.hotel.util.EmailService;
import com.hotel.util.SerializationUtil;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.util.List;

public class BillingController {

    private final HotelService hotelService;
    private TableView<Invoice> table;
    private TextArea invoicePreview;

    public BillingController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    public VBox getView() {
        VBox view = new VBox(20);
        view.setPadding(new Insets(10));
        view.setStyle("-fx-background-color: #0f1923;");

        Label title = new Label("Billing & Invoices");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#c9a84c"));

        Label subtitle = new Label("View, download, print and email invoices.");
        subtitle.setFont(Font.font("Georgia", 13));
        subtitle.setTextFill(Color.web("#8899aa"));

        VBox titleBox = new VBox(4, title, subtitle);

        HBox content = new HBox(16);
        VBox tableBox   = buildInvoiceTable();
        VBox previewBox = buildPreviewPanel();
        HBox.setHgrow(tableBox, Priority.ALWAYS);
        content.getChildren().addAll(tableBox, previewBox);

        view.getChildren().addAll(titleBox, content);
        return view;
    }

    @SuppressWarnings("unchecked")
    private VBox buildInvoiceTable() {
        VBox box = new VBox(10);
        box.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 16;"
        );

        Label tableTitle = new Label("All Invoices");
        tableTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        tableTitle.setTextFill(Color.web("#c9a84c"));

        Button refreshBtn = createButton("🔄 Refresh", "#4caf50", "#0d1520");
        refreshBtn.setOnAction(e -> refreshTable());

        HBox headerRow = new HBox(10, tableTitle);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        headerRow.getChildren().addAll(spacer, refreshBtn);

        table = new TableView<>();
        table.setStyle("-fx-background-color: transparent;");
        table.setPrefHeight(500);
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        TableColumn<Invoice, String> invIdCol   = new TableColumn<>("Invoice ID");
        invIdCol.setCellValueFactory(new PropertyValueFactory<>("invoiceId"));

        TableColumn<Invoice, String> bookCol    = new TableColumn<>("Booking");
        bookCol.setCellValueFactory(new PropertyValueFactory<>("bookingId"));

        TableColumn<Invoice, String> guestCol   = new TableColumn<>("Guest");
        guestCol.setCellValueFactory(new PropertyValueFactory<>("guestName"));

        TableColumn<Invoice, Integer> roomCol   = new TableColumn<>("Room");
        roomCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));

        TableColumn<Invoice, String> dateCol    = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("invoiceDate"));

        TableColumn<Invoice, Double> roomChgCol = new TableColumn<>("Room Charges");
        roomChgCol.setCellValueFactory(new PropertyValueFactory<>("roomCharges"));

        TableColumn<Invoice, Double> svcChgCol  = new TableColumn<>("Service");
        svcChgCol.setCellValueFactory(new PropertyValueFactory<>("serviceCharges"));

        TableColumn<Invoice, Double> taxCol     = new TableColumn<>("GST");
        taxCol.setCellValueFactory(new PropertyValueFactory<>("taxAmount"));

        TableColumn<Invoice, Double> totalCol   = new TableColumn<>("Total");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("finalAmount"));
        totalCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText("Rs. " + String.format("%.2f", item));
                setStyle("-fx-text-fill: #c9a84c; -fx-font-weight: bold;");
            }
        });

        TableColumn<Invoice, String> payCol     = new TableColumn<>("Payment");
        payCol.setCellValueFactory(new PropertyValueFactory<>("paymentMode"));

        table.getColumns().addAll(
            invIdCol, bookCol, guestCol, roomCol, dateCol,
            roomChgCol, svcChgCol, taxCol, totalCol, payCol
        );
        refreshTable();

        // Click to preview
        table.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) showInvoicePreview(newVal);
            }
        );

        box.getChildren().addAll(headerRow, table);
        return box;
    }

    private VBox buildPreviewPanel() {
        VBox box = new VBox(12);
        box.setPrefWidth(320);
        box.setStyle(
            "-fx-background-color: #1a2332;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 20;"
        );

        Label panelTitle = new Label("Invoice Preview");
        panelTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        panelTitle.setTextFill(Color.web("#c9a84c"));

        invoicePreview = new TextArea("Select an invoice to preview...");
        invoicePreview.setEditable(false);
        invoicePreview.setPrefHeight(350);
        invoicePreview.setStyle(
            "-fx-background-color: #0d1520;" +
            "-fx-text-fill: #c9a84c;" +
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 12;" +
            "-fx-control-inner-background: #0d1520;" +
            "-fx-border-color: #c9a84c33;" +
            "-fx-border-radius: 6;"
        );

        // Action buttons
        Button pdfBtn   = createButton("📄  Download PDF", "#c9a84c", "#0d1520");
        Button printBtn = createButton("🖨  Print",        "#64b5f6", "#0d1520");
        Button emailBtn = createButton("📧  Email Guest",  "#4caf50", "#0d1520");

        pdfBtn.setPrefWidth(Double.MAX_VALUE);
        printBtn.setPrefWidth(Double.MAX_VALUE);
        emailBtn.setPrefWidth(Double.MAX_VALUE);

        Label msgLabel = new Label();
        msgLabel.setWrapText(true);
        msgLabel.setFont(Font.font("Arial", 12));

        pdfBtn.setOnAction(e -> {
            Invoice inv = table.getSelectionModel().getSelectedItem();
            if (inv == null) {
                showMsg(msgLabel, "Please select an invoice first!", "#f44336");
                return;
            }
            downloadPDF(inv, msgLabel);
        });

        printBtn.setOnAction(e -> {
            Invoice inv = table.getSelectionModel().getSelectedItem();
            if (inv == null) {
                showMsg(msgLabel, "Please select an invoice first!", "#f44336");
                return;
            }
            printInvoice(msgLabel);
        });

        emailBtn.setOnAction(e -> {
            Invoice inv = table.getSelectionModel().getSelectedItem();
            if (inv == null) {
                showMsg(msgLabel, "Please select an invoice first!", "#f44336");
                return;
            }
            sendEmail(inv, msgLabel);
        });

        box.getChildren().addAll(
            panelTitle, invoicePreview,
            pdfBtn, printBtn, emailBtn, msgLabel
        );
        return box;
    }

    private void showInvoicePreview(Invoice inv) {
        List<ServiceOrder> orders = inv.getServiceOrders();
        StringBuilder sb = new StringBuilder();

        sb.append("╔══════════════════════════════════╗\n");
        sb.append("║       ✦  LUXESTAY HOTEL  ✦       ║\n");
        sb.append("╚══════════════════════════════════╝\n\n");
        sb.append("  INVOICE: ").append(inv.getInvoiceId()).append("\n");
        sb.append("  Date   : ").append(inv.getInvoiceDate()).append("\n\n");
        sb.append("──────────────────────────────────\n");
        sb.append("  GUEST DETAILS\n");
        sb.append("──────────────────────────────────\n");
        sb.append("  Name   : ").append(inv.getGuestName()).append("\n");
        sb.append("  Email  : ").append(inv.getGuestEmail()).append("\n");
        sb.append("  Phone  : ").append(inv.getGuestPhone()).append("\n\n");
        sb.append("──────────────────────────────────\n");
        sb.append("  STAY DETAILS\n");
        sb.append("──────────────────────────────────\n");
        sb.append("  Room   : ").append(inv.getRoomNumber())
          .append(" (").append(inv.getRoomType()).append(")\n");
        sb.append("  Check In : ").append(inv.getCheckInDate()).append("\n");
        sb.append("  Check Out: ").append(inv.getCheckOutDate()).append("\n");
        sb.append("  Nights : ").append(inv.getNights()).append("\n");
        sb.append("  Rate   : Rs.").append(inv.getPricePerNight()).append("/night\n\n");

        if (orders != null && !orders.isEmpty()) {
            sb.append("──────────────────────────────────\n");
            sb.append("  ROOM SERVICE CHARGES\n");
            sb.append("──────────────────────────────────\n");
            for (ServiceOrder o : orders) {
                sb.append("  ").append(o.getItemName())
                  .append(" x").append(o.getQuantity())
                  .append("  =  Rs.").append(String.format("%.2f", o.getTotalPrice()))
                  .append("\n");
            }
            sb.append("\n");
        }

        sb.append("──────────────────────────────────\n");
        sb.append("  BILLING SUMMARY\n");
        sb.append("──────────────────────────────────\n");
        sb.append("  Room Charges  : Rs.").append(String.format("%.2f", inv.getRoomCharges())).append("\n");
        sb.append("  Service Charges: Rs.").append(String.format("%.2f", inv.getServiceCharges())).append("\n");
        sb.append("  GST (18%)     : Rs.").append(String.format("%.2f", inv.getTaxAmount())).append("\n");
        sb.append("  Discount      : Rs.").append(String.format("%.2f", inv.getDiscountAmount())).append("\n");
        sb.append("──────────────────────────────────\n");
        sb.append("  TOTAL         : Rs.").append(String.format("%.2f", inv.getFinalAmount())).append("\n");
        sb.append("──────────────────────────────────\n\n");
        sb.append("  Payment Mode  : ").append(inv.getPaymentMode()).append("\n");
        sb.append("  Payment Status: ").append(inv.getPaymentStatus()).append("\n\n");
        sb.append("  Thank you for staying at LuxeStay!\n");
        sb.append("  We hope to see you again.\n");

        invoicePreview.setText(sb.toString());

        // Week 6: Serialize invoice
        SerializationUtil.serializeInvoice(inv);
    }

    private void downloadPDF(Invoice inv, Label msgLabel) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Invoice PDF");
        fileChooser.setInitialFileName("Invoice_" + inv.getInvoiceId() + ".pdf");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        File file = fileChooser.showSaveDialog(new Stage());
        if (file == null) return;

        try {
            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(file));
            doc.open();

            // Title
            com.itextpdf.text.Font titleFont =
                new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 20,
                    com.itextpdf.text.Font.BOLD,
                    new BaseColor(201, 168, 76));
            Paragraph titleP = new Paragraph("✦ LUXESTAY HOTEL", titleFont);
            titleP.setAlignment(Element.ALIGN_CENTER);
            doc.add(titleP);

            com.itextpdf.text.Font subFont =
                new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 12,
                    com.itextpdf.text.Font.NORMAL, BaseColor.GRAY);
            Paragraph invP = new Paragraph("INVOICE: " + inv.getInvoiceId() +
                "   |   Date: " + inv.getInvoiceDate(), subFont);
            invP.setAlignment(Element.ALIGN_CENTER);
            doc.add(invP);
            doc.add(new Paragraph(" "));

            // Guest info
            com.itextpdf.text.Font sectionFont =
                new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 13,
                    com.itextpdf.text.Font.BOLD);
            doc.add(new Paragraph("Guest Details", sectionFont));

            PdfPTable guestTable = new PdfPTable(2);
            guestTable.setWidthPercentage(100);
            addPdfRow(guestTable, "Name",   inv.getGuestName());
            addPdfRow(guestTable, "Email",  inv.getGuestEmail());
            addPdfRow(guestTable, "Phone",  inv.getGuestPhone());
            doc.add(guestTable);
            doc.add(new Paragraph(" "));

            // Stay details
            doc.add(new Paragraph("Stay Details", sectionFont));
            PdfPTable stayTable = new PdfPTable(2);
            stayTable.setWidthPercentage(100);
            addPdfRow(stayTable, "Room",      inv.getRoomNumber() + " (" + inv.getRoomType() + ")");
            addPdfRow(stayTable, "Check In",  inv.getCheckInDate().toString());
            addPdfRow(stayTable, "Check Out", inv.getCheckOutDate().toString());
            addPdfRow(stayTable, "Nights",    String.valueOf(inv.getNights()));
            addPdfRow(stayTable, "Rate",      "Rs. " + inv.getPricePerNight() + "/night");
            doc.add(stayTable);
            doc.add(new Paragraph(" "));

            // Service orders
            List<ServiceOrder> orders = inv.getServiceOrders();
            if (orders != null && !orders.isEmpty()) {
                doc.add(new Paragraph("Room Service", sectionFont));
                PdfPTable svcTable = new PdfPTable(4);
                svcTable.setWidthPercentage(100);
                svcTable.addCell("Item");
                svcTable.addCell("Category");
                svcTable.addCell("Qty");
                svcTable.addCell("Amount");
                for (ServiceOrder o : orders) {
                    svcTable.addCell(o.getItemName());
                    svcTable.addCell(o.getCategory());
                    svcTable.addCell(String.valueOf(o.getQuantity()));
                    svcTable.addCell("Rs. " + String.format("%.2f", o.getTotalPrice()));
                }
                doc.add(svcTable);
                doc.add(new Paragraph(" "));
            }

            // Billing summary
            doc.add(new Paragraph("Billing Summary", sectionFont));
            PdfPTable billTable = new PdfPTable(2);
            billTable.setWidthPercentage(100);
            addPdfRow(billTable, "Room Charges",    "Rs. " + String.format("%.2f", inv.getRoomCharges()));
            addPdfRow(billTable, "Service Charges", "Rs. " + String.format("%.2f", inv.getServiceCharges()));
            addPdfRow(billTable, "GST (18%)",       "Rs. " + String.format("%.2f", inv.getTaxAmount()));
            addPdfRow(billTable, "Discount",        "Rs. " + String.format("%.2f", inv.getDiscountAmount()));
            addPdfRow(billTable, "TOTAL",           "Rs. " + String.format("%.2f", inv.getFinalAmount()));
            addPdfRow(billTable, "Payment Mode",    inv.getPaymentMode());
            doc.add(billTable);

            doc.add(new Paragraph(" "));
            Paragraph thanks = new Paragraph(
                "Thank you for staying at LuxeStay! We hope to see you again.",
                subFont);
            thanks.setAlignment(Element.ALIGN_CENTER);
            doc.add(thanks);

            doc.close();
            showMsg(msgLabel, "✅ PDF saved: " + file.getName(), "#4caf50");

        } catch (Exception e) {
            showMsg(msgLabel, "❌ PDF error: " + e.getMessage(), "#f44336");
        }
    }

    private void addPdfRow(PdfPTable table, String key, String value) {
        table.addCell(key);
        table.addCell(value != null ? value : "");
    }

    private void printInvoice(Label msgLabel) {
        try {
            PrinterJob job = PrinterJob.createPrinterJob();
            if (job != null && job.showPrintDialog(null)) {
                boolean printed = job.printPage(invoicePreview);
                if (printed) {
                    job.endJob();
                    showMsg(msgLabel, "✅ Sent to printer!", "#4caf50");
                } else {
                    showMsg(msgLabel, "❌ Print failed.", "#f44336");
                }
            }
        } catch (Exception e) {
            showMsg(msgLabel, "❌ Print error: " + e.getMessage(), "#f44336");
        }
    }

    private void sendEmail(Invoice inv, Label msgLabel) {
        if (inv.getGuestEmail() == null || inv.getGuestEmail().isEmpty()) {
            showMsg(msgLabel, "❌ No email on file for this guest!", "#f44336");
            return;
        }

        showMsg(msgLabel, "📧 Sending email...", "#64b5f6");

        // Week 3: Multithreading - email on background thread
        EmailService emailService = new EmailService(
            inv.getGuestEmail(),
            inv.getGuestName(),
            inv,
            () -> showMsg(msgLabel, "✅ Email sent to " + inv.getGuestEmail(), "#4caf50"),
            () -> showMsg(msgLabel, "❌ Email failed. Check credentials.", "#f44336")
        );
        emailService.sendAsync();
    }

    private void refreshTable() {
        table.getItems().clear();
        table.getItems().addAll(hotelService.getAllInvoices());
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
            "-fx-padding: 8 14;"
        );
        return btn;
    }

    private void showMsg(Label lbl, String msg, String color) {
        lbl.setText(msg);
        lbl.setTextFill(Color.web(color));
    }
}