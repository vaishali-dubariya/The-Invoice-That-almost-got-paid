package com.example.InvoiceVerify.service;

import com.example.InvoiceVerify.model.Invoice;
import com.example.InvoiceVerify.model.LineItem;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceValidator {

    public List<String> validate(Invoice invoice) {
        List<String> problems = new ArrayList<>();


        if (!invoice.isReadable()) {
            problems.add("The AI could not read this invoice clearly");
        }
        if (invoice.getVendorName() == null) {
            problems.add("Vendor name is missing");
        }
        if (invoice.getInvoiceNumber() == null) {
            problems.add("Invoice number is missing");
        }
        if (invoice.getTotal() == null) {
            problems.add("Total is missing");
        }
        if (invoice.getCurrency() == null || !invoice.getCurrency().equals("INR")) {
            problems.add("Currency is missing or not INR");
        }
        if (invoice.getInvoiceDate() == null || invoice.getDueDate() == null) {
            problems.add("A date is missing");
        } else if (invoice.getDueDate().compareTo(invoice.getInvoiceDate()) < 0) {
            problems.add("Due date is before invoice date");
        }

        if (invoice.getLineItems() != null && invoice.getSubtotal() != null) {
            double sum = 0;
            for (LineItem item : invoice.getLineItems()) {
                sum = sum + item.getAmount();
            }
            if (Math.abs(sum - invoice.getSubtotal()) > 0.01) {
                problems.add("Line items add up to " + sum
                        + " but subtotal is " + invoice.getSubtotal());
            }
        }

        if (invoice.getSubtotal() != null && invoice.getTotal() != null) {
            double tax = 0;
            if (invoice.getTax() != null) {
                tax = invoice.getTax();
            }
            double expected = invoice.getSubtotal() + tax;
            if (Math.abs(expected - invoice.getTotal()) > 0.01) {
                problems.add("Subtotal + tax is " + expected
                        + " but total is " + invoice.getTotal());
            }
        }
        return problems;
    }
}
