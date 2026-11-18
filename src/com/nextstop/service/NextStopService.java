package com.nextstop.service;

import com.nextstop.exception.BudgetExceededException;
import com.nextstop.exception.InvalidTripDataException;
import com.nextstop.model.Activity;
import com.nextstop.model.Trip;
import com.nextstop.persistence.FileStorageManager;

import java.io.IOException;
import java.util.Collection;
import java.util.Map;

public class NextStopService {
    private final Map<String, Trip> tripRegistry;
    private final FileStorageManager storageManager;

    public NextStopService() {
        this.storageManager = new FileStorageManager();
        this.tripRegistry = storageManager.loadTrips();
    }

    public void createTrip(String tripId, String destination, int days, double budget)
            throws InvalidTripDataException, IOException {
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

        tripRegistry.put(normalizedId, new Trip(normalizedId, destination.trim(), days, budget));
        storageManager.saveTrips(tripRegistry);
    }

    public void addActivity(String tripId, int day, String title, String category, double cost)
            throws InvalidTripDataException, BudgetExceededException, IOException {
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

        trip.addActivity(new Activity(day, title.trim(), category.trim(), cost));
        storageManager.saveTrips(tripRegistry);
    }

    public Trip getTrip(String tripId) {
        return tripRegistry.get(tripId.trim().toUpperCase());
    }

    public Collection<Trip> getAllTrips() {
        return tripRegistry.values();
    }

    public boolean deleteTrip(String tripId) throws IOException {
        if (tripRegistry.remove(tripId.trim().toUpperCase()) != null) {
            storageManager.saveTrips(tripRegistry);
            return true;
        }
        return false;
    }
}