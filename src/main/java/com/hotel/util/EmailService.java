package com.hotel.util;

import com.hotel.model.Invoice;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

// Week 3: Multithreading - email runs on background thread
// Week 3: Runnable interface implementation
public class EmailService implements Runnable {

    private final String recipientEmail;
    private final String recipientName;
    private final Invoice invoice;
    private final Runnable onSuccess;
    private final Runnable onFailure;

    private static final String SENDER_EMAIL = "suhanitrigunait25@gmail.com";
    private static final String SENDER_PASSWORD = "czhnngmcubsxvinc";

    public EmailService(String recipientEmail, String recipientName,
                        Invoice invoice, Runnable onSuccess, Runnable onFailure) {
        this.recipientEmail = recipientEmail;
        this.recipientName  = recipientName;
        this.invoice        = invoice;
        this.onSuccess      = onSuccess;
        this.onFailure      = onFailure;
    }

    // Week 3: run() method - executes in background thread
    @Override
    public void run() {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");

            Session session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL, "LuxeStay Hotel"));
            message.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse(recipientEmail));
            message.setSubject("Invoice " + invoice.getInvoiceId() + " - LuxeStay Hotel");
            message.setContent(buildEmailBody(), "text/html; charset=utf-8");

            Transport.send(message);

            if (onSuccess != null) {
                javafx.application.Platform.runLater(onSuccess);
            }

        } catch (Exception e) {
            System.err.println("Email error: " + e.getMessage());
            if (onFailure != null) {
                javafx.application.Platform.runLater(onFailure);
            }
        }
    }

    // Week 3: Send on new background thread
    public void sendAsync() {
        Thread emailThread = new Thread(this);
        emailThread.setDaemon(true);
        emailThread.start();
    }

    private String buildEmailBody() {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family: Arial; color: #333;'>");
        sb.append("<div style='max-width:600px; margin:auto; border:1px solid #ddd; padding:30px;'>");
        sb.append("<h1 style='color:#c9a84c;'>&#10022; LuxeStay Hotel</h1>");
        sb.append("<h2>Invoice ").append(invoice.getInvoiceId()).append("</h2>");
        sb.append("<p>Dear ").append(recipientName).append(",</p>");
        sb.append("<p>Thank you for staying with us. Please find your invoice below.</p>");
        sb.append("<table width='100%' style='border-collapse:collapse;'>");

        sb.append("<tr style='background:#f5f5f5;'>");
        sb.append("<td style='padding:8px;'><b>Room</b></td>");
        sb.append("<td>").append(invoice.getRoomNumber())
          .append(" (").append(invoice.getRoomType()).append(")</td></tr>");

        sb.append("<tr><td style='padding:8px;'><b>Check In</b></td>");
        sb.append("<td>").append(invoice.getCheckInDate()).append("</td></tr>");

        sb.append("<tr style='background:#f5f5f5;'>");
        sb.append("<td style='padding:8px;'><b>Check Out</b></td>");
        sb.append("<td>").append(invoice.getCheckOutDate()).append("</td></tr>");

        sb.append("<tr><td style='padding:8px;'><b>Nights</b></td>");
        sb.append("<td>").append(invoice.getNights()).append("</td></tr>");

        sb.append("<tr style='background:#f5f5f5;'>");
        sb.append("<td style='padding:8px;'><b>Room Charges</b></td>");
        sb.append("<td>Rs. ").append(String.format("%.2f", invoice.getRoomCharges()))
          .append("</td></tr>");

        sb.append("<tr><td style='padding:8px;'><b>Service Charges</b></td>");
        sb.append("<td>Rs. ").append(String.format("%.2f", invoice.getServiceCharges()))
          .append("</td></tr>");

        sb.append("<tr style='background:#f5f5f5;'>");
        sb.append("<td style='padding:8px;'><b>GST (18%)</b></td>");
        sb.append("<td>Rs. ").append(String.format("%.2f", invoice.getTaxAmount()))
          .append("</td></tr>");

        sb.append("<tr><td style='padding:8px;'><b>Discount</b></td>");
        sb.append("<td>Rs. ").append(String.format("%.2f", invoice.getDiscountAmount()))
          .append("</td></tr>");

        sb.append("<tr style='background:#c9a84c; color:white;'>");
        sb.append("<td style='padding:8px;'><b>TOTAL</b></td>");
        sb.append("<td><b>Rs. ").append(String.format("%.2f", invoice.getFinalAmount()))
          .append("</b></td></tr>");

        sb.append("</table>");
        sb.append("<p style='margin-top:20px; color:#888;'>Payment Mode: ")
          .append(invoice.getPaymentMode()).append("</p>");
        sb.append("<p style='color:#c9a84c;'>We hope to see you again at LuxeStay!</p>");
        sb.append("</div></body></html>");

        return sb.toString();
    }
}