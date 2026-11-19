package com.nextstop.persistence;

import com.nextstop.model.Activity;
import com.nextstop.model.ActivityCategory;
import com.nextstop.model.Trip;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class ItineraryExporter {
    private static final String EXPORT_DIR = "exports";

    public static String exportToTextFile(Trip trip) throws IOException {
        File dir = new File(EXPORT_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String safeDest = trip.getDestination().replaceAll("[^a-zA-Z0-9]", "_");
        String fileName = EXPORT_DIR + "/" + trip.getTripId() + "_" + safeDest + "_Itinerary.txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("==================================================\n");
            writer.write("           NEXTSTOP TRAVEL ITINERARY REPORT       \n");
            writer.write("==================================================\n");
            writer.write("Generated On : " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm")) + "\n");
            writer.write(String.format("Trip ID      : %s\n", trip.getTripId()));
            writer.write(String.format("Destination  : %s\n", trip.getDestination().toUpperCase()));
            writer.write(String.format("Duration     : %d Days\n", trip.getDurationDays()));
            writer.write(String.format("Total Budget : INR %.2f\n", trip.getTotalBudget()));
            writer.write(String.format("Total Spent  : INR %.2f\n", trip.getTotalSpent()));
            writer.write(String.format("Balance Left : INR %.2f\n", trip.getRemainingBudget()));
            writer.write("--------------------------------------------------\n\n");

            writer.write("1. DAY-WISE SCHEDULE\n");
            if (trip.getActivities().isEmpty()) {
                writer.write("   No activities scheduled.\n");
            } else {
                for (Activity act : trip.getActivities()) {
                    writer.write("   " + act.getDetails().replace("₹", "INR ") + "\n");
                }
            }

            writer.write("\n2. CATEGORY EXPENSE BREAKDOWN\n");
            Map<ActivityCategory, Double> breakdown = trip.getCategoryExpenseBreakdown();
            if (breakdown.isEmpty()) {
                writer.write("   No expenses recorded.\n");
            } else {
                for (Map.Entry<ActivityCategory, Double> entry : breakdown.entrySet()) {
                    double pct = (entry.getValue() / trip.getTotalBudget()) * 100;
                    writer.write(String.format("   %-12s : INR %8.2f (%.1f%% of budget)\n",
                            entry.getKey().name(), entry.getValue(), pct));
                }
            }
            writer.write("\n==================================================\n");
        }
        return fileName;
    }
}