package org.example;

public class Client {
    private Long id;
    private String fullName;
    private int passportNumber;
    private String phoneNumber;

    public Client() {}
    public Client(Long id, String fullName, int passportNumber, String phoneNumber) {
        this.id = id;
        this.fullName = fullName;
        this.passportNumber = passportNumber;
        this.phoneNumber = phoneNumber;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public int getPassportNumber() {
        return passportNumber;
    }
    public void setPassportNumber(int passportNumber) {
        this.passportNumber = passportNumber;
    }
    public String getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
