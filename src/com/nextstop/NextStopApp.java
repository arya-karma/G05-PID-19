package com.nextstop;

import com.nextstop.exception.BudgetExceededException;
import com.nextstop.exception.InvalidTripDataException;
import com.nextstop.model.Activity;
import com.nextstop.model.Trip;
import com.nextstop.service.NextStopService;

import java.io.IOException;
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
            System.out.println("[3] View Trip Itinerary & Budget");
            System.out.println("[4] List All Saved Trips");
            System.out.println("[5] Delete a Trip");
            System.out.println("[6] Exit NextStop");
            System.out.print("Enter choice (1-6): ");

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
                        System.out.println("-> Trip created and saved to NextStop.");
                    }
                    case "2" -> {
                        System.out.print("Trip ID: ");
                        String id = scanner.nextLine();
                        System.out.print("Day Number: ");
                        int day = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Activity Title: ");
                        String title = scanner.nextLine();
                        System.out.print("Category (Transport/Stay/Food/Sightseeing): ");
                        String category = scanner.nextLine();
                        System.out.print("Cost (₹): ");
                        double cost = Double.parseDouble(scanner.nextLine().trim());

                        service.addActivity(id, day, title, category, cost);
                        System.out.println("-> Activity added and itinerary updated.");
                    }
                    case "3" -> {
                        System.out.print("Enter Trip ID: ");
                        Trip trip = service.getTrip(scanner.nextLine());
                        if (trip == null) {
                            System.out.println("-> Trip not found.");
                        } else {
                            System.out.println("\n------------------------------------------");
                            System.out.printf("TRIP: %s (%s) | %d Days\n",
                                    trip.getDestination().toUpperCase(), trip.getTripId(), trip.getDurationDays());
                            System.out.printf("Budget: ₹%.2f | Spent: ₹%.2f | Balance: ₹%.2f\n",
                                    trip.getTotalBudget(), trip.getTotalSpent(), trip.getRemainingBudget());
                            System.out.println("------------------------------------------");
                            if (trip.getActivities().isEmpty()) {
                                System.out.println("No activities scheduled yet.");
                            } else {
                                for (Activity act : trip.getActivities()) {
                                    System.out.println("  " + act.getDetails());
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
                        System.out.print("Enter Trip ID to delete: ");
                        boolean deleted = service.deleteTrip(scanner.nextLine());
                        System.out.println(deleted ? "-> Trip deleted." : "-> Trip ID not found.");
                    }
                    case "6" -> {
                        active = false;
                        System.out.println("Thank you for using NextStop. Safe travels!");
                    }
                    default -> System.out.println("-> Invalid choice. Please enter 1 to 6.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[Input Error] Please enter valid numbers for days, budget, or cost.");
            } catch (InvalidTripDataException | BudgetExceededException e) {
                System.out.println("[Validation Error] " + e.getMessage());
            } catch (IOException e) {
                System.out.println("[File Storage Error] " + e.getMessage());
            }
        }
        scanner.close();
    }
}