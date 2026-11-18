package com.nextstop.model;

public class Activity extends PlanItem {
    private static final long serialVersionUID = 1L;
    private int dayNumber;
    private String category;

    public Activity(int dayNumber, String title, String category, double cost) {
        super(title, cost);
        this.dayNumber = dayNumber;
        this.category = category;
    }

    public int getDayNumber() { return dayNumber; }
    public String getCategory() { return category; }

    @Override
    public String getDetails() {
        return String.format("Day %d | [%-11s] %-22s | ₹%.2f",
                dayNumber, category.toUpperCase(), getTitle(), getCost());
    }
}