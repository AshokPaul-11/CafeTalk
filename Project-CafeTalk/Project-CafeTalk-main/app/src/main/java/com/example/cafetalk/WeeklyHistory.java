package com.example.cafetalk;

public class WeeklyHistory {
    private String weekNumber;
    private String dateRange;
    private String description;
    private int hours; // Now represents quantity of items
    private double cost;
    private String status;

    public WeeklyHistory(String weekNumber, String dateRange, String description, int hours, double cost, String status) {
        this.weekNumber = weekNumber;
        this.dateRange = dateRange;
        this.description = description;
        this.hours = hours;
        this.cost = cost;
        this.status = status;
    }

    // Getters
    public String getWeekNumber() { return weekNumber; }
    public String getDateRange() { return dateRange; }
    public String getDescription() { return description; }
    public int getHours() { return hours; }
    public double getCost() { return cost; }
    public String getStatus() { return status; }
}