package com.mycompany.rentalcarapp;

public class Vehicle {
    private String id, make, model, year;
    private int pricePerDay;
    private boolean available;

    public Vehicle(String id, String make, String model, String year, int pricePerDay) {
        this.id = id;
        this.make = make;
        this.model = model;
        this.year = year;
        this.pricePerDay = pricePerDay;
        this.available = true;
    }

    public String getId() { return id; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public String getYear() { return year; }
    public int getPricePerDay() { return pricePerDay; }
    public boolean isAvailable() { return available; }

    public String getName() { return make + " " + model + " " + year; }
    public String getPriceText() { return "$" + pricePerDay + "/day"; }
    public String getStatusText() { return available ? "Available" : "Reserved"; }

    public void setMake(String make) { this.make = make; }
    public void setModel(String model) { this.model = model; }
    public void setYear(String year) { this.year = year; }
    public void setPricePerDay(int pricePerDay) { this.pricePerDay = pricePerDay; }
    public void setAvailable(boolean available) { this.available = available; }
}
