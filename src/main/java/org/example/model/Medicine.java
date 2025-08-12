package org.example.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

// Simple class to store medicine information
public class Medicine implements Serializable {
    private String name;
    private int totalStock;
    private int dosePerDay;
    private int timesPerDay;
    private LocalDate lastUpdatedDate;
    private LocalTime reminderTime; // for daily reminders
    private LocalDate lastReminderShownDate; // so we don't show multiple reminders per day

    // Constructor - creates a new medicine
    public Medicine(String name, int totalStock, int dosePerDay, int timesPerDay) {
        this.name = name;
        this.totalStock = totalStock;
        this.dosePerDay = dosePerDay;
        this.timesPerDay = timesPerDay;
        this.lastUpdatedDate = LocalDate.now();
    }

    // Getter and setter methods - learned this pattern in class
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(int totalStock) {
        this.totalStock = totalStock;
    }

    public int getDosePerDay() {
        return dosePerDay;
    }

    public void setDosePerDay(int dosePerDay) {
        this.dosePerDay = dosePerDay;
    }

    public int getTimesPerDay() {
        return timesPerDay;
    }

    public void setTimesPerDay(int timesPerDay) {
        this.timesPerDay = timesPerDay;
    }

    public LocalDate getLastUpdatedDate() {
        return lastUpdatedDate;
    }

    public void setLastUpdatedDate(LocalDate lastUpdatedDate) {
        this.lastUpdatedDate = lastUpdatedDate;
    }

    public LocalTime getReminderTime() {
        return reminderTime;
    }

    public void setReminderTime(LocalTime reminderTime) {
        this.reminderTime = reminderTime;
    }

    public LocalDate getLastReminderShownDate() {
        return lastReminderShownDate;
    }

    public void setLastReminderShownDate(LocalDate lastReminderShownDate) {
        this.lastReminderShownDate = lastReminderShownDate;
    }

    @Override
    public String toString() {
        return name + " - Stock: " + totalStock;
    }
}
