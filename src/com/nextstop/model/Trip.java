package com.nextstop.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Trip implements Serializable {
    private static final long serialVersionUID = 1L;
    private String tripId;
    private String destination;
    private int durationDays;
    private double totalBudget;
    private List<Activity> activities;

    public Trip(String tripId, String destination, int durationDays, double totalBudget) {
        this.tripId = tripId;
        this.destination = destination;
        this.durationDays = durationDays;
        this.totalBudget = totalBudget;
        this.activities = new ArrayList<>();
    }

    public void addActivity(Activity activity) {
        activities.add(activity);
        activities.sort(Comparator.comparingInt(Activity::getDayNumber));
    }

    public List<Activity> getActivitiesSortedByCostDesc() {
        return activities.stream()
                .sorted(Comparator.comparingDouble(Activity::getCost).reversed())
                .collect(Collectors.toList());
    }

    public Map<ActivityCategory, Double> getCategoryExpenseBreakdown() {
        return activities.stream()
                .collect(Collectors.groupingBy(
                        Activity::getCategory,
                        Collectors.summingDouble(Activity::getCost)
                ));
    }

    public double getTotalSpent() {
        return activities.stream().mapToDouble(Activity::getCost).sum();
    }

    public double getRemainingBudget() {
        return totalBudget - getTotalSpent();
    }

    public String getTripId() { return tripId; }
    public String getDestination() { return destination; }
    public int getDurationDays() { return durationDays; }
    public double getTotalBudget() { return totalBudget; }
    public List<Activity> getActivities() { return activities; }
}