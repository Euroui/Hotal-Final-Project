package models;

import java.time.LocalDateTime;

public class Payment {
    private String paymentId;
    private double amount;
    private LocalDateTime paymentDate;

    public Payment(String paymentId, double amount) {
        if (paymentId == null || paymentId.isBlank()) throw new IllegalArgumentException("Payment ID is required.");
        if (!Double.isFinite(amount) || amount <= 0) throw new IllegalArgumentException("Payment must be greater than zero.");
        this.paymentId = paymentId;
        this.amount = amount;
        this.paymentDate = LocalDateTime.now();
    }

    public String getPaymentId() { 
        return paymentId; 
    }

    public double getAmount() { 
        return amount; 
    }

    public LocalDateTime getPaymentDate() { 
        return paymentDate; 
    }

    public String getPaymentStatus() { 
        return "Recorded"; 
    }
}
