package com.hotel.util;

import com.hotel.model.Invoice;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// Week 6: Serialization and Deserialization
public class SerializationUtil {

    private static final String INVOICE_DAT =
        System.getProperty("user.home") + File.separator +
        "LuxeStayData" + File.separator + "invoices.dat";

    // Week 6: Serialize invoice to .dat file
    public static void serializeInvoice(Invoice invoice) {
        List<Invoice> invoices = deserializeAllInvoices();
        invoices.add(invoice);

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(INVOICE_DAT))) {
            oos.writeObject(invoices);
            System.out.println("Invoice serialized: " + invoice.getInvoiceId());
        } catch (IOException e) {
            System.err.println("Serialization error: " + e.getMessage());
        }
    }

    // Week 6: Deserialize invoices from .dat file
    @SuppressWarnings("unchecked")
    public static List<Invoice> deserializeAllInvoices() {
        File file = new File(INVOICE_DAT);
        if (!file.exists()) return new ArrayList<>();

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(INVOICE_DAT))) {
            return (List<Invoice>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Deserialization error: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}