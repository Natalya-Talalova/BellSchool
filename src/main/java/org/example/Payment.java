package org.example;

import java.math.BigDecimal;

public class Payment {
    private int paymentsNumber;
    private BigDecimal amount;
    private boolean status;

    public Payment(int paymentsNumber, BigDecimal amount, boolean status) {
        this.paymentsNumber = paymentsNumber;
        this.amount = amount;
        this.status = status;
    }

    public int getPaymentsNumber() {
        return paymentsNumber;
    }

    public void setPaymentsNumber(int paymentsNumber) {
        this.paymentsNumber = paymentsNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Платеж " + paymentsNumber + ": " + amount + " (" + (status ? "оплачен" : "не оплачен") + ")";
    }
}