package org.example;

import org.example.model.Medicine;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

// My medicine tracking app - helps me remember to take medicine
public class Main {
    private List<Medicine> medicines;
    private DefaultTableModel tableModel;
    private JFrame frame;
    private static Main instance; // Store reference to main instance

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            instance = new Main();
            instance.start();
        });
    }

    public void start() {
        medicines = new ArrayList<>();
        loadData();
        setupGUI();
        checkStockDaily();
    }

    private void setupGUI() {
        frame = new JFrame("Medicine Tracker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 500);

        // Create table
        String[] columns = {"Medicine Name", "Stock", "Daily Dose", "Times Per Day", "Last Update"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);

        updateTable();

        JScrollPane scrollPane = new JScrollPane(table);

        // Create buttons
        JPanel buttonPanel = new JPanel();
        JButton addBtn = new JButton("Add Medicine");
        JButton editBtn = new JButton("Edit Medicine");
        JButton deleteBtn = new JButton("Delete Medicine");
        JButton reminderBtn = new JButton("Set Reminder");

        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(reminderBtn);

        // Button actions
        addBtn.addActionListener(e -> addMedicine());
        editBtn.addActionListener(e -> editMedicine(table.getSelectedRow()));
        deleteBtn.addActionListener(e -> deleteMedicine(table.getSelectedRow()));
        reminderBtn.addActionListener(e -> setReminder(table.getSelectedRow()));

        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // Start reminder checker with shorter interval for testing
        Timer reminderTimer = new Timer(30000, e -> checkReminders()); // Check every 30 seconds
        reminderTimer.start();

        System.out.println("App started. Reminder timer running every 30 seconds.");
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        for (Medicine med : medicines) {
            Object[] row = {
                med.getName(),
                med.getTotalStock(),
                med.getDosePerDay(),
                med.getTimesPerDay(),
                med.getLastUpdatedDate()
            };
            tableModel.addRow(row);
        }
    }

    private void addMedicine() {
        JTextField nameField = new JTextField();
        JTextField stockField = new JTextField();
        JTextField doseField = new JTextField();
        JTextField timesField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(4, 2));
        panel.add(new JLabel("Medicine Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Total Stock:"));
        panel.add(stockField);
        panel.add(new JLabel("Dose per Day:"));
        panel.add(doseField);
        panel.add(new JLabel("Times per Day:"));
        panel.add(timesField);

        int result = JOptionPane.showConfirmDialog(frame, panel, "Add New Medicine", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText();
                int stock = Integer.parseInt(stockField.getText());
                int dose = Integer.parseInt(doseField.getText());
                int times = Integer.parseInt(timesField.getText());

                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please enter medicine name!");
                    return;
                }

                Medicine newMedicine = new Medicine(name, stock, dose, times);
                medicines.add(newMedicine);
                updateTable();
                saveData();

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Please enter valid numbers!");
            }
        }
    }

    private void editMedicine(int row) {
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Please select a medicine to edit!");
            return;
        }

        Medicine med = medicines.get(row);

        // Store original last updated date to preserve stock tracking
        LocalDate originalLastUpdate = med.getLastUpdatedDate();

        JTextField nameField = new JTextField(med.getName());
        JTextField stockField = new JTextField(String.valueOf(med.getTotalStock()));
        JTextField doseField = new JTextField(String.valueOf(med.getDosePerDay()));
        JTextField timesField = new JTextField(String.valueOf(med.getTimesPerDay()));

        JPanel panel = new JPanel(new GridLayout(4, 2));
        panel.add(new JLabel("Medicine Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Total Stock:"));
        panel.add(stockField);
        panel.add(new JLabel("Dose per Day:"));
        panel.add(doseField);
        panel.add(new JLabel("Times per Day:"));
        panel.add(timesField);

        int result = JOptionPane.showConfirmDialog(frame, panel, "Edit Medicine", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String newName = nameField.getText();
                int newStock = Integer.parseInt(stockField.getText());
                int newDose = Integer.parseInt(doseField.getText());
                int newTimes = Integer.parseInt(timesField.getText());

                if (newName.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Medicine name cannot be empty!");
                    return;
                }

                if (newStock < 0 || newDose < 0 || newTimes < 0) {
                    JOptionPane.showMessageDialog(frame, "Values cannot be negative!");
                    return;
                }

                med.setName(newName);
                med.setTotalStock(newStock);
                med.setDosePerDay(newDose);
                med.setTimesPerDay(newTimes);

                // Preserve the original last updated date so stock tracking isn't affected
                med.setLastUpdatedDate(originalLastUpdate);

                updateTable();
                saveData();

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Please enter valid numbers!");
            }
        }
    }

    private void deleteMedicine(int row) {
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Please select a medicine to delete!");
            return;
        }

        Medicine med = medicines.get(row);
        int confirm = JOptionPane.showConfirmDialog(frame,
            "Are you sure you want to delete " + med.getName() + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            medicines.remove(row);
            updateTable();
            saveData();
        }
    }

    private void setReminder(int row) {
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Please select a medicine!");
            return;
        }

        Medicine med = medicines.get(row);
        String timeStr = JOptionPane.showInputDialog(frame, "Enter reminder time (HH:MM):");

        if (timeStr != null && !timeStr.isEmpty()) {
            try {
                LocalTime time = LocalTime.parse(timeStr);
                med.setReminderTime(time);
                saveData();
                JOptionPane.showMessageDialog(frame, "Reminder set for " + timeStr);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, "Invalid time format! Use HH:MM");
            }
        }
    }

    // Check for low stock every day
    private void checkStockDaily() {
        LocalDate today = LocalDate.now();
        System.out.println("=== Stock Check on " + today + " ===");

        for (Medicine med : medicines) {
            long daysPassed = ChronoUnit.DAYS.between(med.getLastUpdatedDate(), today);

            if (daysPassed > 0) {
                System.out.println("Updating stock for: " + med.getName());
                System.out.println("  Days passed: " + daysPassed);
                System.out.println("  Previous stock: " + med.getTotalStock());

                int stockUsed = (int) daysPassed * med.getDosePerDay();
                int newStock = med.getTotalStock() - stockUsed;

                if (newStock < 0) {
                    newStock = 0;
                }

                System.out.println("  Stock used: " + stockUsed);
                System.out.println("  New stock: " + newStock);

                med.setTotalStock(newStock);
                med.setLastUpdatedDate(today);
            }
        }

        // Check for low stock and warn user - changed threshold to 10 days
        System.out.println("\n--- Checking Low Stock Warnings ---");
        for (Medicine med : medicines) {
            System.out.println("Medicine: " + med.getName());
            System.out.println("  Current stock: " + med.getTotalStock());
            System.out.println("  Daily dose: " + med.getDosePerDay());

            if (med.getTotalStock() > 0 && med.getDosePerDay() > 0) {
                int daysLeft = med.getTotalStock() / med.getDosePerDay();
                System.out.println("  Days left: " + daysLeft);

                // Changed from 3 days to 10 days warning threshold
                if (daysLeft < 10) {
                    System.out.println("  -> SHOWING LOW STOCK WARNING!");
                    JOptionPane.showMessageDialog(frame,
                        "⚠️ " + med.getName() + " is running low!\n\n" +
                        "Current stock: " + med.getTotalStock() + " pills\n" +
                        "Days remaining: " + daysLeft + " days\n\n" +
                        "Please refill soon!",
                        "Low Stock Warning - " + med.getName(),
                        JOptionPane.WARNING_MESSAGE);
                } else {
                    System.out.println("  -> Stock is sufficient");
                }
            } else if (med.getTotalStock() == 0) {
                System.out.println("  -> OUT OF STOCK!");
                JOptionPane.showMessageDialog(frame,
                    "🚨 " + med.getName() + " is OUT OF STOCK!\n\n" +
                    "Please refill immediately!",
                    "Out of Stock - " + med.getName(),
                    JOptionPane.ERROR_MESSAGE);
            } else {
                System.out.println("  -> Invalid dose configuration");
            }
        }
        System.out.println("=== End Stock Check ===\n");

        updateTable();
        saveData();
    }

    private void checkReminders() {
        LocalTime now = LocalTime.now();
        LocalDate today = LocalDate.now();

        for (Medicine med : medicines) {
            if (med.getReminderTime() != null) {
                // Check if current time is past reminder time
                boolean timeToShow = now.isAfter(med.getReminderTime()) || now.equals(med.getReminderTime());
                // Check if we haven't shown reminder today
                boolean notShownToday = med.getLastReminderShownDate() == null || !med.getLastReminderShownDate().equals(today);

                if (timeToShow && notShownToday) {
                    showReminderPopup(med.getName());
                    med.setLastReminderShownDate(today);
                    saveData();
                }
            }
        }
    }

    private void showReminderPopup(String medicineName) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Force window to front
                frame.setExtendedState(JFrame.NORMAL);
                frame.setAlwaysOnTop(true);
                frame.toFront();
                frame.requestFocus();

                // Show the popup
                JOptionPane.showMessageDialog(
                    frame,
                    "⏰ Time to take your " + medicineName + "!\n\nClick OK to dismiss this reminder.",
                    "Medicine Reminder - " + medicineName,
                    JOptionPane.INFORMATION_MESSAGE
                );

                // Reset always on top
                frame.setAlwaysOnTop(false);

            } catch (Exception e) {
                System.err.println("Error showing reminder popup: " + e.getMessage());
            }
        });
    }

    // Save medicines to file
    private void saveData() {
        try {
            FileOutputStream fileOut = new FileOutputStream("medicines.dat");
            ObjectOutputStream out = new ObjectOutputStream(fileOut);
            out.writeObject(medicines);
            out.close();
            fileOut.close();
        } catch (IOException e) {
            // Show user-friendly error message instead of stack trace
            JOptionPane.showMessageDialog(frame,
                "Error saving data: " + e.getMessage(),
                "Save Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    // Load medicines from file
    @SuppressWarnings("unchecked") // Suppress warning for known safe cast
    private void loadData() {
        try {
            FileInputStream fileIn = new FileInputStream("medicines.dat");
            ObjectInputStream in = new ObjectInputStream(fileIn);
            medicines = (List<Medicine>) in.readObject(); // This cast is safe - we know what we saved
            in.close();
            fileIn.close();
        } catch (IOException | ClassNotFoundException e) {
            // File doesn't exist or error reading, create new list
            medicines = new ArrayList<>();
        }
    }
}
