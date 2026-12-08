package com.mycompany.rentalcarapp;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Shared in-memory data for the whole app: accounts, cars and reservations.
 * The customer screens and the admin dashboard read and change the same lists,
 * so a car added by the admin can be rented, and a rental appears in the history.
 * Data is kept only while the app is running.
 */
public class DataStore {

    // email -> password
    private static final HashMap<String, String> accounts = new HashMap<>();
    private static final ArrayList<Vehicle> vehicles = new ArrayList<>();
    private static final ArrayList<Rental> rentals = new ArrayList<>();
    private static int nextRentalId = 1;

    static {
        vehicles.add(new Vehicle("V1", "Toyota", "Camry", "2025", 100));
        vehicles.add(new Vehicle("V2", "Honda", "Accord", "2024", 150));
        vehicles.add(new Vehicle("V3", "Ford", "Taurus", "2025", 200));
    }

    private DataStore() {
    }

    // ---------- Accounts ----------

    public static boolean accountExists(String email) {
        return accounts.containsKey(email.toLowerCase());
    }

    public static void addAccount(String email, String password) {
        accounts.put(email.toLowerCase(), password);
    }

    public static boolean checkLogin(String email, String password) {
        return password.equals(accounts.get(email.toLowerCase()));
    }

    // ---------- Vehicles ----------

    public static ArrayList<Vehicle> getVehicles() {
        return vehicles;
    }

    public static Vehicle findVehicle(String id) {
        for (Vehicle v : vehicles) {
            if (v.getId().equalsIgnoreCase(id)) {
                return v;
            }
        }
        return null;
    }

    // ---------- Rentals ----------

    public static ArrayList<Rental> getRentals() {
        return rentals;
    }

    public static Rental rentVehicle(String customer, Vehicle vehicle) {
        vehicle.setAvailable(false);
        Rental rental = new Rental("R" + nextRentalId++, customer, vehicle.getName(),
                LocalDate.now().toString(), "Reserved");
        rentals.add(rental);
        return rental;
    }
}
