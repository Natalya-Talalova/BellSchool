package org.example;

import java.math.BigDecimal;
import java.util.List;

public class LeasingContract {
    private int contractNumber;
    private Car car;
    private Client client;
    private int month;
    private BigDecimal firstPayment;
    private int percent;
    private boolean status;
    private List<Payment> payments;

    public LeasingContract(int contractNumber, Car car, Client client, int month, BigDecimal firstPayment, int percent, boolean status) {
        this.contractNumber = contractNumber;
        this.car = car;
        this.client = client;
        this.month = month;
        this.firstPayment = firstPayment;
        this.percent = percent;
        this.status = status;
    }

    public int getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(int contractNumber) {
        this.contractNumber = contractNumber;
    }

    public Car getCar() {
        return car;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public BigDecimal getFirstPayment() {
        return firstPayment;
    }

    public void setFirstPayment(BigDecimal firstPayment) {
        this.firstPayment = firstPayment;
    }

    public int getPercent() {
        return percent;
    }

    public void setPercent(int percent) {
        this.percent = percent;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public void setPayments(List<Payment> payments) {
        this.payments = payments;
    }

    @Override
    public String toString() {
        return "[Номер: " + contractNumber + "] Автомобиль: " + car.getVIN() + " Клиент: " + client.getId() + " Срок: " + month + " Взнос: " + firstPayment + " Ставка: " + percent + " Статус: " + (status ? "активен" : "закрыт");
    }
}