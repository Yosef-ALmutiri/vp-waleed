package com.mycompany.rentalcarapp;

public class Rental {
    private String rentalId, customer, vehicle, date, status;

    public Rental(String rentalId, String customer, String vehicle, String date, String status) {
        this.rentalId = rentalId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.date = date;
        this.status = status;
    }

    public String getRentalId() { return rentalId; }
    public String getCustomer() { return customer; }
    public String getVehicle() { return vehicle; }
    public String getDate() { return date; }
    public String getStatus() { return status; }
}
