package com.nextstop.dao;

import com.nextstop.model.Trip;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TripDAO {

    public void save(Trip trip) throws SQLException {
        String sql = "INSERT INTO trips (trip_id, destination, duration_days, total_budget) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, trip.getTripId());
            pstmt.setString(2, trip.getDestination());
            pstmt.setInt(3, trip.getDurationDays());
            pstmt.setDouble(4, trip.getTotalBudget());
            pstmt.executeUpdate();
        }
    }

    public Trip findById(String tripId) throws SQLException {
        String sql = "SELECT * FROM trips WHERE trip_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tripId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Trip(
                            rs.getString("trip_id"),
                            rs.getString("destination"),
                            rs.getInt("duration_days"),
                            rs.getDouble("total_budget")
                    );
                }
            }
        }
        return null;
    }

    public List<Trip> findAll() throws SQLException {
        List<Trip> trips = new ArrayList<>();
        String sql = "SELECT * FROM trips";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                trips.add(new Trip(
                        rs.getString("trip_id"),
                        rs.getString("destination"),
                        rs.getInt("duration_days"),
                        rs.getDouble("total_budget")
                ));
            }
        }
        return trips;
    }

    public boolean updateBudget(String tripId, double newBudget) throws SQLException {
        String sql = "UPDATE trips SET total_budget = ? WHERE trip_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newBudget);
            pstmt.setString(2, tripId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteById(String tripId) throws SQLException {
        String sql = "DELETE FROM trips WHERE trip_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tripId);
            return pstmt.executeUpdate() > 0;
        }
    }
}