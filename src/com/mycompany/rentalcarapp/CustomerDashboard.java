package com.mycompany.rentalcarapp;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CustomerDashboard extends JFrame {

    private final String customerEmail;

    public CustomerDashboard(String customerEmail) {
        this.customerEmail = customerEmail;

        setTitle("Car Rental - " + customerEmail);
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel welcomeLabel = new JLabel("Welcome to the Car Rental Showroom", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(welcomeLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton browseButton = new JButton("Browse Cars");
        browseButton.addActionListener(e -> showCarShowroom());
        JButton reservationsButton = new JButton("My Reservations");
        reservationsButton.addActionListener(e -> showMyReservations());
        buttonPanel.add(browseButton);
        buttonPanel.add(reservationsButton);
        add(buttonPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    private void showCarShowroom() {
        JFrame showroomFrame = new JFrame("Car Rental Showroom");
        showroomFrame.setSize(500, 300);
        showroomFrame.setLocationRelativeTo(this);
        showroomFrame.setLayout(new BorderLayout());

        String[] columnNames = {"ID", "Car Name", "Price", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        loadCars(tableModel);

        JTable carTable = new JTable(tableModel);
        showroomFrame.add(new JScrollPane(carTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> showroomFrame.dispose());
        JButton chooseButton = new JButton("Choose");
        chooseButton.addActionListener(e -> {
            int selectedRow = carTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(showroomFrame, "Please select a car first!", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Vehicle vehicle = DataStore.findVehicle((String) tableModel.getValueAt(selectedRow, 0));
            if (vehicle == null || !vehicle.isAvailable()) {
                JOptionPane.showMessageDialog(showroomFrame, "Sorry, this car is already reserved.", "Not Available", JOptionPane.WARNING_MESSAGE);
                return;
            }
            confirmReservation(vehicle, showroomFrame);
            loadCars(tableModel);
        });

        buttonPanel.add(backButton);
        buttonPanel.add(chooseButton);
        showroomFrame.add(buttonPanel, BorderLayout.SOUTH);

        showroomFrame.setVisible(true);
    }

    private void loadCars(DefaultTableModel tableModel) {
        tableModel.setRowCount(0);
        for (Vehicle v : DataStore.getVehicles()) {
            tableModel.addRow(new Object[]{v.getId(), v.getName(), v.getPriceText(), v.getStatusText()});
        }
    }

    private void confirmReservation(Vehicle vehicle, JFrame parentFrame) {
        int response = JOptionPane.showConfirmDialog(parentFrame,
                "Are you sure you want to rent:\n" + vehicle.getName() + " for " + vehicle.getPriceText() + "?",
                "Confirm Reservation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (response == JOptionPane.YES_OPTION) {
            DataStore.rentVehicle(customerEmail, vehicle);
            JOptionPane.showMessageDialog(parentFrame, "Reservation confirmed!");
        }
    }

    private void showMyReservations() {
        String[] columnNames = {"Rental ID", "Car Name", "Date", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        for (Rental r : DataStore.getRentals()) {
            if (r.getCustomer().equals(customerEmail)) {
                tableModel.addRow(new Object[]{r.getRentalId(), r.getVehicle(), r.getDate(), r.getStatus()});
            }
        }

        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "You have no reservations yet!", "Empty List", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFrame reservationsFrame = new JFrame("My Reservations");
        reservationsFrame.setSize(500, 300);
        reservationsFrame.setLocationRelativeTo(this);
        reservationsFrame.setLayout(new BorderLayout());

        JTable reservationTable = new JTable(tableModel);
        reservationTable.setEnabled(false);
        reservationsFrame.add(new JScrollPane(reservationTable), BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> reservationsFrame.dispose());
        reservationsFrame.add(closeButton, BorderLayout.SOUTH);

        reservationsFrame.setVisible(true);
    }
}
