package com.example.InvoiceVerify.model;

import java.util.ArrayList;
import java.util.List;

public class ValidationResult {
    private String status = "SAFE";
    private List<String> messages = new ArrayList<>();

    public void addReview(String message) {
        messages.add(message);
        if (!status.equals("DO_NOT_PAY")) {
            status = "REVIEW";
        }
    }

    public void addBlock(String message) {
        messages.add(message);
        status = "DO_NOT_PAY";
    }

    public String getStatus() {
        return status;
    }

    public List<String> getMessages() {
        return messages;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setMessages(List<String> messages) {
        this.messages = messages;
    }
}
