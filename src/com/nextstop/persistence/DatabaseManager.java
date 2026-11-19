package com.nextstop.persistence;

import com.nextstop.model.Activity;
import com.nextstop.model.ActivityCategory;
import com.nextstop.model.Trip;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/nextstop_db";
    private static final String USER = "root";
    private static final String PASSWORD = "root"; // <-- Keep your password here

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void insertTrip(Trip trip) throws SQLException {
        String sql = "INSERT INTO trips (trip_id, destination, duration_days, total_budget) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, trip.getTripId());
            pstmt.setString(2, trip.getDestination());
            pstmt.setInt(3, trip.getDurationDays());
            pstmt.setDouble(4, trip.getTotalBudget());
            pstmt.executeUpdate();
        }
    }

    public void insertActivity(String tripId, Activity activity) throws SQLException {
        String sql = "INSERT INTO activities (trip_id, day_number, title, category, cost) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tripId);
            pstmt.setInt(2, activity.getDayNumber());
            pstmt.setString(3, activity.getTitle());
            pstmt.setString(4, activity.getCategory().name());
            pstmt.setDouble(5, activity.getCost());
            pstmt.executeUpdate();
        }
    }

    public boolean deleteTrip(String tripId) throws SQLException {
        String sql = "DELETE FROM trips WHERE trip_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tripId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public Map<String, Trip> loadAllTrips() {
        Map<String, Trip> tripMap = new HashMap<>();
        String tripSql = "SELECT * FROM trips";
        String activitySql = "SELECT * FROM activities WHERE trip_id = ? ORDER BY day_number ASC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(tripSql)) {

            while (rs.next()) {
                String id = rs.getString("trip_id");
                Trip trip = new Trip(
                        id,
                        rs.getString("destination"),
                        rs.getInt("duration_days"),
                        rs.getDouble("total_budget")
                );

                try (PreparedStatement actStmt = conn.prepareStatement(activitySql)) {
                    actStmt.setString(1, id);
                    try (ResultSet actRs = actStmt.executeQuery()) {
                        while (actRs.next()) {
                            trip.addActivity(new Activity(
                                    actRs.getInt("day_number"),
                                    actRs.getString("title"),
                                    ActivityCategory.fromString(actRs.getString("category")),
                                    actRs.getDouble("cost")
                            ));
                        }
                    }
                }
                tripMap.put(id, trip);
            }
        } catch (SQLException e) {
            System.out.println("[Database Warning] Could not load trips from MySQL: " + e.getMessage());
        }
        return tripMap;
    }
}