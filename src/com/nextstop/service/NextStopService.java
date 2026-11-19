package com.nextstop.service;

import com.nextstop.exception.BudgetExceededException;
import com.nextstop.exception.InvalidTripDataException;
import com.nextstop.model.Activity;
import com.nextstop.model.ActivityCategory;
import com.nextstop.model.Trip;
import com.nextstop.persistence.DatabaseManager;

import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class NextStopService {
    private final Map<String, Trip> tripRegistry;
    private final DatabaseManager dbManager;

    public NextStopService() {
        this.dbManager = new DatabaseManager();
        this.tripRegistry = dbManager.loadAllTrips();
    }

    public void createTrip(String tripId, String destination, int days, double budget)
            throws InvalidTripDataException, SQLException {
        if (tripId == null || tripId.isBlank() || destination == null || destination.isBlank()) {
            throw new InvalidTripDataException("Trip ID and Destination cannot be blank.");
        }
        if (days <= 0 || budget <= 0) {
            throw new InvalidTripDataException("Duration (days) and Budget must be positive.");
        }
        String normalizedId = tripId.trim().toUpperCase();
        if (tripRegistry.containsKey(normalizedId)) {
            throw new InvalidTripDataException("Trip ID '" + normalizedId + "' already exists.");
        }

        Trip newTrip = new Trip(normalizedId, destination.trim(), days, budget);
        dbManager.insertTrip(newTrip);
        tripRegistry.put(normalizedId, newTrip);
    }

    public void addActivity(String tripId, int day, String title, ActivityCategory category, double cost)
            throws InvalidTripDataException, BudgetExceededException, SQLException {
        Trip trip = tripRegistry.get(tripId.trim().toUpperCase());
        if (trip == null) {
            throw new InvalidTripDataException("No trip found with ID: " + tripId);
        }
        if (day < 1 || day > trip.getDurationDays()) {
            throw new InvalidTripDataException("Day must be between 1 and " + trip.getDurationDays() + ".");
        }
        if (title == null || title.isBlank()) {
            throw new InvalidTripDataException("Activity title cannot be empty.");
        }
        if (cost < 0) {
            throw new InvalidTripDataException("Activity cost cannot be negative.");
        }
        if (trip.getTotalSpent() + cost > trip.getTotalBudget()) {
            throw new BudgetExceededException(String.format(
                    "Cost ₹%.2f exceeds remaining budget of ₹%.2f for %s.",
                    cost, trip.getRemainingBudget(), trip.getDestination()));
        }

        Activity activity = new Activity(day, title.trim(), category, cost);
        dbManager.insertActivity(trip.getTripId(), activity);
        trip.addActivity(activity);
    }

    public List<Trip> searchByDestination(String keyword) {
        String query = keyword.trim().toLowerCase();
        return tripRegistry.values().stream()
                .filter(t -> t.getDestination().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    public List<Trip> filterByMaxBudget(double maxBudget) {
        return tripRegistry.values().stream()
                .filter(t -> t.getTotalBudget() <= maxBudget)
                .collect(Collectors.toList());
    }

    public Trip getTrip(String tripId) {
        return tripRegistry.get(tripId.trim().toUpperCase());
    }

    public Collection<Trip> getAllTrips() {
        return tripRegistry.values();
    }

    public boolean deleteTrip(String tripId) throws SQLException {
        String normalizedId = tripId.trim().toUpperCase();
        if (dbManager.deleteTrip(normalizedId)) {
            tripRegistry.remove(normalizedId);
            return true;
        }
        return false;
    }
}