package com.mycompany.rentalcarapp;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminDashboard {
    private JFrame adminFrame;
    private DefaultTableModel inventoryModel;
    private DefaultTableModel historyModel;

    public AdminDashboard() {
        setupAdminDashboard();
    }

    private void setupAdminDashboard() {
        adminFrame = new JFrame("Admin Dashboard");
        adminFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        adminFrame.setSize(800, 600);
        adminFrame.setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Vehicle Inventory Tab
        tabbedPane.add("Vehicle Inventory", createInventoryPanel());

        // Rental History Tab
        tabbedPane.add("Rental History", createHistoryPanel());

        // Refresh the tables every time a tab is opened
        tabbedPane.addChangeListener(e -> {
            loadInventory();
            loadHistory();
        });

        adminFrame.add(tabbedPane);
        adminFrame.setVisible(true);
    }

    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Table for displaying inventory
        String[] columnNames = {"Vehicle ID", "Make", "Model", "Year", "Price/Day ($)", "Availability"};
        inventoryModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(inventoryModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        loadInventory();

        // Buttons for inventory management
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Add Vehicle");
        JButton editButton = new JButton("Edit Vehicle");
        JButton deleteButton = new JButton("Delete Vehicle");
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> {
            String id = askText("Enter Vehicle ID:", "");
            if (id == null) return;
            if (DataStore.findVehicle(id) != null) {
                showError("A vehicle with ID " + id + " already exists.");
                return;
            }
            Vehicle vehicle = askVehicleDetails(id, null);
            if (vehicle != null) {
                DataStore.getVehicles().add(vehicle);
                loadInventory();
            }
        });

        editButton.addActionListener(e -> {
            Vehicle selected = getSelectedVehicle(table);
            if (selected == null) return;
            Vehicle updated = askVehicleDetails(selected.getId(), selected);
            if (updated != null) {
                selected.setMake(updated.getMake());
                selected.setModel(updated.getModel());
                selected.setYear(updated.getYear());
                selected.setPricePerDay(updated.getPricePerDay());
                loadInventory();
            }
        });

        deleteButton.addActionListener(e -> {
            Vehicle selected = getSelectedVehicle(table);
            if (selected == null) return;
            if (!selected.isAvailable()) {
                showError("This vehicle is reserved and cannot be deleted.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(adminFrame,
                    "Delete " + selected.getName() + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                DataStore.getVehicles().remove(selected);
                loadInventory();
            }
        });

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Table for displaying rental history
        String[] columnNames = {"Rental ID", "Customer", "Vehicle", "Date", "Status"};
        historyModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(historyModel);
        table.setEnabled(false);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        loadHistory();

        return panel;
    }

    private void loadInventory() {
        inventoryModel.setRowCount(0);
        for (Vehicle v : DataStore.getVehicles()) {
            inventoryModel.addRow(new Object[]{v.getId(), v.getMake(), v.getModel(), v.getYear(),
                    v.getPricePerDay(), v.getStatusText()});
        }
    }

    private void loadHistory() {
        historyModel.setRowCount(0);
        for (Rental r : DataStore.getRentals()) {
            historyModel.addRow(new Object[]{r.getRentalId(), r.getCustomer(), r.getVehicle(), r.getDate(), r.getStatus()});
        }
    }

    private Vehicle getSelectedVehicle(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(adminFrame, "Please select a vehicle first!");
            return null;
        }
        return DataStore.findVehicle((String) inventoryModel.getValueAt(row, 0));
    }

    /** Asks for make, model, year and price. Returns null if the admin cancels. */
    private Vehicle askVehicleDetails(String id, Vehicle current) {
        String make = askText("Enter Make:", current == null ? "" : current.getMake());
        if (make == null) return null;
        String model = askText("Enter Model:", current == null ? "" : current.getModel());
        if (model == null) return null;
        String year = askText("Enter Year:", current == null ? "" : current.getYear());
        if (year == null) return null;
        if (!year.matches("\\d{4}")) {
            showError("Year must be 4 digits, for example 2025.");
            return null;
        }
        String price = askText("Enter Price per Day ($):", current == null ? "" : String.valueOf(current.getPricePerDay()));
        if (price == null) return null;
        if (!price.matches("\\d+") || Integer.parseInt(price) <= 0) {
            showError("Price must be a whole number greater than 0.");
            return null;
        }
        return new Vehicle(id, make, model, year, Integer.parseInt(price));
    }

    /** Shows an input dialog. Returns null if the admin cancels or leaves it empty. */
    private String askText(String message, String initialValue) {
        String value = (String) JOptionPane.showInputDialog(adminFrame, message, "Vehicle",
                JOptionPane.QUESTION_MESSAGE, null, null, initialValue);
        if (value == null) return null;
        value = value.trim();
        if (value.isEmpty()) {
            showError("This field cannot be empty.");
            return null;
        }
        return value;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(adminFrame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
