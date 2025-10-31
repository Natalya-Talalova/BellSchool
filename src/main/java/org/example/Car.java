package org.example;

import java.math.BigDecimal;

public class Car {
    private String VIN;
    private String brand;
    private String model;
    private int year;
    private BigDecimal price;
    private boolean status; //доступен / в лизинге

    public Car(String VIN, String brand, String model, int year, BigDecimal price, boolean status) {
        this.VIN = VIN;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.price = price;
        this.status = status;
    }

    public String getVIN() {
        return VIN;
    }
    public void setVIN(String VIN) {
        this.VIN = VIN;
    }
    public String getBrand() {
        return brand;
    }
    public void setBrand(String brand) {
        this.brand = brand;
    }
    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }
    public int getYear() {
        return year;
    }
    public void setYear(int year) {
        this.year = year;
    }
    public BigDecimal getPrice() {
        return price;
    }
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    public boolean getStatus() {
        return status;
    }
    public void setStatus(boolean status) {
        this.status = status;

    }

    @Override
    public String toString() {
        return brand + " " + model + " " + year + " (" + price + " ₽)";
    }
}
