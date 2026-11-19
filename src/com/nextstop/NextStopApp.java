package com.nextstop;

import com.nextstop.exception.BudgetExceededException;
import com.nextstop.exception.InvalidTripDataException;
import com.nextstop.model.Activity;
import com.nextstop.model.ActivityCategory;
import com.nextstop.model.Trip;
import com.nextstop.persistence.ItineraryExporter;
import com.nextstop.service.NextStopService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class NextStopApp {
    public static void main(String[] args) {
        NextStopService service = new NextStopService();
        Scanner scanner = new Scanner(System.in);
        boolean active = true;

        System.out.println("==========================================");
        System.out.println("      NEXTSTOP - CLI TRAVEL PLANNER       ");
        System.out.println("==========================================");

        while (active) {
            System.out.println("\n[1] Create New Trip");
            System.out.println("[2] Add Activity to Trip");
            System.out.println("[3] View Itinerary, Analytics & Sorting");
            System.out.println("[4] List All Saved Trips");
            System.out.println("[5] Search / Filter Trips");
            System.out.println("[6] Export Trip Itinerary (.txt Report)");
            System.out.println("[7] Delete a Trip");
            System.out.println("[8] Exit NextStop");
            System.out.print("Enter choice (1-8): ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Trip ID (e.g., NS01): ");
                        String id = scanner.nextLine();
                        System.out.print("Destination: ");
                        String dest = scanner.nextLine();
                        System.out.print("Duration (Days): ");
                        int days = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Total Budget (₹): ");
                        double budget = Double.parseDouble(scanner.nextLine().trim());

                        service.createTrip(id, dest, days, budget);
                        System.out.println("-> Trip created and saved to MySQL.");
                    }
                    case "2" -> {
                        System.out.print("Trip ID: ");
                        String id = scanner.nextLine();
                        System.out.print("Day Number: ");
                        int day = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Activity Title: ");
                        String title = scanner.nextLine();
                        System.out.print("Category (TRANSPORT / STAY / FOOD / SIGHTSEEING / OTHER): ");
                        ActivityCategory category = ActivityCategory.fromString(scanner.nextLine());
                        System.out.print("Cost (₹): ");
                        double cost = Double.parseDouble(scanner.nextLine().trim());

                        service.addActivity(id, day, title, category, cost);
                        System.out.println("-> Activity added under [" + category + "] and saved.");
                    }
                    case "3" -> {
                        System.out.print("Enter Trip ID: ");
                        Trip trip = service.getTrip(scanner.nextLine());
                        if (trip == null) {
                            System.out.println("-> Trip not found.");
                        } else {
                            System.out.print("Sort activities by: [1] Day Order  [2] Highest Cost First : ");
                            String sortChoice = scanner.nextLine().trim();
                            List<Activity> list = sortChoice.equals("2")
                                    ? trip.getActivitiesSortedByCostDesc()
                                    : trip.getActivities();

                            System.out.println("\n--------------------------------------------------");
                            System.out.printf("TRIP: %s (%s) | %d Days\n",
                                    trip.getDestination().toUpperCase(), trip.getTripId(), trip.getDurationDays());
                            System.out.printf("Budget: ₹%.2f | Spent: ₹%.2f | Balance: ₹%.2f\n",
                                    trip.getTotalBudget(), trip.getTotalSpent(), trip.getRemainingBudget());
                            System.out.println("--------------------------------------------------");

                            if (list.isEmpty()) {
                                System.out.println("No activities scheduled yet.");
                            } else {
                                for (Activity act : list) {
                                    System.out.println("  " + act.getDetails());
                                }
                                System.out.println("\n--- CATEGORY EXPENSE ANALYTICS ---");
                                for (Map.Entry<ActivityCategory, Double> entry : trip.getCategoryExpenseBreakdown().entrySet()) {
                                    double pct = (entry.getValue() / trip.getTotalBudget()) * 100;
                                    System.out.printf("  %-12s : ₹%8.2f (%.1f%% of budget)\n",
                                            entry.getKey(), entry.getValue(), pct);
                                }
                            }
                        }
                    }
                    case "4" -> {
                        if (service.getAllTrips().isEmpty()) {
                            System.out.println("-> No trips saved in NextStop yet.");
                        } else {
                            System.out.println("\n--- SAVED TRIPS ---");
                            for (Trip t : service.getAllTrips()) {
                                System.out.printf("[%s] %-15s | %d Days | Balance: ₹%.2f\n",
                                        t.getTripId(), t.getDestination(), t.getDurationDays(), t.getRemainingBudget());
                            }
                        }
                    }
                    case "5" -> {
                        System.out.print("Filter by: [1] Destination Keyword  [2] Max Budget Limit : ");
                        String filterChoice = scanner.nextLine().trim();
                        List<Trip> results;
                        if (filterChoice.equals("2")) {
                            System.out.print("Enter Max Budget (₹): ");
                            double max = Double.parseDouble(scanner.nextLine().trim());
                            results = service.filterByMaxBudget(max);
                        } else {
                            System.out.print("Enter Destination Keyword: ");
                            results = service.searchByDestination(scanner.nextLine());
                        }

                        if (results.isEmpty()) {
                            System.out.println("-> No matching trips found.");
                        } else {
                            System.out.println("\n--- SEARCH RESULTS ---");
                            for (Trip t : results) {
                                System.out.printf("[%s] %-15s | %d Days | Budget: ₹%.2f\n",
                                        t.getTripId(), t.getDestination(), t.getDurationDays(), t.getTotalBudget());
                            }
                        }
                    }
                    case "6" -> {
                        System.out.print("Enter Trip ID to export: ");
                        Trip trip = service.getTrip(scanner.nextLine());
                        if (trip == null) {
                            System.out.println("-> Trip not found.");
                        } else {
                            String path = ItineraryExporter.exportToTextFile(trip);
                            System.out.println("-> Itinerary exported successfully to: " + path);
                        }
                    }
                    case "7" -> {
                        System.out.print("Enter Trip ID to delete: ");
                        boolean deleted = service.deleteTrip(scanner.nextLine());
                        System.out.println(deleted ? "-> Trip deleted from MySQL." : "-> Trip ID not found.");
                    }
                    case "8" -> {
                        active = false;
                        System.out.println("Thank you for using NextStop. Safe travels!");
                    }
                    default -> System.out.println("-> Invalid choice. Please enter 1 to 8.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[Input Error] Please enter valid numeric values.");
            } catch (InvalidTripDataException | BudgetExceededException e) {
                System.out.println("[Validation Error] " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("[MySQL Error] " + e.getMessage());
            } catch (IOException e) {
                System.out.println("[Export Error] " + e.getMessage());
            }
        }
        scanner.close();
    }
}